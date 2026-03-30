package com.yupi.springbootinit.service.chat.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StructuredSummaryResult {

    private String text;

    private String code;

    private String outline;
}
