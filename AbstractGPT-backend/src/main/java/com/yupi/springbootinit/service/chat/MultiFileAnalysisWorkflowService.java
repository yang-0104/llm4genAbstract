package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.mapper.MultiDocAnalysisTaskFileMapper;
import com.yupi.springbootinit.mapper.MultiDocAnalysisTaskMapper;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.FileAnalysisRequest;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.GenabstractForMultiFile;
import com.yupi.springbootinit.model.entity.MultiDocAnalysisTask;
import com.yupi.springbootinit.model.entity.MultiDocAnalysisTaskFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemResponseVO;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemVO;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.GenabstractForMultiFileService;
import com.yupi.springbootinit.service.chat.adapter.QwenChatGateway;
import com.yupi.springbootinit.service.chat.longdoc.model.ComparisonReportPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.DimensionProposalPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.DocumentProfile;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MultiFileAnalysisWorkflowService {

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private DocumentIngestionService documentIngestionService;

    @Resource
    private LongDocumentSummaryWorkflowService longDocumentSummaryWorkflowService;

    @Resource
    private ChatPromptFactory chatPromptFactory;

    @Resource
    private StructuredJsonOutputService structuredJsonOutputService;

    @Resource
    private QwenChatGateway qwenChatGateway;

    @Resource
    private ModelResolver modelResolver;

    @Resource
    private GenabstractForMultiFileService genabstractForMultiFileService;

    @Resource
    private MultiDocAnalysisTaskMapper multiDocAnalysisTaskMapper;

    @Resource
    private MultiDocAnalysisTaskFileMapper multiDocAnalysisTaskFileMapper;

    public GenAbstractForMultiFileItemResponseVO getAnalysisItems(long[] fileIds, User user) {
        if (fileIds == null || fileIds.length == 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择文件");
        }
        List<DocumentProfile> profiles = loadDocumentProfiles(fileIds, user.getId());
        String sessionId = UUID.randomUUID().toString();
        MultiDocAnalysisTask task = createOrResetTask(null, sessionId, user.getId(), profiles);
        task.setStatus("RUNNING");
        task.setProgress(40);
        multiDocAnalysisTaskMapper.updateById(task);

        List<String> profileJsonList = profiles.stream()
                .map(structuredJsonOutputService::toJson)
                .collect(Collectors.toList());
        GenerationResult generationResult = qwenChatGateway.generate(
                chatPromptFactory.buildDimensionProposalMessages(profileJsonList),
                modelResolver.resolveAnalysisModel(null),
                false
        );
        DimensionProposalPayload payload = structuredJsonOutputService.parseOrRepair(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                DimensionProposalPayload.class,
                chatPromptFactory.getDimensionSchema()
        );

        List<GenAbstractForMultiFileItemVO> items = new ArrayList<>();
        if (payload.getDimensions() != null) {
            long currentId = 1;
            for (DimensionProposalPayload.DimensionItem dimension : payload.getDimensions()) {
                GenAbstractForMultiFileItemVO item = new GenAbstractForMultiFileItemVO();
                item.setId(currentId++);
                item.setTitle(dimension.getTitle());
                item.setDescription(dimension.getDescription());
                items.add(item);
            }
        }
        Map<String, Object> structuredResult = new LinkedHashMap<>();
        structuredResult.put("profiles", profiles);
        structuredResult.put("dimensions", payload.getDimensions());
        task.setStatus("PARTIAL_SUCCESS");
        task.setProgress(60);
        task.setStructuredResultJson(structuredJsonOutputService.toJson(structuredResult));
        multiDocAnalysisTaskMapper.updateById(task);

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
        String safeSessionId = StringUtils.isBlank(sessionId) ? UUID.randomUUID().toString() : sessionId;
        List<DocumentProfile> profiles = loadDocumentProfiles(requestBody.getFileIds(), user.getId());
        MultiDocAnalysisTask task = createOrResetTask(findTaskBySessionId(safeSessionId, user.getId()), safeSessionId, user.getId(), profiles);
        task.setStatus("RUNNING");
        task.setProgress(70);
        task.setSelectedDimensionsJson(structuredJsonOutputService.toJson(requestBody.getItems()));
        multiDocAnalysisTaskMapper.updateById(task);

        List<String> profileJsonList = profiles.stream()
                .map(structuredJsonOutputService::toJson)
                .collect(Collectors.toList());
        GenerationResult generationResult = qwenChatGateway.generate(
                chatPromptFactory.buildDimensionComparisonMessages(profileJsonList, requestBody.getItems()),
                modelResolver.resolveAnalysisModel(null),
                false
        );
        ComparisonReportPayload payload = structuredJsonOutputService.parseOrRepair(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                ComparisonReportPayload.class,
                "{\"overview\":\"...\",\"perDimensionSections\":[{\"dimensionId\":\"...\",\"title\":\"...\",\"content\":\"...\"}],\"similarities\":[\"...\"],\"differences\":[\"...\"],\"conflicts\":[\"...\"],\"conclusion\":\"...\",\"finalMarkdown\":\"...\"}"
        );

        task.setStructuredResultJson(structuredJsonOutputService.toJson(payload));
        task.setFinalMarkdown(payload.getFinalMarkdown());
        task.setStatus("COMPLETED");
        task.setProgress(100);
        multiDocAnalysisTaskMapper.updateById(task);

        persistLegacyRecords(requestBody.getFileIds(), requestBody.getItems(), user.getId(), safeSessionId, payload.getFinalMarkdown(), generationResult);
        return payload.getFinalMarkdown();
    }

    private List<DocumentProfile> loadDocumentProfiles(long[] fileIds, Long userId) {
        List<DocumentProfile> profiles = new ArrayList<>();
        for (long fileId : fileIds) {
            ArticleFile articleFile = articleFileService.getById(fileId);
            if (articleFile == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "文件不存在");
            }
            if (userId != null && !articleFile.getUserId().equals(userId)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
            String content = documentIngestionService.loadFileContent(articleFile);
            profiles.add(longDocumentSummaryWorkflowService.ensureDocumentProfileForFile(fileId, articleFile.getName(), content));
        }
        return profiles;
    }

    private List<DocumentProfile> loadDocumentProfiles(Long[] fileIds, Long userId) {
        long[] rawFileIds = new long[fileIds.length];
        for (int i = 0; i < fileIds.length; i++) {
            rawFileIds[i] = fileIds[i];
        }
        return loadDocumentProfiles(rawFileIds, userId);
    }

    private void persistLegacyRecords(Long[] fileIds,
                                      List<GenAbstractForMultiFileItemVO> items,
                                      Long userId,
                                      String sessionId,
                                      String answer,
                                      GenerationResult generationResult) {
        Integer totalTokens = generationResult.getUsage() == null ? null : generationResult.getUsage().getTotalTokens();
        for (Long fileId : fileIds) {
            ArticleFile articleFile = articleFileService.getById(fileId);
            if (articleFile == null) {
                continue;
            }
            GenabstractForMultiFile record = new GenabstractForMultiFile();
            record.setItems(formatSelectedItems(items));
            record.setSession_id(sessionId);
            record.setUserId(userId);
            record.setResult(answer);
            record.setToken(totalTokens);
            record.setFileId(fileId);
            record.setFileName(articleFile.getName());
            genabstractForMultiFileService.save(record);
        }
    }

    private MultiDocAnalysisTask createOrResetTask(MultiDocAnalysisTask existing,
                                                   String sessionId,
                                                   Long userId,
                                                   List<DocumentProfile> profiles) {
        MultiDocAnalysisTask task = existing == null ? new MultiDocAnalysisTask() : existing;
        task.setSessionId(sessionId);
        task.setUserId(userId);
        task.setStatus("PENDING");
        task.setProgress(0);
        task.setErrorMessage(null);
        task.setSelectedDimensionsJson(null);
        task.setStructuredResultJson(null);
        task.setFinalMarkdown(null);
        if (task.getId() == null) {
            multiDocAnalysisTaskMapper.insert(task);
        } else {
            multiDocAnalysisTaskMapper.updateById(task);
            multiDocAnalysisTaskFileMapper.delete(new QueryWrapper<MultiDocAnalysisTaskFile>().eq("task_id", task.getId()));
        }
        for (DocumentProfile profile : profiles) {
            MultiDocAnalysisTaskFile relation = new MultiDocAnalysisTaskFile();
            relation.setTaskId(task.getId());
            relation.setDocumentId(profile.getDocumentId());
            multiDocAnalysisTaskFileMapper.insert(relation);
        }
        return task;
    }

    private MultiDocAnalysisTask findTaskBySessionId(String sessionId, Long userId) {
        return multiDocAnalysisTaskMapper.selectOne(
                new QueryWrapper<MultiDocAnalysisTask>()
                        .eq("session_id", sessionId)
                        .eq("user_id", userId)
                        .last("limit 1")
        );
    }

    private String formatSelectedItems(List<GenAbstractForMultiFileItemVO> items) {
        StringBuilder builder = new StringBuilder();
        for (GenAbstractForMultiFileItemVO item : items) {
            builder.append(item.getTitle()).append(":").append(item.getDescription()).append("\n");
        }
        return builder.toString();
    }
}
