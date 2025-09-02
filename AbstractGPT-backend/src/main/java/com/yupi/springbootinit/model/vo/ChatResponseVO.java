package com.yupi.springbootinit.model.vo;

import lombok.Data;

@Data
public class ChatResponseVO {

    private String sessionId;

    private Long genAbstractForSingleFileId;

    private String genReasonContent;

    private String genText;

    private String genCode;

    private String genOutline;
}
