package com.yupi.springbootinit.model.vo;

import lombok.Data;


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

    private static final long serialVersionUID = 1L;
}
