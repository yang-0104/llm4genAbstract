package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName(value = "chunk_summary")
@Data
public class ChunkSummary implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("chunk_id")
    private Long chunkId;

    @TableField("short_summary")
    private String shortSummary;

    @TableField("keywords_json")
    private String keywordsJson;

    @TableField("entities_json")
    private String entitiesJson;

    @TableField("facts_json")
    private String factsJson;

    @TableField("source_reference")
    private String sourceReference;

    private String status;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
