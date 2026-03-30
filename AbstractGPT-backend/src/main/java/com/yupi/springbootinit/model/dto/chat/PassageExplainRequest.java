package com.yupi.springbootinit.model.dto.chat;

import lombok.Data;

@Data
public class PassageExplainRequest {

    private Long fileId;

    private String passage;
}
