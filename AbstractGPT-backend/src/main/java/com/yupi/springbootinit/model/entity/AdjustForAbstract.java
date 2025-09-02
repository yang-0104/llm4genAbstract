package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 摘要调整表
 * @TableName adjust_for_abstract
 */
@TableName(value ="adjust_for_abstract")
@Data
public class AdjustForAbstract implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 单文档摘要Id
     */
    private Long genAbstractId;

    /**
     * 调整指令
     */
    private String prompt;

    /**
     * resultId
     */
    private Long resultId;

    /**
     * 创建时间
     */
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}