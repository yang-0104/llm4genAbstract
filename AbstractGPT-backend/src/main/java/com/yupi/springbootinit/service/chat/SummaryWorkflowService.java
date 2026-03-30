package com.yupi.springbootinit.service.chat;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromFileRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.entity.GenabstractForSingleFile;
import com.yupi.springbootinit.model.entity.InputArticleText;
import com.yupi.springbootinit.model.entity.ResultForSingleFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.ChatResponseVO;
import com.yupi.springbootinit.service.GenabstractForSingleFileService;
import com.yupi.springbootinit.service.InputArticleTextService;
import com.yupi.springbootinit.service.ResultForSingleFileService;
import com.yupi.springbootinit.service.chat.longdoc.model.LongDocumentResult;
import com.yupi.springbootinit.service.chat.model.UploadedArticle;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;

@Service
public class SummaryWorkflowService {

    @Resource
    private DocumentIngestionService documentIngestionService;

    @Resource
    private InputArticleTextService inputArticleTextService;

    @Resource
    private GenabstractForSingleFileService genabstractForSingleFileService;

    @Resource
    private ResultForSingleFileService resultForSingleFileService;

    @Resource
    private LongDocumentSummaryWorkflowService longDocumentSummaryWorkflowService;

    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVO summarizeFile(MultipartFile multipartFile,
                                        GenChartByAiFromFileRequest request,
                                        User user,
                                        String sessionId) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        UploadedArticle uploadedArticle = documentIngestionService.ingestUploadedFile(multipartFile, user.getId());
        LongDocumentResult result = longDocumentSummaryWorkflowService.summarizeUploadedFile(uploadedArticle, request, user, sessionId);
        return toChatResponse(result);
    }

    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVO summarizeText(GenChartByAiFromTextRequest request, User user, String sessionId) {
        if (request == null || StringUtils.isBlank(request.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容不能为空");
        }
        InputArticleText inputArticleText = new InputArticleText();
        inputArticleText.setTitle(request.getTitle());
        inputArticleText.setContent(request.getContent());
        inputArticleText.setUserId(user.getId());
        inputArticleTextService.save(inputArticleText);

        LongDocumentResult result = longDocumentSummaryWorkflowService.summarizeText(inputArticleText, request, user, sessionId);
        return toChatResponse(result);
    }

    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVO adjustSummary(String sessionId, String message, User user) {
        if (StringUtils.isBlank(sessionId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话不能为空");
        }
        if (StringUtils.isBlank(message)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息不能为空");
        }
        GenabstractForSingleFile summaryRecord = genabstractForSingleFileService.getOne(
                new QueryWrapper<GenabstractForSingleFile>().eq("session_id", sessionId).last("limit 1")
        );
        if (summaryRecord == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "摘要会话不存在");
        }
        if (!summaryRecord.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        ResultForSingleFile currentResult = resultForSingleFileService.getById(summaryRecord.getResultId());
        if (currentResult == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "摘要结果不存在");
        }
        LongDocumentResult result = longDocumentSummaryWorkflowService.rewriteSummary(summaryRecord, currentResult, message, user);
        return toChatResponse(result);
    }

    private ChatResponseVO toChatResponse(LongDocumentResult result) {
        ChatResponseVO responseVO = new ChatResponseVO();
        responseVO.setSessionId(result.getSessionId());
        responseVO.setGenAbstractForSingleFileId(result.getLegacyRecordId());
        responseVO.setGenReasonContent(result.getReasoningContent());
        responseVO.setGenText(result.getAbstractMarkdown());
        responseVO.setGenCode(result.getMindMapJson());
        responseVO.setGenOutline(result.getOutlineMarkdown());
        return responseVO;
    }
}
