package com.yupi.springbootinit.model.vo;

import lombok.Data;

import java.util.Date;

@Data
public class AbstractAdjustVO {
    private Long id;

    /**
     * 调整指令
     */
    private String prompt;
    /**
     * 摘要结果
     */
    private String abstractContent;

    /**
     * 思维导图
     */
    private String mindMap;

    /**
     * 大纲
     */
    private String outline;

    /**
     * 创建时间
     */
    private Date createTime;

    private static final long serialVersionUID = 1L;
}
