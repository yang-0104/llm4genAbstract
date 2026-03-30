package com.yupi.springbootinit.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class AiReadMessageVO {
    /**
     * id
     */
    private Long id;

    /**
     * 消息内容
     */
    private String message;

    /**
     * 会话角色(ai/local)
     */
    private String status;

    private List<CitationVO> citations;

    private static final long serialVersionUID = 1L;
}
