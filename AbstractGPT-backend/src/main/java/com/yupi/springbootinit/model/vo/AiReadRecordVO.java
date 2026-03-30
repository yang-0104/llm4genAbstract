package com.yupi.springbootinit.model.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class AiReadRecordVO {
    private String imageUrl;
    private String fileTitle;
    private int messageNum;
    private Date createTime;
    private String sessionId;
    private String fileUrl;
    private Long documentId;
    private List<SectionNavVO> sections;
    private List<String> themes;
    private List<String> entities;
    private List<AiReadMessageVO> aiReadMessageVOList;
    private static final long serialVersionUID = 1L;
}
