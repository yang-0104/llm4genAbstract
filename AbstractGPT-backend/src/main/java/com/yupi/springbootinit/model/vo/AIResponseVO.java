package com.yupi.springbootinit.model.vo;

import lombok.Data;

@Data
public class AIResponseVO {

    private String genReasonContent;

    private String genText;

    private String genCode;

    private Long chartId;
}
