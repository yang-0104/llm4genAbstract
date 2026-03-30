package com.yupi.springbootinit.service.chat;

import com.yupi.springbootinit.model.entity.DocumentChunk;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class ChunkingStrategyTest {

    private final ChunkingStrategy chunkingStrategy = new ChunkingStrategy();

    @Test
    void shouldCreateMultipleChunksForLongSection() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 3000; i++) {
            builder.append("测试文本");
        }

        List<DocumentChunk> chunks = chunkingStrategy.chunkSection(1L, 2L, builder.toString(), 0);

        Assertions.assertFalse(chunks.isEmpty());
        Assertions.assertTrue(chunks.size() > 1);
        Assertions.assertEquals(0, chunks.get(0).getStartOffset());
        Assertions.assertTrue(chunks.get(chunks.size() - 1).getEndOffset() <= builder.length());
    }

    @Test
    void shouldEstimateTokenCount() {
        int tokens = chunkingStrategy.estimateTokens("这是一个用于测试 token 估算的方法。");
        Assertions.assertTrue(tokens > 0);
    }
}
