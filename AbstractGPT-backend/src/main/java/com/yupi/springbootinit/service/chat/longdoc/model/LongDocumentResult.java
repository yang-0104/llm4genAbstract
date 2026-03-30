package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

@Data
public class LongDocumentResult {

    private Long documentId;

    private Long legacyRecordId;

    private String sessionId;

    private String abstractMarkdown;

    private String outlineMarkdown;

    private String mindMapJson;

    private String reasoningContent;
}
