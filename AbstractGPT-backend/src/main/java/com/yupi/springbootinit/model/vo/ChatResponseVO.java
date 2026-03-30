package com.yupi.springbootinit.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class ChatResponseVO {

    private String sessionId;

    private Long genAbstractForSingleFileId;

    private String genReasonContent;

    private String genText;

    private String genCode;

    private String genOutline;

    private List<CitationVO> citations;
}
