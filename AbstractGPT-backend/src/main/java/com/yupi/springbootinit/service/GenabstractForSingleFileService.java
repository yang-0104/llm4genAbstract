package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.model.dto.GenabstractForSingleFile.GenabstractForSingleFileQueryRequest;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileQueryRequest;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.GenabstractForSingleFile;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.vo.ArticleFileVO;
import com.yupi.springbootinit.model.vo.GenabstractForSingleFileVO;

import javax.servlet.http.HttpServletRequest;

/**
* @author 86188
* @description 针对表【genabstract_for_single_file(单文档摘要生成记录表)】的数据库操作Service
* @createDate 2025-05-04 19:55:34
*/
public interface GenabstractForSingleFileService extends IService<GenabstractForSingleFile> {
    /**
     * 获取摘要生成记录封装
     *
     * @param genabstractForSingleFile
     * @param request
     * @return
     */
    GenabstractForSingleFileVO genabstractForSingleFileVO(GenabstractForSingleFile genabstractForSingleFile, HttpServletRequest request);

    /**
     * 分页获取摘要生成记录页面封装
     *
     * @param genabstractForSingleFilePage
     * @param request
     * @return
     */
    Page<GenabstractForSingleFileVO> getGenabstractForSingleFileVOPage(Page<GenabstractForSingleFile> genabstractForSingleFilePage, HttpServletRequest request);

    QueryWrapper<GenabstractForSingleFile> getQueryWrapper(GenabstractForSingleFileQueryRequest genabstractForSingleFileQueryRequest);
}
