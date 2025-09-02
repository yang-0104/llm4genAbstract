package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 单文档摘要生成记录表
 * @TableName genabstract_for_single_file
 */
@TableName(value ="genabstract_for_single_file")
@Data
public class GenabstractForSingleFile implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 上传文件Id
     */
    private Long fileId;

    /**
     * 上传文本Id
     */
    private Long textId;

    /**
     * 会话id
     */
    private String session_id;

    /**
     * resultId
     */
    private Long resultId;

    /**
     * 模型Id
     */
    private Long modelId;

    /**
     * 模式
     */
    private String mode;

    /**
     * 字数
     */
    private Integer wordCount;

    /**
     * 是否深度搜索
     */
    private Integer isDeepSearch;

    /**
     * 是否联网
     */
    private Integer isInternet;

    /**
     * token数
     */
    private Integer token;

    /**
     * 创建时间
     */
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}