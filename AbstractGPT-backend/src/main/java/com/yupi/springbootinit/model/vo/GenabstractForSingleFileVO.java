package com.yupi.springbootinit.model.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class GenabstractForSingleFileVO {
    /**
     * id
     */
    private Long id;

    /**
     * 文件id
     */
    private Long fileId;

    /**
     * 上传文件名
     */
    private String fileName;

    /**
     * 上传文件类型
     */
    private String fileType;

    /**
     * 文件Url
     */
    private String fileUrl;

    /**
     * 上传文本标题
     */
    private String textTitle;

    /**
     * 上传文本内容
     */
    private String textContent;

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
     * 会话id
     */
    private String session_id;

    /**
     * 模型名
     */
    private String modelName;

    /**
     * 模式
     */
    private String mode;

    /**
     * 字数
     */
    private Integer wordCount;

    /**
     * 调整结果列表
     */
    List<AbstractAdjustVO> abstractAdjustVOList;

    /**
     * 创建时间
     */
    private Date createTime;

    private static final long serialVersionUID = 1L;
}
