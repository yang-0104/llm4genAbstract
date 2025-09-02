package com.yupi.springbootinit.model.dto.GenabstractForMultiFile;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.yupi.springbootinit.common.PageRequest;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class GenabstractForMultiFileQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 上传文件Id
     */
    private Long fileId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 会话id
     */
    private String session_id;

    /**
     * 分析项目
     */
    private String items;

    /**
     * 分析结果
     */
    private String result;

    /**
     * token数
     */
    private Integer token;

    /**
     * 开始创建时间
     */
    private Date startCreateTime;

    /**
     * 结束创建时间
     */
    private Date endCreateTime;
}
