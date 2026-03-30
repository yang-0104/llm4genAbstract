package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class ReadingAnswerPayload {

    private String answer;

    private List<CitationCandidate> citations;

    @Data
    public static class CitationCandidate {
        private Long chunkId;
        private String quote;
        private String reason;
    }
}
