package com.yupi.springbootinit.service.chat.longdoc.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MarkdownPayload {

    @JsonProperty("markdown")
    private String markdown;
}
