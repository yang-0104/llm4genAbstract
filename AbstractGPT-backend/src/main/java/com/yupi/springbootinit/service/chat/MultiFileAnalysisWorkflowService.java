package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.FileAnalysisRequest;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.GenabstractForMultiFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemResponseVO;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemVO;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.GenabstractForMultiFileService;
import com.yupi.springbootinit.service.chat.adapter.QwenChatGateway;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MultiFileAnalysisWorkflowService {

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private DocumentIngestionService documentIngestionService;

    @Resource
    private ConversationSessionService conversationSessionService;

    @Resource
    private ChatPromptFactory chatPromptFactory;

    @Resource
    private QwenChatGateway qwenChatGateway;

    @Resource
    private ModelResolver modelResolver;

    @Resource
    private SummaryResponseParser summaryResponseParser;

    @Resource
    private GenabstractForMultiFileService genabstractForMultiFileService;

    public GenAbstractForMultiFileItemResponseVO getAnalysisItems(long[] fileIds, User user) {
        if (fileIds == null || fileIds.length == 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择文件");
        }
        List<String> fileContents = loadFileContents(fileIds, user.getId());
        List<Message> messages = chatPromptFactory.buildAnalysisItemMessages(fileContents);
        String sessionId = UUID.randomUUID().toString();
        conversationSessionService.put(sessionId, messages);

        GenerationResult generationResult = qwenChatGateway.generate(
                messages,
                modelResolver.resolveAnalysisModel(null),
                false
        );

        List<GenAbstractForMultiFileItemVO> items = summaryResponseParser.parseAnalysisItems(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent()
        );
        GenAbstractForMultiFileItemResponseVO responseVO = new GenAbstractForMultiFileItemResponseVO();
        responseVO.setItems(items);
        responseVO.setSession_id(sessionId);
        return responseVO;
    }

    @Transactional(rollbackFor = Exception.class)
    public String startFromAnalysisItems(String sessionId, FileAnalysisRequest requestBody, User user) {
        if (requestBody == null || requestBody.getFileIds() == null || requestBody.getFileIds().length == 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择文件");
        }
        if (requestBody.getItems() == null || requestBody.getItems().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择分析维度");
        }

        // 鉴权和文件存在性检查需要先于模型调用执行，避免越权读取内容。
        loadFileContents(requestBody.getFileIds(), user.getId());
        String safeSessionId = StringUtils.isBlank(sessionId) ? UUID.randomUUID().toString() : sessionId;
        List<Message> messages = conversationSessionService.get(safeSessionId)
                .orElseGet(() -> rebuildAnalysisSession(safeSessionId, requestBody.getFileIds(), user.getId()));
        chatPromptFactory.appendAnalysisPrompt(messages, requestBody.getItems());

        GenerationResult generationResult = qwenChatGateway.generate(
                messages,
                modelResolver.resolveAnalysisModel(null),
                false
        );

        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());
        conversationSessionService.put(safeSessionId, messages);

        String answer = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        Integer totalTokens = generationResult.getUsage() == null ? null : generationResult.getUsage().getTotalTokens();
        for (Long fileId : requestBody.getFileIds()) {
            ArticleFile articleFile = articleFileService.getById(fileId);
            if (articleFile == null) {
                continue;
            }
            GenabstractForMultiFile record = new GenabstractForMultiFile();
            record.setItems(formatSelectedItems(requestBody.getItems()));
            record.setSession_id(safeSessionId);
            record.setUserId(user.getId());
            record.setResult(answer);
            record.setToken(totalTokens);
            record.setFileId(fileId);
            record.setFileName(articleFile.getName());
            genabstractForMultiFileService.save(record);
        }
        return answer;
    }

    private List<Message> rebuildAnalysisSession(String sessionId, Long[] fileIds, Long userId) {
        List<Message> rebuilt = chatPromptFactory.buildAnalysisItemMessages(loadFileContents(fileIds, userId));
        conversationSessionService.put(sessionId, rebuilt);
        return rebuilt;
    }

    private List<String> loadFileContents(long[] fileIds, Long userId) {
        List<String> fileContents = new ArrayList<>();
        for (long fileId : fileIds) {
            ArticleFile articleFile = articleFileService.getById(fileId);
            if (articleFile == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "文件不存在");
            }
            if (userId != null && !articleFile.getUserId().equals(userId)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
            fileContents.add(documentIngestionService.loadFileContent(articleFile));
        }
        return fileContents;
    }

    private List<String> loadFileContents(Long[] fileIds, Long userId) {
        long[] rawFileIds = new long[fileIds.length];
        for (int i = 0; i < fileIds.length; i++) {
            rawFileIds[i] = fileIds[i];
        }
        return loadFileContents(rawFileIds, userId);
    }

    private String formatSelectedItems(List<GenAbstractForMultiFileItemVO> items) {
        StringBuilder builder = new StringBuilder();
        for (GenAbstractForMultiFileItemVO item : items) {
            builder.append(item.getTitle()).append(":").append(item.getDescription()).append("\n");
        }
        return builder.toString();
    }
}
