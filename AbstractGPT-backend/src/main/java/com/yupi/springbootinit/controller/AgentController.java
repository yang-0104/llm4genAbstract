package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.vo.ChatResponseVO;
import com.yupi.springbootinit.service.chat.ExperimentalAgentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping("/agent")
public class AgentController {

    @Resource
    private ExperimentalAgentService experimentalAgentService;

    @PostMapping("/start/fromMultiFiles")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromMultiFiles(@RequestPart("file") MultipartFile[] multipartFiles,
                                                                        HttpServletRequest request) throws IOException {
        return ResultUtils.success(experimentalAgentService.startFromMultiFiles(multipartFiles));
    }

    @PostMapping("/start/fromFile")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromFile(@RequestPart("file") MultipartFile multipartFile,
                                                                  HttpServletRequest request) throws IOException {
        return ResultUtils.success(experimentalAgentService.startFromFile(multipartFile));
    }

    @PostMapping("/start/fromText")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromText(@RequestBody GenChartByAiFromTextRequest requestBody,
                                                                  HttpServletRequest request) {
        return ResultUtils.success(experimentalAgentService.startFromText(requestBody));
    }

    @PostMapping("/send")
    public BaseResponse<ChatResponseVO> sendMessage(@RequestParam String sessionId,
                                                    @RequestParam String message,
                                                    HttpServletRequest request) {
        return ResultUtils.success(experimentalAgentService.sendMessage(sessionId, message));
    }
}
