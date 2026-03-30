package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName(value = "parsed_document")
@Data
public class ParsedDocument implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("file_id")
    private Long fileId;

    @TableField("text_id")
    private Long textId;

    private String title;

    @TableField("source_type")
    private String sourceType;

    @TableField("raw_text")
    private String rawText;

    @TableField("cleaned_text")
    private String cleanedText;

    @TableField("total_tokens")
    private Integer totalTokens;

    @TableField("parse_status")
    private String parseStatus;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
