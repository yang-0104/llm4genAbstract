package com.yupi.springbootinit.service.chat.longdoc.model;

import lombok.Data;

import java.util.List;

@Data
public class MindMapNode {

    private String id;

    private List<MindMapNode> children;
}
