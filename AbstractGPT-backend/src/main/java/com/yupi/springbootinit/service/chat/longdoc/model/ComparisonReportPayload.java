package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class ComparisonReportPayload {

    private String overview;

    private List<DimensionSection> perDimensionSections;

    private List<String> similarities;

    private List<String> differences;

    private List<String> conflicts;

    private String conclusion;

    private String finalMarkdown;

    @Data
    public static class DimensionSection {
        private String dimensionId;
        private String title;
        private String content;
    }
}
