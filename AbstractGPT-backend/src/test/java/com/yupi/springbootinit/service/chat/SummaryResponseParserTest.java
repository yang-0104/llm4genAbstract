package com.yupi.springbootinit.service.chat;

import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.service.chat.model.StructuredSummaryResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SummaryResponseParserTest {

    private final SummaryResponseParser parser = new SummaryResponseParser();

    @Test
    void parseSummaryShouldReturnThreeStructuredParts() {
        StructuredSummaryResult result = parser.parseSummary("摘要内容@@@@@@思维导图代码@@@@@@文章大纲");

        assertEquals("摘要内容", result.getText());
        assertEquals("思维导图代码", result.getCode());
        assertEquals("文章大纲", result.getOutline());
    }

    @Test
    void parseSummaryShouldTrimEachPart() {
        StructuredSummaryResult result = parser.parseSummary("  摘要  @@@@@@  代码  @@@@@@  大纲  ");

        assertEquals("摘要", result.getText());
        assertEquals("代码", result.getCode());
        assertEquals("大纲", result.getOutline());
    }

    @Test
    void parseSummaryShouldRejectMissingParts() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> parser.parseSummary("只有摘要@@@@@@只有代码"));

        assertEquals("摘要生成结果格式错误", exception.getMessage());
    }

    @Test
    void parseSummaryShouldRejectBlankResponse() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> parser.parseSummary("   "));

        assertEquals("摘要生成结果格式错误", exception.getMessage());
    }

    @Test
    void parseAnalysisItemsShouldSupportJsonFence() {
        String response = "```json\n" +
                "{\n" +
                "  \"sections\": [\n" +
                "    {\"title\": \"研究问题\", \"description\": \"关注核心研究问题\"}\n" +
                "  ]\n" +
                "}\n" +
                "```";

        List<?> items = parser.parseAnalysisItems(response);

        assertEquals(1, items.size());
    }
}
