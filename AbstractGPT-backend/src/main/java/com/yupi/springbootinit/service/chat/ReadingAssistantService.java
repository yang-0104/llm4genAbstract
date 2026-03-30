package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.mapper.SectionSummaryMapper;
import com.yupi.springbootinit.model.entity.DocumentMemory;
import com.yupi.springbootinit.model.entity.SectionSummary;
import com.yupi.springbootinit.model.vo.CitationVO;
import com.yupi.springbootinit.service.chat.adapter.QwenChatGateway;
import com.yupi.springbootinit.service.chat.longdoc.model.PassageExplanationPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.ParsedDocumentSnapshot;
import com.yupi.springbootinit.service.chat.longdoc.model.ReadingAnswerPayload;
import com.yupi.springbootinit.service.chat.longdoc.model.RetrievedChunk;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReadingAssistantService {

    @Resource
    private LongDocumentSummaryWorkflowService longDocumentSummaryWorkflowService;

    @Resource
    private DocumentParseOrchestrator documentParseOrchestrator;

    @Resource
    private RetrievalService retrievalService;

    @Resource
    private CitationAssembler citationAssembler;

    @Resource
    private SectionSummaryMapper sectionSummaryMapper;

    @Resource
    private ChatPromptFactory chatPromptFactory;

    @Resource
    private StructuredJsonOutputService structuredJsonOutputService;

    @Resource
    private QwenChatGateway qwenChatGateway;

    @Resource
    private ModelResolver modelResolver;

    public ReadingAnswerResult answerQuestion(Long fileId, String title, String rawContent, String question) {
        longDocumentSummaryWorkflowService.ensureDocumentProfileForFile(fileId, title, rawContent);
        ParsedDocumentSnapshot snapshot = documentParseOrchestrator.loadSnapshotByFileId(fileId);
        DocumentMemory memory = longDocumentSummaryWorkflowService.getCompletedDocumentMemory(snapshot.getDocument().getId());
        List<RetrievedChunk> retrievedChunks = retrievalService.retrieve(snapshot.getDocument().getId(), question, 6);
        List<Long> sectionIds = snapshot.getSections().stream()
                .map(ParsedDocumentSnapshot.SectionSlice::getSection)
                .map(section -> section.getId())
                .collect(Collectors.toList());
        List<SectionSummary> sectionSummaries = sectionIds.isEmpty()
                ? new ArrayList<>()
                : sectionSummaryMapper.selectList(new QueryWrapper<SectionSummary>().in("section_id", sectionIds));
        GenerationResult generationResult = qwenChatGateway.generate(
                chatPromptFactory.buildReadingQaMessages(
                        snapshot.getDocument().getTitle(),
                        question,
                        buildMemoryJson(memory),
                        buildSectionSummaryJson(sectionSummaries),
                        buildRetrievedChunksJson(retrievedChunks)
                ),
                modelResolver.resolveChatModel(null),
                false
        );
        ReadingAnswerPayload payload = structuredJsonOutputService.parseOrRepair(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                ReadingAnswerPayload.class,
                chatPromptFactory.getReadingQaSchema()
        );
        ReadingAnswerResult result = new ReadingAnswerResult();
        result.setAnswer(payload.getAnswer());
        result.setReasoningContent(generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent());
        result.setCitations(citationAssembler.assemble(retrievedChunks, payload));
        return result;
    }

    public ReadingAnswerResult explainPassage(Long fileId, String title, String rawContent, String passage) {
        longDocumentSummaryWorkflowService.ensureDocumentProfileForFile(fileId, title, rawContent);
        ParsedDocumentSnapshot snapshot = documentParseOrchestrator.loadSnapshotByFileId(fileId);
        DocumentMemory memory = longDocumentSummaryWorkflowService.getCompletedDocumentMemory(snapshot.getDocument().getId());
        List<RetrievedChunk> retrievedChunks = retrievalService.retrieve(snapshot.getDocument().getId(), passage, 4);
        List<Long> sectionIds = snapshot.getSections().stream()
                .map(ParsedDocumentSnapshot.SectionSlice::getSection)
                .map(section -> section.getId())
                .collect(Collectors.toList());
        List<SectionSummary> sectionSummaries = sectionIds.isEmpty()
                ? new ArrayList<>()
                : sectionSummaryMapper.selectList(new QueryWrapper<SectionSummary>().in("section_id", sectionIds));
        GenerationResult generationResult = qwenChatGateway.generate(
                chatPromptFactory.buildPassageExplanationMessages(
                        snapshot.getDocument().getTitle(),
                        passage,
                        buildMemoryJson(memory),
                        buildSectionSummaryJson(sectionSummaries),
                        buildRetrievedChunksJson(retrievedChunks)
                ),
                modelResolver.resolveChatModel(null),
                false
        );
        PassageExplanationPayload payload = structuredJsonOutputService.parseOrRepair(
                generationResult.getOutput().getChoices().get(0).getMessage().getContent(),
                PassageExplanationPayload.class,
                chatPromptFactory.getPassageExplanationSchema()
        );
        ReadingAnswerResult result = new ReadingAnswerResult();
        result.setAnswer(payload.getExplanation());
        result.setReasoningContent(generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent());
        ReadingAnswerPayload citationPayload = new ReadingAnswerPayload();
        citationPayload.setCitations(payload.getCitations());
        result.setCitations(citationAssembler.assemble(retrievedChunks, citationPayload));
        return result;
    }

    private String buildMemoryJson(DocumentMemory memory) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("shortSummary", memory == null ? null : memory.getShortSummary());
        payload.put("longSummary", memory == null ? null : memory.getLongSummary());
        payload.put("themes", memory == null ? null : memory.getThemesJson());
        payload.put("outline", memory == null ? null : memory.getGlobalOutlineJson());
        return structuredJsonOutputService.toJson(payload);
    }

    private String buildSectionSummaryJson(List<SectionSummary> sectionSummaries) {
        List<Map<String, Object>> payload = new ArrayList<>();
        for (SectionSummary sectionSummary : sectionSummaries) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("sectionId", sectionSummary.getSectionId());
            item.put("summary", sectionSummary.getSummary());
            item.put("outline", sectionSummary.getOutlineJson());
            payload.add(item);
        }
        return structuredJsonOutputService.toJson(payload);
    }

    private String buildRetrievedChunksJson(List<RetrievedChunk> retrievedChunks) {
        List<Map<String, Object>> payload = new ArrayList<>();
        for (RetrievedChunk retrievedChunk : retrievedChunks) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("chunkId", retrievedChunk.getChunk().getId());
            item.put("section", retrievedChunk.getSectionHeading());
            item.put("text", retrievedChunk.getChunk().getText());
            item.put("summary", retrievedChunk.getChunkSummary());
            item.put("pageNo", retrievedChunk.getChunk().getPageNo());
            item.put("startOffset", retrievedChunk.getChunk().getStartOffset());
            item.put("endOffset", retrievedChunk.getChunk().getEndOffset());
            payload.add(item);
        }
        return structuredJsonOutputService.toJson(payload);
    }

    public static class ReadingAnswerResult {
        private String answer;
        private String reasoningContent;
        private List<CitationVO> citations;

        public String getAnswer() {
            return answer;
        }

        public void setAnswer(String answer) {
            this.answer = answer;
        }

        public String getReasoningContent() {
            return reasoningContent;
        }

        public void setReasoningContent(String reasoningContent) {
            this.reasoningContent = reasoningContent;
        }

        public List<CitationVO> getCitations() {
            return citations;
        }

        public void setCitations(List<CitationVO> citations) {
            this.citations = citations;
        }
    }
}
