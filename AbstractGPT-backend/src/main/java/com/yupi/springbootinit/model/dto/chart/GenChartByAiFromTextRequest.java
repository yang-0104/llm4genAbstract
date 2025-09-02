package com.yupi.springbootinit.model.dto.chart;

import lombok.Data;

import java.io.Serializable;

/**
 * 文件上传请求
 *
 * 
 * 
 */
@Data
public class GenChartByAiFromTextRequest implements Serializable {

    /**
     * 业务模式
     */
    private String mode;

    /**
     * 生成字数
     */
    private Integer wordCount;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 文章内容
     */
    private String content;

    /**
     * AI模型
     */
    private String model;

    /**
     * 是否深度思考
     */
    private boolean deepSearch;

    /**
     * 是否联网搜索
     */
    private boolean Internet;

    private static final long serialVersionUID = 1L;
}