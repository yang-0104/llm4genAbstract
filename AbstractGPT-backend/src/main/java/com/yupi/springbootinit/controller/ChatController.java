package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.FileAnalysisRequest;
import com.yupi.springbootinit.model.dto.chat.PassageExplainRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromFileRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.AiReadRecordVO;
import com.yupi.springbootinit.model.vo.ChatResponseVO;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemResponseVO;
import com.yupi.springbootinit.model.vo.GenabstractForSingleFileVO;
import com.yupi.springbootinit.service.GenabstractForSingleFileService;
import com.yupi.springbootinit.service.UserService;
import com.yupi.springbootinit.service.chat.AiReadWorkflowService;
import com.yupi.springbootinit.service.chat.MultiFileAnalysisWorkflowService;
import com.yupi.springbootinit.service.chat.SummaryWorkflowService;
import com.yupi.springbootinit.service.chat.UserSseEmitterService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Resource
    private UserService userService;

    @Resource
    private SummaryWorkflowService summaryWorkflowService;

    @Resource
    private AiReadWorkflowService aiReadWorkflowService;

    @Resource
    private MultiFileAnalysisWorkflowService multiFileAnalysisWorkflowService;

    @Resource
    private UserSseEmitterService userSseEmitterService;

    @Resource
    private GenabstractForSingleFileService genabstractForSingleFileService;

    @PostMapping("/start/fromFile")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromFile(@RequestPart("file") MultipartFile multipartFile,
                                                                  GenChartByAiFromFileRequest requestBody,
                                                                  HttpServletRequest request,
                                                                  String sessionId) throws IOException {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(summaryWorkflowService.summarizeFile(multipartFile, requestBody, loginUser, sessionId));
    }

    @PostMapping("/start/fromText")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromText(@RequestBody GenChartByAiFromTextRequest requestBody,
                                                                  HttpServletRequest request,
                                                                  String sessionId) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(summaryWorkflowService.summarizeText(requestBody, loginUser, sessionId));
    }

    @PostMapping("/start/AdvancedAnalysis")
    public BaseResponse<AiReadRecordVO> startAdvancedAnalysis(@RequestPart("file") MultipartFile multipartFile,
                                                              HttpServletRequest request) throws IOException {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(aiReadWorkflowService.startAdvancedAnalysis(multipartFile, loginUser));
    }

    @PostMapping("/send")
    public BaseResponse<ChatResponseVO> sendMessage(@RequestParam String sessionId,
                                                    @RequestParam String message,
                                                    HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(aiReadWorkflowService.sendMessage(sessionId, message, loginUser));
    }

    @PostMapping("/sendForAdjust")
    public BaseResponse<ChatResponseVO> sendMessageForAdjust(@RequestParam String sessionId,
                                                             @RequestParam String message,
                                                             HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(summaryWorkflowService.adjustSummary(sessionId, message, loginUser));
    }

    @PostMapping("/explainPassage")
    public BaseResponse<ChatResponseVO> explainPassage(@RequestBody PassageExplainRequest requestBody,
                                                       HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Long fileId = requestBody == null ? null : requestBody.getFileId();
        String passage = requestBody == null ? null : requestBody.getPassage();
        return ResultUtils.success(aiReadWorkflowService.explainPassage(fileId, passage, loginUser));
    }

    @PostMapping("/start/fromMultiFile")
    public BaseResponse<String> startFileAnalysisFromMultiFile(@RequestPart("files") MultipartFile[] multipartFiles,
                                                               GenChartByAiFromFileRequest requestBody,
                                                               HttpServletRequest request,
                                                               String sessionId) throws IOException {
        User loginUser = userService.getLoginUser(request);
        SseEmitter emitter = userSseEmitterService.getRequiredEmitter(loginUser.getId());
        try {
            for (MultipartFile file : multipartFiles) {
                ChatResponseVO responseVO = summaryWorkflowService.summarizeFile(file, requestBody, loginUser, sessionId);
                GenabstractForSingleFileVO summaryVO = genabstractForSingleFileService.genabstractForSingleFileVO(
                        genabstractForSingleFileService.getById(responseVO.getGenAbstractForSingleFileId()),
                        request
                );
                emitter.send(SseEmitter.event()
                        .id(String.valueOf(summaryVO.getId()))
                        .data(summaryVO));
            }
            emitter.send(SseEmitter.event().name("complete").data(""));
            userSseEmitterService.complete(loginUser.getId());
        } catch (Exception e) {
            userSseEmitterService.completeWithError(loginUser.getId(), e);
            throw e;
        }
        return ResultUtils.success("ok");
    }

    @GetMapping("/SSE")
    public SseEmitter subscribe(HttpServletRequest request) throws IOException {
        User loginUser = userService.getLoginUser(request);
        return userSseEmitterService.register(loginUser.getId());
    }

    @PostMapping("/get/analysisItems")
    public BaseResponse<GenAbstractForMultiFileItemResponseVO> getAnalysisItems(@RequestBody long[] fileIds,
                                                                                HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(multiFileAnalysisWorkflowService.getAnalysisItems(fileIds, loginUser));
    }

    @PostMapping("/start/fromAnalysisItems")
    public BaseResponse<String> startFileAnalysisFromAnalysisItems(String sessionId,
                                                                   @RequestBody FileAnalysisRequest requestBody,
                                                                   HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(multiFileAnalysisWorkflowService.startFromAnalysisItems(sessionId, requestBody, loginUser));
    }
}
