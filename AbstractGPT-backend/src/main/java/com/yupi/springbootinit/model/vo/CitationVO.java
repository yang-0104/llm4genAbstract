package com.yupi.springbootinit.model.vo;

import lombok.Data;

@Data
public class CitationVO {

    private Long chunkId;

    private String quote;

    private String reason;

    private String sectionHeading;

    private Integer pageNo;

    private Integer startOffset;

    private Integer endOffset;
}
