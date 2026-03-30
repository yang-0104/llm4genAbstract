package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class PassageExplanationPayload {

    private String explanation;

    private List<ReadingAnswerPayload.CitationCandidate> citations;
}
