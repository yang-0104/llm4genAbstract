package com.yupi.springbootinit.service.chat;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.mapper.DocumentChunkMapper;
import com.yupi.springbootinit.mapper.DocumentMemoryMapper;
import com.yupi.springbootinit.mapper.DocumentSectionMapper;
import com.yupi.springbootinit.mapper.ParsedDocumentMapper;
import com.yupi.springbootinit.mapper.SectionSummaryMapper;
import com.yupi.springbootinit.mapper.ChunkSummaryMapper;
import com.yupi.springbootinit.model.entity.DocumentChunk;
import com.yupi.springbootinit.model.entity.DocumentMemory;
import com.yupi.springbootinit.model.entity.DocumentSection;
import com.yupi.springbootinit.model.entity.ParsedDocument;
import com.yupi.springbootinit.model.entity.SectionSummary;
import com.yupi.springbootinit.model.entity.ChunkSummary;
import com.yupi.springbootinit.service.chat.longdoc.model.ParsedDocumentSnapshot;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DocumentParseOrchestrator {

    @Resource
    private ParsedDocumentMapper parsedDocumentMapper;

    @Resource
    private DocumentSectionMapper documentSectionMapper;

    @Resource
    private DocumentChunkMapper documentChunkMapper;

    @Resource
    private ChunkSummaryMapper chunkSummaryMapper;

    @Resource
    private SectionSummaryMapper sectionSummaryMapper;

    @Resource
    private DocumentMemoryMapper documentMemoryMapper;

    @Resource
    private DocumentStructureBuilder documentStructureBuilder;

    @Resource
    private ChunkingStrategy chunkingStrategy;

    @Transactional(rollbackFor = Exception.class)
    public ParsedDocumentSnapshot ensureParsedFile(Long fileId, String title, String rawText) {
        if (fileId == null || fileId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        ParsedDocument existing = findLatestByFileId(fileId);
        if (existing != null && "COMPLETED".equalsIgnoreCase(existing.getParseStatus())) {
            return loadSnapshot(existing.getId());
        }
        return parseAndPersist(existing, fileId, null, title, rawText, "FILE");
    }

    @Transactional(rollbackFor = Exception.class)
    public ParsedDocumentSnapshot ensureParsedText(Long textId, String title, String rawText) {
        if (textId == null || textId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文本不能为空");
        }
        ParsedDocument existing = findLatestByTextId(textId);
        if (existing != null && "COMPLETED".equalsIgnoreCase(existing.getParseStatus())) {
            return loadSnapshot(existing.getId());
        }
        return parseAndPersist(existing, null, textId, title, rawText, "TEXT");
    }

    public ParsedDocumentSnapshot loadSnapshotByFileId(Long fileId) {
        ParsedDocument document = findLatestByFileId(fileId);
        if (document == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "找不到文档解析结果");
        }
        return loadSnapshot(document.getId());
    }

    public ParsedDocumentSnapshot loadSnapshotByDocumentId(Long documentId) {
        return loadSnapshot(documentId);
    }

    public ParsedDocument findLatestByFileId(Long fileId) {
        List<ParsedDocument> documents = parsedDocumentMapper.selectList(
                new QueryWrapper<ParsedDocument>()
                        .eq("file_id", fileId)
                        .orderByDesc("update_time")
        );
        return documents.isEmpty() ? null : documents.get(0);
    }

    public ParsedDocument findLatestByTextId(Long textId) {
        List<ParsedDocument> documents = parsedDocumentMapper.selectList(
                new QueryWrapper<ParsedDocument>()
                        .eq("text_id", textId)
                        .orderByDesc("update_time")
        );
        return documents.isEmpty() ? null : documents.get(0);
    }

    private ParsedDocumentSnapshot loadSnapshot(Long documentId) {
        ParsedDocument document = parsedDocumentMapper.selectById(documentId);
        if (document == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "找不到文档解析结果");
        }
        List<DocumentSection> sections = documentSectionMapper.selectList(
                new QueryWrapper<DocumentSection>()
                        .eq("document_id", documentId)
                        .orderByAsc("order_no")
        );
        List<DocumentChunk> chunks = documentChunkMapper.selectList(
                new QueryWrapper<DocumentChunk>()
                        .eq("document_id", documentId)
                        .orderByAsc("chunk_index")
        );
        Map<Long, List<DocumentChunk>> chunkGroup = chunks.stream()
                .collect(Collectors.groupingBy(DocumentChunk::getSectionId));
        ParsedDocumentSnapshot snapshot = new ParsedDocumentSnapshot();
        snapshot.setDocument(document);
        String cleanedText = StringUtils.defaultString(document.getCleanedText());
        List<ParsedDocumentSnapshot.SectionSlice> sectionSlices = new ArrayList<>();
        for (DocumentSection section : sections.stream().sorted(Comparator.comparing(DocumentSection::getOrderNo)).collect(Collectors.toList())) {
            ParsedDocumentSnapshot.SectionSlice slice = new ParsedDocumentSnapshot.SectionSlice();
            slice.setSection(section);
            int start = Math.max(0, section.getStartOffset() == null ? 0 : section.getStartOffset());
            int end = Math.min(cleanedText.length(), section.getEndOffset() == null ? cleanedText.length() : section.getEndOffset());
            slice.setSectionText(start < end ? cleanedText.substring(start, end) : "");
            slice.setChunks(chunkGroup.getOrDefault(section.getId(), new ArrayList<>()).stream()
                    .sorted(Comparator.comparing(DocumentChunk::getChunkIndex))
                    .collect(Collectors.toList()));
            sectionSlices.add(slice);
        }
        snapshot.setSections(sectionSlices);
        return snapshot;
    }

    private ParsedDocumentSnapshot parseAndPersist(ParsedDocument existing,
                                                   Long fileId,
                                                   Long textId,
                                                   String title,
                                                   String rawText,
                                                   String sourceType) {
        String cleanedText = documentStructureBuilder.cleanText(rawText);
        if (StringUtils.isBlank(cleanedText)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文档内容为空");
        }
        ParsedDocument document = existing == null ? new ParsedDocument() : existing;
        document.setFileId(fileId);
        document.setTextId(textId);
        document.setTitle(StringUtils.defaultIfBlank(title, "未命名文档"));
        document.setSourceType(sourceType);
        document.setRawText(rawText);
        document.setCleanedText(cleanedText);
        document.setTotalTokens(chunkingStrategy.estimateTokens(cleanedText));
        document.setParseStatus("RUNNING");
        if (document.getId() == null) {
            parsedDocumentMapper.insert(document);
        } else {
            parsedDocumentMapper.updateById(document);
            cleanupDocumentArtifacts(document.getId());
        }
        log.info("Start parsing document={}, sourceType={}", document.getId(), sourceType);
        List<DocumentStructureBuilder.StructuredSection> structuredSections = documentStructureBuilder.buildSections(cleanedText);
        List<ParsedDocumentSnapshot.SectionSlice> sectionSlices = new ArrayList<>();
        for (DocumentStructureBuilder.StructuredSection structuredSection : structuredSections) {
            DocumentSection section = new DocumentSection();
            section.setDocumentId(document.getId());
            section.setParentSectionId(null);
            section.setHeading(structuredSection.getHeading());
            section.setLevel(structuredSection.getLevel());
            section.setOrderNo(structuredSection.getOrderNo());
            section.setStartOffset(structuredSection.getStartOffset());
            section.setEndOffset(structuredSection.getEndOffset());
            section.setPageNo(structuredSection.getPageNo());
            section.setSummaryStatus("PENDING");
            documentSectionMapper.insert(section);

            List<DocumentChunk> chunks = chunkingStrategy.chunkSection(
                    document.getId(),
                    section.getId(),
                    structuredSection.getText(),
                    structuredSection.getStartOffset()
            );
            for (DocumentChunk chunk : chunks) {
                documentChunkMapper.insert(chunk);
            }
            ParsedDocumentSnapshot.SectionSlice slice = new ParsedDocumentSnapshot.SectionSlice();
            slice.setSection(section);
            slice.setSectionText(structuredSection.getText());
            slice.setChunks(chunks);
            sectionSlices.add(slice);
        }
        document.setParseStatus("COMPLETED");
        parsedDocumentMapper.updateById(document);
        ParsedDocumentSnapshot snapshot = new ParsedDocumentSnapshot();
        snapshot.setDocument(document);
        snapshot.setSections(sectionSlices);
        log.info("Finished parsing document={}, sections={}, chunks={}",
                document.getId(),
                sectionSlices.size(),
                sectionSlices.stream().mapToInt(item -> item.getChunks().size()).sum());
        return snapshot;
    }

    private void cleanupDocumentArtifacts(Long documentId) {
        List<DocumentChunk> oldChunks = documentChunkMapper.selectList(new QueryWrapper<DocumentChunk>().eq("document_id", documentId));
        List<DocumentSection> oldSections = documentSectionMapper.selectList(new QueryWrapper<DocumentSection>().eq("document_id", documentId));
        if (!oldChunks.isEmpty()) {
            chunkSummaryMapper.delete(new QueryWrapper<ChunkSummary>().in("chunk_id", oldChunks.stream().map(DocumentChunk::getId).collect(Collectors.toList())));
        }
        if (!oldSections.isEmpty()) {
            sectionSummaryMapper.delete(new QueryWrapper<SectionSummary>().in("section_id", oldSections.stream().map(DocumentSection::getId).collect(Collectors.toList())));
        }
        documentMemoryMapper.delete(new QueryWrapper<DocumentMemory>().eq("document_id", documentId));
        documentChunkMapper.delete(new QueryWrapper<DocumentChunk>().eq("document_id", documentId));
        documentSectionMapper.delete(new QueryWrapper<DocumentSection>().eq("document_id", documentId));
    }
}
