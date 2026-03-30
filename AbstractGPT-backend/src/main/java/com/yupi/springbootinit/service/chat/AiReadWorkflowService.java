package com.yupi.springbootinit.service.chat;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.config.CosClientConfig;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.entity.AiReadRecord;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.DocumentMemory;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.AiReadMessageVO;
import com.yupi.springbootinit.model.vo.AiReadRecordVO;
import com.yupi.springbootinit.model.vo.ChatResponseVO;
import com.yupi.springbootinit.model.vo.SectionNavVO;
import com.yupi.springbootinit.service.AiReadRecordService;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.chat.longdoc.model.DocumentProfile;
import com.yupi.springbootinit.service.chat.longdoc.model.ParsedDocumentSnapshot;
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
public class AiReadWorkflowService {

    @Resource
    private AiReadRecordService aiReadRecordService;

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private DocumentIngestionService documentIngestionService;

    @Resource
    private LongDocumentSummaryWorkflowService longDocumentSummaryWorkflowService;

    @Resource
    private ReadingAssistantService readingAssistantService;

    @Transactional(rollbackFor = Exception.class)
    public AiReadRecordVO startAdvancedAnalysis(MultipartFile multipartFile, User user) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        UploadedArticle uploadedArticle = documentIngestionService.ingestUploadedFile(multipartFile, user.getId());
        DocumentProfile profile = longDocumentSummaryWorkflowService.ensureDocumentProfileForFile(
                uploadedArticle.getArticleFile().getId(),
                uploadedArticle.getTitle(),
                uploadedArticle.getFileContent()
        );
        String sessionId = UUID.randomUUID().toString();
        saveSessionAnchor(uploadedArticle.getArticleFile().getId(), user.getId(), sessionId);
        return buildAiReadRecordVO(uploadedArticle.getArticleFile(), sessionId, new ArrayList<>(), null, profile);
    }

    @Transactional(readOnly = true)
    public AiReadRecordVO openAiRead(Long fileId, User user) {
        if (fileId == null || fileId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        ArticleFile articleFile = articleFileService.getById(fileId);
        if (articleFile == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "文件不存在");
        }
        if (!articleFile.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        DocumentProfile profile = longDocumentSummaryWorkflowService.ensureDocumentProfileForFile(
                fileId,
                articleFile.getName(),
                documentIngestionService.loadFileContent(articleFile)
        );

        List<AiReadRecord> sessionRecords = aiReadRecordService.list(
                new QueryWrapper<AiReadRecord>()
                        .eq("fileId", fileId)
                        .orderByAsc("createTime")
        );
        String sessionId;
        if (sessionRecords.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
            saveSessionAnchor(fileId, user.getId(), sessionId);
        } else {
            sessionId = sessionRecords.get(0).getSession_id();
        }
        List<AiReadMessageVO> messageVOList = toMessageVOs(loadSessionRecords(sessionId));
        return buildAiReadRecordVO(articleFile, sessionId, messageVOList, sessionRecords.isEmpty() ? null : sessionRecords.get(0), profile);
    }

    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVO sendMessage(String sessionId, String message, User user) {
        if (StringUtils.isBlank(sessionId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话不能为空");
        }
        if (StringUtils.isBlank(message)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息不能为空");
        }
        List<AiReadRecord> records = loadSessionRecords(sessionId);
        if (records.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "找不到会话");
        }
        AiReadRecord anchor = records.get(0);
        if (!anchor.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        ArticleFile articleFile = articleFileService.getById(anchor.getFileId());
        if (articleFile == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "文件不存在");
        }
        ReadingAssistantService.ReadingAnswerResult answerResult = readingAssistantService.answerQuestion(
                articleFile.getId(),
                articleFile.getName(),
                documentIngestionService.loadFileContent(articleFile),
                message
        );
        persistDialogue(anchor, message, answerResult.getAnswer());

        ChatResponseVO responseVO = new ChatResponseVO();
        responseVO.setSessionId(sessionId);
        responseVO.setGenReasonContent(answerResult.getReasoningContent());
        responseVO.setGenText(answerResult.getAnswer());
        responseVO.setCitations(answerResult.getCitations());
        return responseVO;
    }

    @Transactional(readOnly = true)
    public ChatResponseVO explainPassage(Long fileId, String passage, User user) {
        if (fileId == null || fileId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        if (StringUtils.isBlank(passage)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "选中文本不能为空");
        }
        ArticleFile articleFile = articleFileService.getById(fileId);
        if (articleFile == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "文件不存在");
        }
        if (!articleFile.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        ReadingAssistantService.ReadingAnswerResult answerResult = readingAssistantService.explainPassage(
                fileId,
                articleFile.getName(),
                documentIngestionService.loadFileContent(articleFile),
                passage
        );
        ChatResponseVO responseVO = new ChatResponseVO();
        responseVO.setGenText(answerResult.getAnswer());
        responseVO.setGenReasonContent(answerResult.getReasoningContent());
        responseVO.setCitations(answerResult.getCitations());
        return responseVO;
    }

    private void saveSessionAnchor(Long fileId, Long userId, String sessionId) {
        AiReadRecord record = new AiReadRecord();
        record.setFileId(fileId);
        record.setUserId(userId);
        record.setSession_id(sessionId);
        aiReadRecordService.save(record);
    }

    private void persistDialogue(AiReadRecord anchor, String userMessage, String aiMessage) {
        AiReadRecord localRecord = new AiReadRecord();
        localRecord.setUserId(anchor.getUserId());
        localRecord.setSession_id(anchor.getSession_id());
        localRecord.setFileId(anchor.getFileId());
        localRecord.setMessage(userMessage);
        localRecord.setStatus("local");
        aiReadRecordService.save(localRecord);

        AiReadRecord aiRecord = new AiReadRecord();
        aiRecord.setUserId(anchor.getUserId());
        aiRecord.setSession_id(anchor.getSession_id());
        aiRecord.setFileId(anchor.getFileId());
        aiRecord.setMessage(aiMessage);
        aiRecord.setStatus("ai");
        aiReadRecordService.save(aiRecord);
    }

    private List<AiReadRecord> loadSessionRecords(String sessionId) {
        return aiReadRecordService.list(
                new QueryWrapper<AiReadRecord>()
                        .eq("session_id", sessionId)
                        .orderByAsc("createTime")
        );
    }

    private List<AiReadMessageVO> toMessageVOs(List<AiReadRecord> records) {
        return records.stream()
                .filter(record -> StringUtils.isNotBlank(record.getStatus()))
                .map(record -> {
                    AiReadMessageVO item = new AiReadMessageVO();
                    item.setId(record.getId());
                    item.setMessage(record.getMessage());
                    item.setStatus(record.getStatus());
                    return item;
                })
                .collect(Collectors.toList());
    }

    private AiReadRecordVO buildAiReadRecordVO(ArticleFile articleFile,
                                               String sessionId,
                                               List<AiReadMessageVO> messageVOList,
                                               AiReadRecord anchor,
                                               DocumentProfile profile) {
        ParsedDocumentSnapshot snapshot = longDocumentSummaryWorkflowService.loadParsedDocumentByFileId(articleFile.getId());
        DocumentMemory memory = longDocumentSummaryWorkflowService.getCompletedDocumentMemory(snapshot.getDocument().getId());

        AiReadRecordVO responseVO = new AiReadRecordVO();
        responseVO.setSessionId(sessionId);
        responseVO.setFileTitle(articleFile.getName());
        responseVO.setFileUrl(CosClientConfig.cosHost + articleFile.getFileUrl() + CosClientConfig.filePreView);
        responseVO.setMessageNum(messageVOList.size());
        responseVO.setAiReadMessageVOList(messageVOList);
        responseVO.setDocumentId(snapshot.getDocument().getId());
        responseVO.setSections(snapshot.getSections().stream().map(sectionSlice -> {
            SectionNavVO item = new SectionNavVO();
            item.setSectionId(sectionSlice.getSection().getId());
            item.setHeading(sectionSlice.getSection().getHeading());
            item.setLevel(sectionSlice.getSection().getLevel());
            item.setOrderNo(sectionSlice.getSection().getOrderNo());
            item.setPageNo(sectionSlice.getSection().getPageNo());
            return item;
        }).collect(Collectors.toList()));
        responseVO.setThemes(profile == null ? new ArrayList<>() : profile.getThemes());
        responseVO.setEntities(profile == null ? new ArrayList<>() : profile.getEntities());
        if (anchor != null) {
            responseVO.setCreateTime(anchor.getCreateTime());
        }
        if (memory != null && anchor == null) {
            responseVO.setCreateTime(memory.getCreateTime());
        }
        return responseVO;
    }
}
