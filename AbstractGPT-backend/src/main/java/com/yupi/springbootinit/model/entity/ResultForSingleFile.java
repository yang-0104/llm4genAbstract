package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 单文档摘要生成结果表
 * @TableName result_for_single_file
 */
@TableName(value ="result_for_single_file")
@Data
public class ResultForSingleFile implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 摘要内容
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

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}