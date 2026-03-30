package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

@Data
public class SummaryRewritePayload {

    private MarkdownPayload summary;

    private MarkdownPayload outline;

    private MindMapNode mindmap;
}
