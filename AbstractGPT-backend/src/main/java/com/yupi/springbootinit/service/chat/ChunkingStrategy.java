package com.yupi.springbootinit.service.chat;

import com.yupi.springbootinit.model.entity.DocumentChunk;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ChunkingStrategy {

    private static final int DEFAULT_MAX_TOKENS = 900;
    private static final int DEFAULT_OVERLAP_TOKENS = 120;
    private static final int APPROX_CHARS_PER_TOKEN = 2;
    private static final int APPROX_CHARS_PER_PAGE = 1800;

    public List<DocumentChunk> chunkSection(Long documentId,
                                            Long sectionId,
                                            String sectionText,
                                            Integer sectionStartOffset) {
        List<DocumentChunk> chunks = new ArrayList<>();
        String safeText = StringUtils.trimToEmpty(sectionText);
        if (StringUtils.isBlank(safeText)) {
            return chunks;
        }
        int safeStartOffset = sectionStartOffset == null ? 0 : sectionStartOffset;
        int maxChars = DEFAULT_MAX_TOKENS * APPROX_CHARS_PER_TOKEN;
        int overlapChars = DEFAULT_OVERLAP_TOKENS * APPROX_CHARS_PER_TOKEN;
        int start = 0;
        int chunkIndex = 0;
        while (start < safeText.length()) {
            int end = Math.min(safeText.length(), start + maxChars);
            if (end < safeText.length()) {
                int breakPoint = findBreakPoint(safeText, start, end);
                if (breakPoint > start) {
                    end = breakPoint;
                }
            }
            String chunkText = StringUtils.trimToEmpty(safeText.substring(start, end));
            if (StringUtils.isBlank(chunkText)) {
                start = Math.max(end, start + 1);
                continue;
            }
            int realStartOffset = safeStartOffset + start;
            int realEndOffset = safeStartOffset + end;
            DocumentChunk chunk = new DocumentChunk();
            chunk.setDocumentId(documentId);
            chunk.setSectionId(sectionId);
            chunk.setChunkIndex(chunkIndex++);
            chunk.setText(chunkText);
            chunk.setTokenCount(estimateTokens(chunkText));
            chunk.setPageNo(realStartOffset / APPROX_CHARS_PER_PAGE + 1);
            chunk.setStartOffset(realStartOffset);
            chunk.setEndOffset(realEndOffset);
            chunk.setEmbeddingStatus("NOT_READY");
            chunk.setSummaryStatus("PENDING");
            chunks.add(chunk);
            if (end >= safeText.length()) {
                break;
            }
            start = Math.max(end - overlapChars, start + 1);
        }
        return chunks;
    }

    public int estimateTokens(String text) {
        String safeText = StringUtils.trimToEmpty(text);
        if (safeText.isEmpty()) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil((double) safeText.length() / APPROX_CHARS_PER_TOKEN));
    }

    private int findBreakPoint(String text, int start, int end) {
        int minBreak = start + (end - start) / 2;
        for (int i = end; i > minBreak; i--) {
            char current = text.charAt(i - 1);
            if (current == '\n' || current == '。' || current == '！' || current == '？' || current == '.') {
                return i;
            }
        }
        return end;
    }
}
