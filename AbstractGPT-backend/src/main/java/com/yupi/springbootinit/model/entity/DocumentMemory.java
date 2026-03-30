package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName(value = "document_memory")
@Data
public class DocumentMemory implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("document_id")
    private Long documentId;

    @TableField("short_summary")
    private String shortSummary;

    @TableField("long_summary")
    private String longSummary;

    @TableField("global_outline_json")
    private String globalOutlineJson;

    @TableField("themes_json")
    private String themesJson;

    @TableField("entity_cards_json")
    private String entityCardsJson;

    @TableField("timeline_json")
    private String timelineJson;

    @TableField("relation_graph_json")
    private String relationGraphJson;

    private String status;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
