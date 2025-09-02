package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.GenabstractForMultiFileQueryRequest;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.GenabstractForMultiFileQueryRequest;
import com.yupi.springbootinit.model.entity.GenabstractForMultiFile;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.entity.GenabstractForMultiFile;
import com.yupi.springbootinit.model.entity.GenabstractForMultiFile;
import com.yupi.springbootinit.model.vo.GenabstractForMultiFileVO;
import com.yupi.springbootinit.model.vo.GenabstractForMultiFileVO;


import javax.servlet.http.HttpServletRequest;

/**
* @author 86188
* @description 针对表【genabstract_for_multi_file(多文档摘要生成记录表)】的数据库操作Service
* @createDate 2025-05-10 08:34:53
*/
public interface GenabstractForMultiFileService extends IService<GenabstractForMultiFile> {

    /**
     * 获取摘要生成记录封装
     *
     * @param genabstractForMultiFile
     * @param request
     * @return
     */
    GenabstractForMultiFileVO genabstractForMultiFileVO(GenabstractForMultiFile genabstractForMultiFile, HttpServletRequest request);

    /**
     * 分页获取摘要生成记录页面封装
     *
     * @param genabstractForMultiFilePage
     * @param request
     * @return
     */
    Page<GenabstractForMultiFileVO> getGenabstractForMultiFileVOPage(Page<GenabstractForMultiFile> genabstractForMultiFilePage, HttpServletRequest request);
    
    QueryWrapper<GenabstractForMultiFile> getQueryWrapper(GenabstractForMultiFileQueryRequest genabstractForMultiFileQueryRequest);
}
