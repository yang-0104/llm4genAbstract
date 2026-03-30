package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.mapper.ChunkSummaryMapper;
import com.yupi.springbootinit.mapper.DocumentMemoryMapper;
import com.yupi.springbootinit.mapper.SectionSummaryMapper;
import com.yupi.springbootinit.mapper.SummaryJobMapper;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromFileRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.entity.AdjustForAbstract;
import com.yupi.springbootinit.model.entity.ChunkSummary;
import com.yupi.springbootinit.model.entity.DocumentChunk;
import com.yupi.springbootinit.model.entity.DocumentMemory;
import com.yupi.springbootinit.model.entity.DocumentSection;
import com.yupi.springbootinit.model.entity.GenabstractForSingleFile;
import com.yupi.springbootinit.model.entity.InputArticleText;
import com.yupi.springbootinit.model.entity.ResultForSingleFile;
import com.yupi.springbootinit.model.entity.SectionSummary;
import com.yupi.springbootinit.model.entity.SummaryJob;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.service.AdjustForAbstractService;
import com.yupi.springbootinit.service.GenabstractForSingleFileService;
import com.yupi.springbootinit.service.ResultForSingleFileService;
import com.yupi.springbootinit.service.chat.adapter.QwenChatGateway;
import com.yupi.springbootinit.service.chat.longdoc.model.ChunkSummaryPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.DocumentProfile;
import com.yupi.springbootinit.service.chat.longdoc.model.DocumentMemoryPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.LongDocumentResult;
import com.yupi.springbootinit.service.chat.longdoc.model.MarkdownPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.MindMapNode;
import com.yupi.springbootinit.service.chat.longdoc.model.ParsedDocumentSnapshot;
import com.yupi.springbootinit.service.chat.longdoc.model.SectionSummaryPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.SummaryRewritePayload;
import com.yupi.springbootinit.service.chat.model.UploadedArticle;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LongDocumentSummaryWorkflowService {

    @Resource
    private DocumentParseOrchestrator documentParseOrchestrator;

    @Resource
    private ChunkSummaryMapper chunkSummaryMapper;

    @Resource
    private SectionSummaryMapper sectionSummaryMapper;

    @Resource
    private DocumentMemoryMapper documentMemoryMapper;

    @Resource
    private SummaryJobMapper summaryJobMapper;

    @Resource
    private ResultForSingleFileService resultForSingleFileService;

    @Resource
    private GenabstractForSingleFileService genabstractForSingleFileService;

    @Resource
    private AdjustForAbstractService adjustForAbstractService;

    @Resource
    private ChatPromptFactory chatPromptFactory;

    @Resource
    private StructuredJsonOutputService structuredJsonOutputService;

    @Resource
    private QwenChatGateway qwenChatGateway;

    @Resource
    private ModelResolver modelResolver;

    @Transactional(rollbackFor = Exception.class)
    public LongDocumentResult summarizeUploadedFile(UploadedArticle uploadedArticle,
                                                    GenChartByAiFromFileRequest request,
                                                    User user,
                                                    String sessionId) {
        if (uploadedArticle == null || uploadedArticle.getArticleFile() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        ParsedDocumentSnapshot snapshot = documentParseOrchestrator.ensureParsedFile(
                uploadedArticle.getArticleFile().getId(),
                uploadedArticle.getTitle(),
                uploadedArticle.getFileContent()
        );
        SummaryOptions options = SummaryOptions.fromFileRequest(request);
        return runSummaryPipeline(snapshot,
                options,
                user.getId(),
                uploadedArticle.getArticleFile().getId(),
                null,
                safeSessionId(sessionId));
    }

    @Transactional(rollbackFor = Exception.class)
    public LongDocumentResult summarizeText(InputArticleText inputArticleText,
                                            GenChartByAiFromTextRequest request,
                                            User user,
                                            String sessionId) {
        if (inputArticleText == null || StringUtils.isBlank(inputArticleText.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容不能为空");
        }
        ParsedDocumentSnapshot snapshot = documentParseOrchestrator.ensureParsedText(
                inputArticleText.getId(),
                inputArticleText.getTitle(),
                inputArticleText.getContent()
        );
        SummaryOptions options = SummaryOptions.fromTextRequest(request);
        return runSummaryPipeline(snapshot, options, user.getId(), null, inputArticleText.getId(), safeSessionId(sessionId));
    }

    @Transactional(rollbackFor = Exception.class)
    public LongDocumentResult rewriteSummary(GenabstractForSingleFile summaryRecord,
                                             ResultForSingleFile currentResult,
                                             String instruction,
                                             User user) {
        if (summaryRecord == null || currentResult == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "摘要记录不存在");
        }
        if (!summaryRecord.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        ParsedDocumentSnapshot snapshot = loadSnapshot(summaryRecord);
        DocumentMemory memory = ensureDocumentMemory(snapshot, modelResolver.resolveSummaryModel(null, false));
        List<Message> rewriteMessages = chatPromptFactory.buildSummaryRewriteMessages(
                snapshot.getDocument().getTitle(),
                buildMemoryJson(memory),
                currentResult.getAbstractContent(),
                currentResult.getOutline(),
                currentResult.getMindMap(),
                instruction
        );
        GenerationResult generationResult = qwenChatGateway.generate(
                rewriteMessages,
                modelResolver.resolveChatModel(null),
                false
        );
        SummaryRewritePayload payload = structuredJsonOutputService.parseOrRepair(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                SummaryRewritePayload.class,
                "{\"summary\":{\"markdown\":\"...\"},\"outline\":{\"markdown\":\"...\"},\"mindmap\":{\"id\":\"...\",\"children\":[]}}"
        );
        ResultForSingleFile newResult = new ResultForSingleFile();
        newResult.setAbstractContent(payload.getSummary() == null ? currentResult.getAbstractContent() : payload.getSummary().getMarkdown());
        newResult.setOutline(payload.getOutline() == null ? currentResult.getOutline() : payload.getOutline().getMarkdown());
        newResult.setMindMap(payload.getMindmap() == null ? currentResult.getMindMap() : structuredJsonOutputService.toJson(payload.getMindmap()));
        resultForSingleFileService.save(newResult);

        AdjustForAbstract adjustForAbstract = new AdjustForAbstract();
        adjustForAbstract.setGenAbstractId(summaryRecord.getId());
        adjustForAbstract.setPrompt(instruction);
        adjustForAbstract.setResultId(newResult.getId());
        adjustForAbstractService.save(adjustForAbstract);

        LongDocumentResult result = new LongDocumentResult();
        result.setDocumentId(snapshot.getDocument().getId());
        result.setLegacyRecordId(summaryRecord.getId());
        result.setSessionId(summaryRecord.getSession_id());
        result.setAbstractMarkdown(newResult.getAbstractContent());
        result.setOutlineMarkdown(newResult.getOutline());
        result.setMindMapJson(newResult.getMindMap());
        result.setReasoningContent(generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent());
        return result;
    }

    public ParsedDocumentSnapshot loadParsedDocumentByFileId(Long fileId) {
        return documentParseOrchestrator.loadSnapshotByFileId(fileId);
    }

    public DocumentMemory getCompletedDocumentMemory(Long documentId) {
        return documentMemoryMapper.selectOne(
                new QueryWrapper<DocumentMemory>()
                        .eq("document_id", documentId)
                        .eq("status", "COMPLETED")
                        .last("limit 1")
        );
    }

    public DocumentProfile ensureDocumentProfileForFile(Long fileId, String title, String rawContent) {
        ParsedDocumentSnapshot snapshot = documentParseOrchestrator.ensureParsedFile(fileId, title, rawContent);
        String model = modelResolver.resolveSummaryModel(null, false);
        ensureChunkSummaries(snapshot, model);
        ensureSectionSummaries(snapshot, model);
        DocumentMemory memory = ensureDocumentMemory(snapshot, model);
        return toDocumentProfile(snapshot, memory);
    }

    public DocumentProfile ensureDocumentProfileForText(Long textId, String title, String rawContent) {
        ParsedDocumentSnapshot snapshot = documentParseOrchestrator.ensureParsedText(textId, title, rawContent);
        String model = modelResolver.resolveSummaryModel(null, false);
        ensureChunkSummaries(snapshot, model);
        ensureSectionSummaries(snapshot, model);
        DocumentMemory memory = ensureDocumentMemory(snapshot, model);
        return toDocumentProfile(snapshot, memory);
    }

    private LongDocumentResult runSummaryPipeline(ParsedDocumentSnapshot snapshot,
                                                  SummaryOptions options,
                                                  Long userId,
                                                  Long fileId,
                                                  Long textId,
                                                  String sessionId) {
        SummaryJob job = createJob(snapshot.getDocument().getId(), "LONG_DOCUMENT_SUMMARY", options);
        int tokenUsage = 0;
        try {
            String model = modelResolver.resolveSummaryModel(options.getModel(), options.isDeepSearch());
            updateJob(job, "RUNNING", "CHUNK_SUMMARY", 10, null, null);
            ensureChunkSummaries(snapshot, model);
            updateJob(job, "RUNNING", "SECTION_SUMMARY", 45, null, null);
            ensureSectionSummaries(snapshot, model);
            updateJob(job, "RUNNING", "DOCUMENT_MEMORY", 70, null, null);
            DocumentMemory memory = ensureDocumentMemory(snapshot, model);
            updateJob(job, "RUNNING", "FINAL_OUTPUTS", 85, null, null);
            FinalOutputBundle bundle = generateFinalOutputs(snapshot.getDocument().getTitle(), memory, model, options);
            tokenUsage += bundle.getTokenUsage();
            ResultForSingleFile resultForSingleFile = new ResultForSingleFile();
            resultForSingleFile.setAbstractContent(bundle.getAbstractMarkdown());
            resultForSingleFile.setOutline(bundle.getOutlineMarkdown());
            resultForSingleFile.setMindMap(bundle.getMindMapJson());
            resultForSingleFileService.save(resultForSingleFile);

            GenabstractForSingleFile record = new GenabstractForSingleFile();
            record.setUserId(userId);
            record.setFileId(fileId);
            record.setTextId(textId);
            record.setSession_id(sessionId);
            record.setResultId(resultForSingleFile.getId());
            record.setModelId(null);
            record.setMode(options.getMode());
            record.setWordCount(options.getWordCount());
            record.setIsDeepSearch(options.isDeepSearch() ? 1 : 0);
            record.setIsInternet(options.isInternet() ? 1 : 0);
            record.setToken(tokenUsage);
            genabstractForSingleFileService.save(record);

            Map<String, Object> snapshotJson = new LinkedHashMap<>();
            snapshotJson.put("recordId", record.getId());
            snapshotJson.put("resultId", resultForSingleFile.getId());
            snapshotJson.put("documentId", snapshot.getDocument().getId());
            snapshotJson.put("memoryId", memory.getId());
            updateJob(job, "COMPLETED", "DONE", 100, null, structuredJsonOutputService.toJson(snapshotJson));

            LongDocumentResult result = new LongDocumentResult();
            result.setDocumentId(snapshot.getDocument().getId());
            result.setLegacyRecordId(record.getId());
            result.setSessionId(sessionId);
            result.setAbstractMarkdown(bundle.getAbstractMarkdown());
            result.setOutlineMarkdown(bundle.getOutlineMarkdown());
            result.setMindMapJson(bundle.getMindMapJson());
            result.setReasoningContent(bundle.getReasoningContent());
            return result;
        } catch (RuntimeException e) {
            log.error("Long document summary failed, documentId={}", snapshot.getDocument().getId(), e);
            updateJob(job, "FAILED", job.getStage(), job.getProgress(), e.getMessage(), job.getResultSnapshotJson());
            throw e;
        }
    }

    private void ensureChunkSummaries(ParsedDocumentSnapshot snapshot, String model) {
        List<DocumentChunk> chunks = snapshot.getSections().stream()
                .flatMap(section -> section.getChunks().stream())
                .collect(Collectors.toList());
        if (chunks.isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "文档切分后没有可用 chunk");
        }
        Map<Long, ChunkSummary> existing = chunkSummaryMapper.selectList(
                new QueryWrapper<ChunkSummary>().in("chunk_id", chunks.stream().map(DocumentChunk::getId).collect(Collectors.toList()))
        ).stream().collect(Collectors.toMap(ChunkSummary::getChunkId, item -> item, (left, right) -> right));
        for (ParsedDocumentSnapshot.SectionSlice slice : snapshot.getSections()) {
            for (DocumentChunk chunk : slice.getChunks()) {
                ChunkSummary chunkSummary = existing.get(chunk.getId());
                if (chunkSummary != null && "COMPLETED".equalsIgnoreCase(chunkSummary.getStatus())) {
                    continue;
                }
                log.info("Chunk summary start, documentId={}, sectionId={}, chunkId={}",
                        snapshot.getDocument().getId(), slice.getSection().getId(), chunk.getId());
                GenerationResult generationResult = qwenChatGateway.generate(
                        chatPromptFactory.buildChunkSummaryMessages(
                                snapshot.getDocument().getTitle(),
                                slice.getSection().getHeading(),
                                chunk.getText(),
                                chunk.getChunkIndex(),
                                chunk.getPageNo(),
                                chunk.getStartOffset(),
                                chunk.getEndOffset()
                        ),
                        model,
                        false
                );
                ChunkSummaryPayload payload = structuredJsonOutputService.parseOrRepair(
                        generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                        ChunkSummaryPayload.class,
                        chatPromptFactory.getChunkSummarySchema()
                );
                ChunkSummary entity = chunkSummary == null ? new ChunkSummary() : chunkSummary;
                entity.setChunkId(chunk.getId());
                entity.setShortSummary(payload.getShortSummary());
                entity.setKeywordsJson(structuredJsonOutputService.toJson(payload.getKeywords()));
                entity.setEntitiesJson(structuredJsonOutputService.toJson(payload.getEntities()));
                entity.setFactsJson(structuredJsonOutputService.toJson(payload.getFacts()));
                entity.setSourceReference(structuredJsonOutputService.toJson(payload.getSourceReference()));
                entity.setStatus("COMPLETED");
                if (entity.getId() == null) {
                    chunkSummaryMapper.insert(entity);
                } else {
                    chunkSummaryMapper.updateById(entity);
                }
                chunk.setSummaryStatus("COMPLETED");
            }
        }
    }

    private void ensureSectionSummaries(ParsedDocumentSnapshot snapshot, String model) {
        List<Long> sectionIds = snapshot.getSections().stream()
                .map(ParsedDocumentSnapshot.SectionSlice::getSection)
                .map(DocumentSection::getId)
                .collect(Collectors.toList());
        Map<Long, SectionSummary> existing = sectionSummaryMapper.selectList(
                new QueryWrapper<SectionSummary>().in("section_id", sectionIds)
        ).stream().collect(Collectors.toMap(SectionSummary::getSectionId, item -> item, (left, right) -> right));

        for (ParsedDocumentSnapshot.SectionSlice slice : snapshot.getSections()) {
            SectionSummary summary = existing.get(slice.getSection().getId());
            if (summary != null && "COMPLETED".equalsIgnoreCase(summary.getStatus())) {
                continue;
            }
            List<ChunkSummary> chunkSummaries = loadChunkSummaries(slice.getChunks());
            List<Map<String, Object>> chunkPayloads = new ArrayList<>();
            for (ChunkSummary chunkSummary : chunkSummaries) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("shortSummary", chunkSummary.getShortSummary());
                item.put("keywords", chunkSummary.getKeywordsJson());
                item.put("entities", chunkSummary.getEntitiesJson());
                item.put("facts", chunkSummary.getFactsJson());
                item.put("sourceReference", chunkSummary.getSourceReference());
                chunkPayloads.add(item);
            }
            GenerationResult generationResult = qwenChatGateway.generate(
                    chatPromptFactory.buildSectionSummaryMessages(
                            snapshot.getDocument().getTitle(),
                            slice.getSection().getHeading(),
                            structuredJsonOutputService.toJson(chunkPayloads)
                    ),
                    model,
                    false
            );
            SectionSummaryPayload payload = structuredJsonOutputService.parseOrRepair(
                    generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                    SectionSummaryPayload.class,
                    chatPromptFactory.getSectionSummarySchema()
            );
            SectionSummary entity = summary == null ? new SectionSummary() : summary;
            entity.setSectionId(slice.getSection().getId());
            entity.setSummary(payload.getSectionSummary());
            entity.setOutlineJson(structuredJsonOutputService.toJson(payload.getSectionOutline()));
            entity.setKeywordsJson(structuredJsonOutputService.toJson(payload.getSectionKeywords()));
            entity.setEntitiesJson(structuredJsonOutputService.toJson(payload.getSectionEntities()));
            entity.setStatus("COMPLETED");
            if (entity.getId() == null) {
                sectionSummaryMapper.insert(entity);
            } else {
                sectionSummaryMapper.updateById(entity);
            }
            slice.getSection().setSummaryStatus("COMPLETED");
        }
    }

    private DocumentMemory ensureDocumentMemory(ParsedDocumentSnapshot snapshot, String model) {
        DocumentMemory existing = documentMemoryMapper.selectOne(
                new QueryWrapper<DocumentMemory>()
                        .eq("document_id", snapshot.getDocument().getId())
                        .eq("status", "COMPLETED")
                        .last("limit 1")
        );
        if (existing != null) {
            return existing;
        }
        List<SectionSummary> sectionSummaries = sectionSummaryMapper.selectList(
                new QueryWrapper<SectionSummary>().in(
                        "section_id",
                        snapshot.getSections().stream()
                                .map(ParsedDocumentSnapshot.SectionSlice::getSection)
                                .map(DocumentSection::getId)
                                .collect(Collectors.toList())
                )
        );
        List<Map<String, Object>> payloads = new ArrayList<>();
        for (SectionSummary summary : sectionSummaries) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("sectionId", summary.getSectionId());
            item.put("summary", summary.getSummary());
            item.put("outline", summary.getOutlineJson());
            item.put("keywords", summary.getKeywordsJson());
            item.put("entities", summary.getEntitiesJson());
            payloads.add(item);
        }
        GenerationResult generationResult = qwenChatGateway.generate(
                chatPromptFactory.buildDocumentMemoryMessages(
                        snapshot.getDocument().getTitle(),
                        structuredJsonOutputService.toJson(payloads)
                ),
                model,
                false
        );
        DocumentMemoryPayload payload = structuredJsonOutputService.parseOrRepair(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                DocumentMemoryPayload.class,
                chatPromptFactory.getDocumentMemorySchema()
        );
        DocumentMemory memory = new DocumentMemory();
        memory.setDocumentId(snapshot.getDocument().getId());
        memory.setShortSummary(payload.getShortSummary());
        memory.setLongSummary(payload.getLongSummary());
        memory.setGlobalOutlineJson(structuredJsonOutputService.toJson(payload.getGlobalOutline()));
        memory.setThemesJson(structuredJsonOutputService.toJson(payload.getThemes()));
        memory.setEntityCardsJson(structuredJsonOutputService.toJson(payload.getEntityCards()));
        memory.setTimelineJson(structuredJsonOutputService.toJson(payload.getTimeline()));
        memory.setRelationGraphJson(structuredJsonOutputService.toJson(payload.getRelationGraph()));
        memory.setStatus("COMPLETED");
        documentMemoryMapper.insert(memory);
        return memory;
    }

    private FinalOutputBundle generateFinalOutputs(String title, DocumentMemory memory, String model, SummaryOptions options) {
        String memoryJson = buildMemoryJson(memory);
        FinalOutputBundle bundle = new FinalOutputBundle();

        GenerationResult abstractResult = qwenChatGateway.generate(
                chatPromptFactory.buildDocumentAbstractMessages(title, memoryJson, options.getWordCount()),
                model,
                options.isInternet()
        );
        MarkdownPayload abstractPayload = structuredJsonOutputService.parseOrRepair(
                abstractResult.getOutput().getChoices().get(0).getMessage().getContent(),
                MarkdownPayload.class,
                chatPromptFactory.getMarkdownSchema()
        );
        bundle.setAbstractMarkdown(abstractPayload.getMarkdown());
        bundle.setReasoningContent(abstractResult.getOutput().getChoices().get(0).getMessage().getReasoningContent());
        bundle.addTokenUsage(readTotalTokens(abstractResult));

        GenerationResult outlineResult = qwenChatGateway.generate(
                chatPromptFactory.buildOutlineMessages(title, memoryJson),
                model,
                false
        );
        MarkdownPayload outlinePayload = structuredJsonOutputService.parseOrRepair(
                outlineResult.getOutput().getChoices().get(0).getMessage().getContent(),
                MarkdownPayload.class,
                chatPromptFactory.getMarkdownSchema()
        );
        bundle.setOutlineMarkdown(outlinePayload.getMarkdown());
        bundle.addTokenUsage(readTotalTokens(outlineResult));

        GenerationResult mindmapResult = qwenChatGateway.generate(
                chatPromptFactory.buildMindMapMessages(title, memoryJson),
                model,
                false
        );
        MindMapNode mindMapNode = structuredJsonOutputService.parseOrRepair(
                mindmapResult.getOutput().getChoices().get(0).getMessage().getContent(),
                MindMapNode.class,
                chatPromptFactory.getMindmapSchema()
        );
        bundle.setMindMapJson(structuredJsonOutputService.toJson(mindMapNode));
        bundle.addTokenUsage(readTotalTokens(mindmapResult));
        return bundle;
    }

    private List<ChunkSummary> loadChunkSummaries(List<DocumentChunk> chunks) {
        if (chunks.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> chunkIds = chunks.stream().map(DocumentChunk::getId).collect(Collectors.toList());
        return chunkSummaryMapper.selectList(new QueryWrapper<ChunkSummary>().in("chunk_id", chunkIds));
    }

    private String buildMemoryJson(DocumentMemory memory) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("shortSummary", memory.getShortSummary());
        payload.put("longSummary", memory.getLongSummary());
        payload.put("globalOutline", memory.getGlobalOutlineJson());
        payload.put("themes", memory.getThemesJson());
        payload.put("entityCards", memory.getEntityCardsJson());
        payload.put("timeline", memory.getTimelineJson());
        payload.put("relationGraph", memory.getRelationGraphJson());
        return structuredJsonOutputService.toJson(payload);
    }

    private DocumentProfile toDocumentProfile(ParsedDocumentSnapshot snapshot, DocumentMemory memory) {
        DocumentProfile profile = new DocumentProfile();
        profile.setDocumentId(snapshot.getDocument().getId());
        profile.setTitle(snapshot.getDocument().getTitle());
        profile.setShortSummary(memory.getShortSummary());
        profile.setLongSummary(memory.getLongSummary());
        profile.setThemes(parseStringList(memory.getThemesJson()));
        profile.setOutline(parseStringList(memory.getGlobalOutlineJson()));
        profile.setEntities(extractEntityNames(memory.getEntityCardsJson()));
        profile.setKeywords(collectSectionKeywords(snapshot));
        return profile;
    }

    private List<String> collectSectionKeywords(ParsedDocumentSnapshot snapshot) {
        List<Long> sectionIds = snapshot.getSections().stream()
                .map(ParsedDocumentSnapshot.SectionSlice::getSection)
                .map(DocumentSection::getId)
                .collect(Collectors.toList());
        if (sectionIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<SectionSummary> sectionSummaries = sectionSummaryMapper.selectList(
                new QueryWrapper<SectionSummary>().in("section_id", sectionIds)
        );
        List<String> keywords = new ArrayList<>();
        for (SectionSummary sectionSummary : sectionSummaries) {
            keywords.addAll(parseStringList(sectionSummary.getKeywordsJson()));
        }
        return keywords.stream().distinct().limit(20).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<String> extractEntityNames(String json) {
        List<String> names = new ArrayList<>();
        Object value = structuredJsonOutputService.fromJson(
                StringUtils.defaultIfBlank(json, "[]"),
                List.class
        );
        if (value instanceof List<?>) {
            for (Object item : (List<Object>) value) {
                if (item instanceof Map<?, ?> map) {
                    Object name = map.get("name");
                    if (name != null) {
                        names.add(String.valueOf(name));
                    }
                }
            }
        }
        return names.stream().distinct().limit(20).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<String> parseStringList(String json) {
        Object value = structuredJsonOutputService.fromJson(
                StringUtils.defaultIfBlank(json, "[]"),
                List.class
        );
        if (!(value instanceof List<?> list)) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(String::valueOf)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }

    private ParsedDocumentSnapshot loadSnapshot(GenabstractForSingleFile summaryRecord) {
        if (summaryRecord.getFileId() != null) {
            return documentParseOrchestrator.loadSnapshotByFileId(summaryRecord.getFileId());
        }
        if (summaryRecord.getTextId() != null) {
            var parsedDocument = documentParseOrchestrator.findLatestByTextId(summaryRecord.getTextId());
            if (parsedDocument == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "原始文本解析结果不存在");
            }
            return documentParseOrchestrator.loadSnapshotByDocumentId(parsedDocument.getId());
        }
        throw new BusinessException(ErrorCode.OPERATION_ERROR, "摘要记录缺少原始输入");
    }

    private SummaryJob createJob(Long documentId, String jobType, SummaryOptions options) {
        SummaryJob job = new SummaryJob();
        job.setDocumentId(documentId);
        job.setJobType(jobType);
        job.setStatus("PENDING");
        job.setStage("INIT");
        job.setProgress(0);
        job.setRetryCount(0);
        job.setPayloadJson(structuredJsonOutputService.toJson(options));
        job.setStartedAt(new Date());
        summaryJobMapper.insert(job);
        return job;
    }

    private void updateJob(SummaryJob job,
                           String status,
                           String stage,
                           Integer progress,
                           String errorMessage,
                           String snapshotJson) {
        job.setStatus(status);
        job.setStage(stage);
        job.setProgress(progress);
        job.setErrorMessage(errorMessage);
        job.setResultSnapshotJson(snapshotJson);
        if ("COMPLETED".equalsIgnoreCase(status) || "FAILED".equalsIgnoreCase(status)) {
            job.setFinishedAt(new Date());
        }
        summaryJobMapper.updateById(job);
    }

    private int readTotalTokens(GenerationResult generationResult) {
        return generationResult.getUsage() == null || generationResult.getUsage().getTotalTokens() == null
                ? 0
                : generationResult.getUsage().getTotalTokens();
    }

    private String safeSessionId(String sessionId) {
        return StringUtils.isBlank(sessionId) ? UUID.randomUUID().toString() : sessionId;
    }

    private static class FinalOutputBundle {
        private String abstractMarkdown;
        private String outlineMarkdown;
        private String mindMapJson;
        private String reasoningContent;
        private int tokenUsage;

        public String getAbstractMarkdown() {
            return abstractMarkdown;
        }

        public void setAbstractMarkdown(String abstractMarkdown) {
            this.abstractMarkdown = abstractMarkdown;
        }

        public String getOutlineMarkdown() {
            return outlineMarkdown;
        }

        public void setOutlineMarkdown(String outlineMarkdown) {
            this.outlineMarkdown = outlineMarkdown;
        }

        public String getMindMapJson() {
            return mindMapJson;
        }

        public void setMindMapJson(String mindMapJson) {
            this.mindMapJson = mindMapJson;
        }

        public String getReasoningContent() {
            return reasoningContent;
        }

        public void setReasoningContent(String reasoningContent) {
            this.reasoningContent = reasoningContent;
        }

        public int getTokenUsage() {
            return tokenUsage;
        }

        public void addTokenUsage(int tokenUsage) {
            this.tokenUsage += tokenUsage;
        }
    }

    private static class SummaryOptions {
        private String mode;
        private Integer wordCount;
        private String model;
        private boolean deepSearch;
        private boolean internet;

        public static SummaryOptions fromFileRequest(GenChartByAiFromFileRequest request) {
            SummaryOptions options = new SummaryOptions();
            if (request != null) {
                options.mode = request.getMode();
                options.wordCount = request.getWordCount();
                options.model = request.getModel();
                options.deepSearch = request.isDeepSearch();
                options.internet = request.isInternet();
            }
            return options;
        }

        public static SummaryOptions fromTextRequest(GenChartByAiFromTextRequest request) {
            SummaryOptions options = new SummaryOptions();
            if (request != null) {
                options.mode = request.getMode();
                options.wordCount = request.getWordCount();
                options.model = request.getModel();
                options.deepSearch = request.isDeepSearch();
                options.internet = request.isInternet();
            }
            return options;
        }

        public String getMode() {
            return mode;
        }

        public Integer getWordCount() {
            return wordCount;
        }

        public String getModel() {
            return model;
        }

        public boolean isDeepSearch() {
            return deepSearch;
        }

        public boolean isInternet() {
            return internet;
        }
    }
}
