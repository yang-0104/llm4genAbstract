package com.yupi.springbootinit.model.dto.articleFile;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 创建请求
 *
 * 
 * 
 */
@Data
public class ArticleFileAddRequest implements Serializable {

    /**
     * 文件名
     */
    private String name;

    /**
     * 文件类型
     */
    private String type;

    /**
     * 文件大小
     */
    private String size;

    /**
     * 用户ID
     */
    private Long userId;


    private static final long serialVersionUID = 1L;
}