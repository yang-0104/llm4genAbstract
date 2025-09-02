package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 多文档摘要生成记录表
 * @TableName genabstract_for_multi_file
 */
@TableName(value ="genabstract_for_multi_file")
@Data
public class GenabstractForMultiFile implements Serializable {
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
     * 文件名称
     */
    private String fileName;

    /**
     * 会话id
     */
    private String session_id;

    /**
     * 分析项目
     */
    private String items;

    /**
     * 分析结果
     */
    private String result;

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