package com.yupi.springbootinit.model.dto.GenabstractForSingleFile;

import com.yupi.springbootinit.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class GenabstractForSingleFileQueryRequest extends PageRequest implements Serializable {
    /**
     * id
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 上传文件名
     */
    private String fileName;

    /**
     * 上传文件类型
     */
    private String fileType;

    /**
     * 上传文本标题
     */
    private String title;

    /**
     * 上传文本内容
     */
    private String content;

    /**
     * 模式
     */
    private String mode;

    /**
     * 开始创建时间
     */
    private Date startCreateTime;

    /**
     * 结束创建时间
     */
    private Date endCreateTime;

    private static final long serialVersionUID = 1L;
}
