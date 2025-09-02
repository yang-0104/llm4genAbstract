package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 大模型表
 * @TableName model
 */
@TableName(value ="model")
@Data
public class Model implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 模型名称
     */
    private String name;

    /**
     * 模型描述
     */
    private String description;

    /**
     * 模型描述地址
     */
    private String url;

    /**
     * 模型图表地址
     */
    private String icon_url;

    /**
     * 模型温度
     */
    private Double temperature;

    /**
     * 核采样的概率阈值，控制模型生成文本的多样性。
     */
    private Double top_p;

    /**
     * 生成过程中采样候选集的大小
     */
    private Integer top_k;

    /**
     * 控制模型生成文本时的内容重复度
     */
    private Double presence_penalty;

    /**
     * 随机种子
     */
    private Integer seed;

    /**
     * 生成过程中使用的停止标记
     */
    private String stop;

    /**
     * 模型生成的最大token数
     */
    private Integer max_tokens;

    /**
     * 输入的token数
     */
    private Integer input_tokens;

    /**
     * 输出的token数
     */
    private Integer output_tokens;

    /**
     * 总token数
     */
    private Integer total_tokens;

    /**
     * 创建时间
     */
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}