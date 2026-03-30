package com.yupi.springbootinit.model.vo;

import lombok.Data;

@Data
public class SectionNavVO {

    private Long sectionId;

    private String heading;

    private Integer level;

    private Integer orderNo;

    private Integer pageNo;
}
