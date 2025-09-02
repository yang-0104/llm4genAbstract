package com.yupi.springbootinit.model.dto.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class ModelEditRequest {
    /**
     * id
     */
    private Long id;

    /**
     * 模型名称
     */
    private String name;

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

    private static final long serialVersionUID = 1L;
}
