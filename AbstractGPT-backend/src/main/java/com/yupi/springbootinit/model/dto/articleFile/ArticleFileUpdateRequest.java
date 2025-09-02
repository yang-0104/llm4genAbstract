package com.yupi.springbootinit.model.dto.articleFile;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * 更新请求
 *
 * 
 * 
 */
@Data
public class ArticleFileUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 文件名
     */
    private String name;

    private static final long serialVersionUID = 1L;
}