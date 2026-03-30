package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class DocumentProfile {

    private Long documentId;

    private String title;

    private String shortSummary;

    private String longSummary;

    private List<String> themes;

    private List<String> outline;

    private List<String> keywords;

    private List<String> entities;
}
