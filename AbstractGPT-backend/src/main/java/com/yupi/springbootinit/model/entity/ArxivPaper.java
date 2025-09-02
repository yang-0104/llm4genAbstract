package com.yupi.springbootinit.model.entity;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ArxivPaper {
    private String id;

    private String title;

    private String summary;

    private String updated;

    private String published;

    private String authors;  // 可以存储为JSON或逗号分隔

    private String comment;

    private String alternate_link; // HTML版页面链接

    private String pdf_link; //PDF下载链接

    private String primary_category; //论文的主分类

    private String category; // 可以存储为JSON或逗号分隔
}
