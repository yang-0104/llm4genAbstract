package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileQueryRequest;
import com.yupi.springbootinit.model.dto.chart.ChartQueryRequest;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.entity.Chart;
import com.yupi.springbootinit.model.entity.Post;
import com.yupi.springbootinit.model.vo.ArticleFileVO;
import com.yupi.springbootinit.model.vo.PostVO;

import javax.servlet.http.HttpServletRequest;

/**
* @author 86188
* @description 针对表【article_file(传入文本文章表)】的数据库操作Service
* @createDate 2025-04-14 14:20:06
*/
public interface ArticleFileService extends IService<ArticleFile> {


    /**
     * 获取文件封装
     *
     * @param
     * @param request
     * @return
     */
    ArticleFileVO getArticleFileVO(ArticleFile articleFile, HttpServletRequest request);

    /**
     * 分页获取帖子封装
     *
     * @param articleFilePage
     * @param request
     * @return
     */
    Page<ArticleFileVO> getArticleFileVOPage(Page<ArticleFile> articleFilePage, HttpServletRequest request);

    QueryWrapper<ArticleFile> getQueryWrapper(ArticleFileQueryRequest articleFileQueryRequest);

}
