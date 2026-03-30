package com.yupi.springbootinit.service.chat.longdoc.model;

import com.yupi.springbootinit.model.entity.DocumentChunk;
import lombok.Data;

@Data
public class RetrievedChunk {

    private DocumentChunk chunk;

    private String sectionHeading;

    private String chunkSummary;

    private double score;
}
