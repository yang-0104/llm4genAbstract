package com.yupi.springbootinit.service.chat;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class DocumentStructureBuilder {

    private static final Pattern NUMBERED_HEADING = Pattern.compile("^(#{1,6}\\s+.+|第[一二三四五六七八九十百0-9]+[章节部分篇].*|[0-9]+(\\.[0-9]+){0,4}\\s+.+|[一二三四五六七八九十]+、.+|[（(]?[0-9一二三四五六七八九十]+[)）][^\\n]+)$");

    public String cleanText(String rawText) {
        String normalized = StringUtils.defaultString(rawText)
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\t", "    ");
        normalized = normalized.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "");
        normalized = normalized.replaceAll("\\n{3,}", "\n\n");
        return normalized.trim();
    }

    public List<StructuredSection> buildSections(String cleanedText) {
        List<StructuredSection> sections = new ArrayList<>();
        if (StringUtils.isBlank(cleanedText)) {
            return sections;
        }
        String[] lines = cleanedText.split("\n", -1);
        String currentHeading = "正文";
        int currentLevel = 1;
        int currentStartOffset = 0;
        StringBuilder currentBody = new StringBuilder();
        int cursor = 0;
        boolean hasExplicitHeading = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            boolean isLastLine = i == lines.length - 1;
            int lineLength = line.length() + (isLastLine ? 0 : 1);
            if (isHeading(line)) {
                hasExplicitHeading = true;
                if (StringUtils.isNotBlank(currentBody.toString())) {
                    sections.add(toSection(currentHeading, currentLevel, currentStartOffset, cursor, currentBody.toString()));
                }
                currentHeading = StringUtils.trimToEmpty(line);
                currentLevel = detectLevel(line);
                currentStartOffset = cursor;
                currentBody = new StringBuilder();
                currentBody.append(currentHeading).append('\n');
            } else {
                currentBody.append(line);
                if (!isLastLine) {
                    currentBody.append('\n');
                }
            }
            cursor += lineLength;
        }
        if (StringUtils.isNotBlank(currentBody.toString())) {
            sections.add(toSection(currentHeading, currentLevel, currentStartOffset, cleanedText.length(), currentBody.toString()));
        }
        if (!hasExplicitHeading && sections.isEmpty()) {
            sections.add(toSection("正文", 1, 0, cleanedText.length(), cleanedText));
        }
        if (sections.isEmpty()) {
            sections.add(toSection("正文", 1, 0, cleanedText.length(), cleanedText));
        }
        for (int i = 0; i < sections.size(); i++) {
            sections.get(i).setOrderNo(i + 1);
        }
        return sections;
    }

    private StructuredSection toSection(String heading, int level, int startOffset, int endOffset, String body) {
        StructuredSection section = new StructuredSection();
        section.setHeading(StringUtils.defaultIfBlank(StringUtils.trimToEmpty(heading), "正文"));
        section.setLevel(level);
        section.setStartOffset(Math.max(0, startOffset));
        section.setEndOffset(Math.max(startOffset, endOffset));
        section.setPageNo(startOffset / 1800 + 1);
        section.setText(StringUtils.trimToEmpty(body));
        return section;
    }

    private boolean isHeading(String line) {
        String trimmed = StringUtils.trimToEmpty(line);
        if (trimmed.length() < 2 || trimmed.length() > 120) {
            return false;
        }
        return NUMBERED_HEADING.matcher(trimmed).matches();
    }

    private int detectLevel(String line) {
        String trimmed = StringUtils.trimToEmpty(line);
        if (trimmed.startsWith("###")) {
            return 3;
        }
        if (trimmed.startsWith("##")) {
            return 2;
        }
        if (trimmed.startsWith("#")) {
            return 1;
        }
        int dotCount = StringUtils.countMatches(trimmed, ".");
        if (dotCount >= 2) {
            return 3;
        }
        if (dotCount == 1) {
            return 2;
        }
        return 1;
    }

    @Data
    public static class StructuredSection {
        private String heading;
        private Integer level;
        private Integer orderNo;
        private Integer startOffset;
        private Integer endOffset;
        private Integer pageNo;
        private String text;
    }
}
