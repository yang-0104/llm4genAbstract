package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class DimensionProposalPayload {

    private List<DimensionItem> dimensions;

    @Data
    public static class DimensionItem {
        private String id;
        private String title;
        private String description;
    }
}
