package com.yupi.springbootinit.service.chat;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class DocumentStructureBuilderTest {

    private final DocumentStructureBuilder documentStructureBuilder = new DocumentStructureBuilder();

    @Test
    void shouldSplitIntoSectionsByHeading() {
        String raw = "# 引言\n这是第一段。\n## 方法\n这里描述方法。\n## 结果\n这里描述结果。";

        List<DocumentStructureBuilder.StructuredSection> sections = documentStructureBuilder.buildSections(
                documentStructureBuilder.cleanText(raw)
        );

        Assertions.assertEquals(3, sections.size());
        Assertions.assertEquals("引言", sections.get(0).getHeading().replace("# ", ""));
        Assertions.assertEquals("## 方法", sections.get(1).getHeading());
        Assertions.assertTrue(sections.get(2).getText().contains("这里描述结果"));
    }

    @Test
    void shouldFallbackToSingleSectionWhenNoHeading() {
        String raw = "这是一篇没有显式标题的会议纪要。\n今天讨论了需求和风险。\n最后给出结论。";

        List<DocumentStructureBuilder.StructuredSection> sections = documentStructureBuilder.buildSections(
                documentStructureBuilder.cleanText(raw)
        );

        Assertions.assertEquals(1, sections.size());
        Assertions.assertEquals("正文", sections.get(0).getHeading());
        Assertions.assertTrue(sections.get(0).getText().contains("会议纪要"));
    }
}
