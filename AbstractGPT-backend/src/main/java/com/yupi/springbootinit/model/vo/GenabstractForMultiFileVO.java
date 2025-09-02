package com.yupi.springbootinit.model.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class GenabstractForMultiFileVO {

    /**
     * id
     */
    private Long id;

    /**
     * 上传文件Id
     */
//    private Long fileId;
    private List<Long> fileIds;

    /**
     * 文件名称
     */
//    private String fileName;
    private List<String> fileNames;

    /**
     * 文件Url
     */
    private List<String> fileUrls;

    /**
     * 会话id
     */
    private String session_id;

    /**
     * 分析项目
     */
//    private String items;
    private List<GenAbstractForMultiFileItemVO> items;

    /**
     * 分析结果
     */
    private String result;

    /**
     * 创建时间
     */
    private Date createTime;
}
