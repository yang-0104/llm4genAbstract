package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class DocumentMemoryPayload {

    private String shortSummary;

    private String longSummary;

    private List<String> globalOutline;

    private List<String> themes;

    private List<EntityCard> entityCards;

    private List<TimelineEvent> timeline;

    private List<RelationEdge> relationGraph;

    @Data
    public static class EntityCard {
        private String name;
        private String type;
        private String summary;
    }

    @Data
    public static class TimelineEvent {
        private String time;
        private String event;
    }

    @Data
    public static class RelationEdge {
        private String source;
        private String target;
        private String relation;
    }
}
