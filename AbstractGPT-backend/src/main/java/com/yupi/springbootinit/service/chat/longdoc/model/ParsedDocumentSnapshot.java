package com.yupi.springbootinit.service.chat.longdoc.model;

import com.yupi.springbootinit.model.entity.DocumentChunk;
import com.yupi.springbootinit.model.entity.DocumentSection;
import com.yupi.springbootinit.model.entity.ParsedDocument;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ParsedDocumentSnapshot {

    private ParsedDocument document;

    private List<SectionSlice> sections = new ArrayList<>();

    @Data
    public static class SectionSlice {
        private DocumentSection section;
        private String sectionText;
        private List<DocumentChunk> chunks = new ArrayList<>();
    }
}
