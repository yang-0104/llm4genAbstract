package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName(value = "document_chunk")
@Data
public class DocumentChunk implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("document_id")
    private Long documentId;

    @TableField("section_id")
    private Long sectionId;

    @TableField("chunk_index")
    private Integer chunkIndex;

    private String text;

    @TableField("token_count")
    private Integer tokenCount;

    @TableField("page_no")
    private Integer pageNo;

    @TableField("start_offset")
    private Integer startOffset;

    @TableField("end_offset")
    private Integer endOffset;

    @TableField("embedding_status")
    private String embeddingStatus;

    @TableField("summary_status")
    private String summaryStatus;

    @TableField("create_time")
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
