package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName(value = "section_summary")
@Data
public class SectionSummary implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("section_id")
    private Long sectionId;

    private String summary;

    @TableField("outline_json")
    private String outlineJson;

    @TableField("keywords_json")
    private String keywordsJson;

    @TableField("entities_json")
    private String entitiesJson;

    private String status;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
