package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class SectionSummaryPayload {

    private String sectionSummary;

    private List<String> sectionOutline;

    private List<String> sectionKeywords;

    private List<String> sectionEntities;
}
