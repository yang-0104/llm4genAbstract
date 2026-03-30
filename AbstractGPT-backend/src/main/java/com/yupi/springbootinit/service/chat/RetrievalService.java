package com.yupi.springbootinit.service.chat;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.mapper.ChunkSummaryMapper;
import com.yupi.springbootinit.mapper.DocumentChunkMapper;
import com.yupi.springbootinit.mapper.DocumentSectionMapper;
import com.yupi.springbootinit.model.entity.ChunkSummary;
import com.yupi.springbootinit.model.entity.DocumentChunk;
import com.yupi.springbootinit.model.entity.DocumentSection;
import com.yupi.springbootinit.service.chat.longdoc.model.RetrievedChunk;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RetrievalService {

    @Resource
    private DocumentChunkMapper documentChunkMapper;

    @Resource
    private DocumentSectionMapper documentSectionMapper;

    @Resource
    private ChunkSummaryMapper chunkSummaryMapper;

    public List<RetrievedChunk> retrieve(Long documentId, String query, int limit) {
        List<DocumentChunk> chunks = documentChunkMapper.selectList(
                new QueryWrapper<DocumentChunk>()
                        .eq("document_id", documentId)
                        .orderByAsc("chunk_index")
        );
        if (chunks.isEmpty()) {
            return new ArrayList<>();
        }
        List<DocumentSection> sections = documentSectionMapper.selectList(
                new QueryWrapper<DocumentSection>().eq("document_id", documentId)
        );
        Map<Long, String> sectionHeadingMap = sections.stream()
                .collect(Collectors.toMap(DocumentSection::getId, DocumentSection::getHeading, (left, right) -> right));
        Map<Long, ChunkSummary> summaryMap = chunkSummaryMapper.selectList(
                new QueryWrapper<ChunkSummary>().in("chunk_id", chunks.stream().map(DocumentChunk::getId).collect(Collectors.toList()))
        ).stream().collect(Collectors.toMap(ChunkSummary::getChunkId, item -> item, (left, right) -> right));

        Set<String> queryTerms = tokenize(query);
        List<RetrievedChunk> retrievedChunks = new ArrayList<>();
        for (DocumentChunk chunk : chunks) {
            RetrievedChunk retrievedChunk = new RetrievedChunk();
            retrievedChunk.setChunk(chunk);
            retrievedChunk.setSectionHeading(sectionHeadingMap.getOrDefault(chunk.getSectionId(), "正文"));
            ChunkSummary chunkSummary = summaryMap.get(chunk.getId());
            retrievedChunk.setChunkSummary(chunkSummary == null ? null : chunkSummary.getShortSummary());
            retrievedChunk.setScore(scoreChunk(queryTerms, chunk, chunkSummary));
            retrievedChunks.add(retrievedChunk);
        }
        List<RetrievedChunk> topHits = retrievedChunks.stream()
                .sorted(Comparator.comparing(RetrievedChunk::getScore).reversed())
                .filter(item -> item.getScore() > 0)
                .limit(limit)
                .collect(Collectors.toList());
        if (topHits.isEmpty()) {
            topHits = retrievedChunks.stream()
                    .sorted(Comparator.comparing(item -> item.getChunk().getChunkIndex()))
                    .limit(Math.max(1, Math.min(limit, retrievedChunks.size())))
                    .collect(Collectors.toList());
        }
        log.info("Retrieval hits, documentId={}, query={}, hitCount={}", documentId, query, topHits.size());
        return topHits;
    }

    private double scoreChunk(Set<String> queryTerms, DocumentChunk chunk, ChunkSummary chunkSummary) {
        if (queryTerms.isEmpty()) {
            return 0D;
        }
        String haystack = StringUtils.lowerCase(StringUtils.defaultString(chunk.getText()) + " " +
                (chunkSummary == null ? "" : StringUtils.defaultString(chunkSummary.getShortSummary()) + " " +
                        StringUtils.defaultString(chunkSummary.getKeywordsJson())));
        double score = 0;
        for (String term : queryTerms) {
            if (haystack.contains(term)) {
                score += 2.0;
            }
            if (StringUtils.containsIgnoreCase(StringUtils.defaultString(chunk.getText()), term)) {
                score += 1.5;
            }
        }
        if (chunkSummary != null && StringUtils.isNotBlank(chunkSummary.getShortSummary())) {
            score += 0.5;
        }
        return score;
    }

    private Set<String> tokenize(String text) {
        Set<String> terms = new LinkedHashSet<>();
        String normalized = StringUtils.trimToEmpty(text).toLowerCase();
        StringBuilder asciiWord = new StringBuilder();
        for (int i = 0; i < normalized.length(); i++) {
            char current = normalized.charAt(i);
            if (Character.isLetterOrDigit(current)) {
                asciiWord.append(current);
                continue;
            }
            if (asciiWord.length() > 0) {
                terms.add(asciiWord.toString());
                asciiWord.setLength(0);
            }
            if (isCjk(current)) {
                terms.add(String.valueOf(current));
            }
        }
        if (asciiWord.length() > 0) {
            terms.add(asciiWord.toString());
        }
        return terms;
    }

    private boolean isCjk(char ch) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
        return Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS.equals(block)
                || Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS.equals(block)
                || Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A.equals(block);
    }
}
