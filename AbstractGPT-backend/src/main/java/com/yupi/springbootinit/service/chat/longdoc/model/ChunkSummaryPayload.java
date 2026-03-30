package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class ChunkSummaryPayload {

    private String shortSummary;

    private List<String> keywords;

    private List<String> entities;

    private List<String> facts;

    private SourceReference sourceReference;

    @Data
    public static class SourceReference {
        private String section;
        private Integer pageNo;
        private Integer startOffset;
        private Integer endOffset;
        private Integer chunkIndex;
    }
}
