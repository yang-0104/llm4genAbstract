package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromFileRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.entity.AdjustForAbstract;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.GenabstractForSingleFile;
import com.yupi.springbootinit.model.entity.InputArticleText;
import com.yupi.springbootinit.model.entity.ResultForSingleFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.ChatResponseVO;
import com.yupi.springbootinit.service.AdjustForAbstractService;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.GenabstractForSingleFileService;
import com.yupi.springbootinit.service.InputArticleTextService;
import com.yupi.springbootinit.service.ResultForSingleFileService;
import com.yupi.springbootinit.service.chat.adapter.QwenChatGateway;
import com.yupi.springbootinit.service.chat.model.StructuredSummaryResult;
import com.yupi.springbootinit.service.chat.model.UploadedArticle;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SummaryWorkflowService {

    @Resource
    private DocumentIngestionService documentIngestionService;

    @Resource
    private InputArticleTextService inputArticleTextService;

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private ResultForSingleFileService resultForSingleFileService;

    @Resource
    private GenabstractForSingleFileService genabstractForSingleFileService;

    @Resource
    private AdjustForAbstractService adjustForAbstractService;

    @Resource
    private ConversationSessionService conversationSessionService;

    @Resource
    private ChatPromptFactory chatPromptFactory;

    @Resource
    private SummaryResponseParser summaryResponseParser;

    @Resource
    private ModelResolver modelResolver;

    @Resource
    private QwenChatGateway qwenChatGateway;

    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVO summarizeFile(MultipartFile multipartFile, GenChartByAiFromFileRequest request, User user, String sessionId) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        GenChartByAiFromFileRequest safeRequest = request == null ? new GenChartByAiFromFileRequest() : request;
        String safeSessionId = initSessionId(sessionId);
        UploadedArticle uploadedArticle = documentIngestionService.ingestUploadedFile(multipartFile, user.getId());
        List<Message> messages = chatPromptFactory.buildFileSummaryMessages(
                uploadedArticle.getTitle(),
                uploadedArticle.getFileContent(),
                safeRequest.getWordCount()
        );
        conversationSessionService.put(safeSessionId, messages);

        GenerationResult generationResult = qwenChatGateway.generate(
                messages,
                modelResolver.resolveSummaryModel(safeRequest.getModel(), safeRequest.isDeepSearch()),
                safeRequest.isInternet()
        );

        return persistInitialSummary(
                safeSessionId,
                user.getId(),
                uploadedArticle.getArticleFile().getId(),
                null,
                safeRequest.getMode(),
                safeRequest.getWordCount(),
                safeRequest.isDeepSearch(),
                safeRequest.isInternet(),
                messages,
                generationResult
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVO summarizeText(GenChartByAiFromTextRequest request, User user, String sessionId) {
        if (request == null || StringUtils.isBlank(request.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容不能为空");
        }
        String safeSessionId = initSessionId(sessionId);

        InputArticleText inputArticleText = new InputArticleText();
        inputArticleText.setTitle(request.getTitle());
        inputArticleText.setContent(request.getContent());
        inputArticleText.setUserId(user.getId());
        inputArticleTextService.save(inputArticleText);

        List<Message> messages = chatPromptFactory.buildTextSummaryMessages(
                request.getTitle(),
                request.getContent(),
                request.getWordCount()
        );
        conversationSessionService.put(safeSessionId, messages);

        GenerationResult generationResult = qwenChatGateway.generate(
                messages,
                modelResolver.resolveSummaryModel(request.getModel(), request.isDeepSearch()),
                request.isInternet()
        );

        return persistInitialSummary(
                safeSessionId,
                user.getId(),
                null,
                inputArticleText.getId(),
                request.getMode(),
                request.getWordCount(),
                request.isDeepSearch(),
                request.isInternet(),
                messages,
                generationResult
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVO adjustSummary(String sessionId, String message, User user) {
        if (StringUtils.isBlank(sessionId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话不能为空");
        }
        if (StringUtils.isBlank(message)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息不能为空");
        }
        GenabstractForSingleFile summaryRecord = getRequiredSummaryRecord(sessionId);
        if (!summaryRecord.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        List<Message> messages = getOrRestoreSummarySession(sessionId);
        messages.add(com.yupi.springbootinit.manager.QwenAI.createMessage(com.alibaba.dashscope.common.Role.USER, message));
        messages.add(com.yupi.springbootinit.manager.QwenAI.createMessage(com.alibaba.dashscope.common.Role.USER, chatPromptFactory.buildAdjustmentRequirement()));

        GenerationResult generationResult = qwenChatGateway.generate(
                messages,
                modelResolver.resolveChatModel(null),
                false
        );

        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());
        conversationSessionService.put(sessionId, messages);

        StructuredSummaryResult parsed = summaryResponseParser.parseSummary(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent()
        );
        ResultForSingleFile result = saveResult(parsed);

        AdjustForAbstract adjustForAbstract = new AdjustForAbstract();
        adjustForAbstract.setPrompt(message);
        adjustForAbstract.setResultId(result.getId());
        adjustForAbstract.setGenAbstractId(summaryRecord.getId());
        adjustForAbstractService.save(adjustForAbstract);

        ChatResponseVO responseVO = new ChatResponseVO();
        responseVO.setSessionId(sessionId);
        responseVO.setGenReasonContent(generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent());
        responseVO.setGenText(parsed.getText());
        responseVO.setGenCode(parsed.getCode());
        responseVO.setGenOutline(parsed.getOutline());
        responseVO.setGenAbstractForSingleFileId(summaryRecord.getId());
        return responseVO;
    }

    private ChatResponseVO persistInitialSummary(String sessionId,
                                                Long userId,
                                                Long fileId,
                                                Long textId,
                                                String mode,
                                                Integer wordCount,
                                                boolean deepSearch,
                                                boolean internet,
                                                List<Message> messages,
                                                GenerationResult generationResult) {
        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());
        conversationSessionService.put(sessionId, messages);

        StructuredSummaryResult parsed = summaryResponseParser.parseSummary(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent()
        );
        ResultForSingleFile result = saveResult(parsed);

        GenabstractForSingleFile record = new GenabstractForSingleFile();
        record.setFileId(fileId);
        record.setUserId(userId);
        record.setSession_id(sessionId);
        record.setTextId(textId);
        record.setResultId(result.getId());
        record.setModelId(null);
        record.setMode(mode);
        record.setWordCount(wordCount);
        record.setIsDeepSearch(deepSearch ? 1 : 0);
        record.setIsInternet(internet ? 1 : 0);
        record.setToken(generationResult.getUsage() == null ? null : generationResult.getUsage().getTotalTokens());
        genabstractForSingleFileService.save(record);

        ChatResponseVO responseVO = new ChatResponseVO();
        responseVO.setSessionId(sessionId);
        responseVO.setGenReasonContent(generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent());
        responseVO.setGenText(parsed.getText());
        responseVO.setGenCode(parsed.getCode());
        responseVO.setGenOutline(parsed.getOutline());
        responseVO.setGenAbstractForSingleFileId(record.getId());
        return responseVO;
    }

    private ResultForSingleFile saveResult(StructuredSummaryResult parsed) {
        ResultForSingleFile resultForSingleFile = new ResultForSingleFile();
        resultForSingleFile.setAbstractContent(parsed.getText());
        resultForSingleFile.setMindMap(parsed.getCode());
        resultForSingleFile.setOutline(parsed.getOutline());
        resultForSingleFileService.save(resultForSingleFile);
        return resultForSingleFile;
    }

    private List<Message> getOrRestoreSummarySession(String sessionId) {
        if (StringUtils.isBlank(sessionId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话不能为空");
        }
        return conversationSessionService.get(sessionId).orElseGet(() -> {
            List<Message> restored = restoreSummaryMessages(sessionId);
            conversationSessionService.put(sessionId, restored);
            return restored;
        });
    }

    private List<Message> restoreSummaryMessages(String sessionId) {
        GenabstractForSingleFile summaryRecord = getRequiredSummaryRecord(sessionId);

        List<Message> messages = buildInitialSummaryMessages(summaryRecord);
        ResultForSingleFile initialResult = resultForSingleFileService.getById(summaryRecord.getResultId());
        if (initialResult != null) {
            chatPromptFactory.appendSummaryAssistantReply(messages, initialResult);
        }

        List<AdjustForAbstract> adjustments = adjustForAbstractService.list(
                new QueryWrapper<AdjustForAbstract>()
                        .eq("genAbstractId", summaryRecord.getId())
                        .orderByAsc("createTime")
        );
        List<ResultForSingleFile> results = adjustments.stream()
                .map(item -> resultForSingleFileService.getById(item.getResultId()))
                .collect(Collectors.toList());
        chatPromptFactory.replayAdjustments(messages, adjustments, results);
        return messages;
    }

    private List<Message> buildInitialSummaryMessages(GenabstractForSingleFile summaryRecord) {
        if (summaryRecord.getFileId() != null) {
            ArticleFile articleFile = articleFileService.getById(summaryRecord.getFileId());
            if (articleFile == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "原始文件不存在");
            }
            String fileContent = documentIngestionService.loadFileContent(articleFile);
            return new ArrayList<>(chatPromptFactory.buildFileSummaryMessages(articleFile.getName(), fileContent, summaryRecord.getWordCount()));
        }
        if (summaryRecord.getTextId() != null) {
            InputArticleText inputArticleText = inputArticleTextService.getById(summaryRecord.getTextId());
            if (inputArticleText == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "原始文本不存在");
            }
            return new ArrayList<>(chatPromptFactory.buildTextSummaryMessages(
                    inputArticleText.getTitle(),
                    inputArticleText.getContent(),
                    summaryRecord.getWordCount()
            ));
        }
        throw new BusinessException(ErrorCode.OPERATION_ERROR, "摘要记录缺少原始输入");
    }

    private String initSessionId(String sessionId) {
        return (sessionId == null || sessionId.isEmpty()) ? UUID.randomUUID().toString() : sessionId;
    }

    private GenabstractForSingleFile getRequiredSummaryRecord(String sessionId) {
        GenabstractForSingleFile summaryRecord = genabstractForSingleFileService.getOne(
                new QueryWrapper<GenabstractForSingleFile>().eq("session_id", sessionId).last("limit 1")
        );
        if (summaryRecord == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "摘要会话不存在");
        }
        return summaryRecord;
    }
}
