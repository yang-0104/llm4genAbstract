package com.yupi.springbootinit.service.impl;

import cn.hutool.core.collection.CollUtil;
import co.elastic.clients.elasticsearch.sql.QueryRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.config.CosClientConfig;
import com.yupi.springbootinit.constant.CommonConstant;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileQueryRequest;
import com.yupi.springbootinit.model.dto.chart.ChartQueryRequest;
import com.yupi.springbootinit.model.entity.*;
import com.yupi.springbootinit.model.vo.ArticleFileVO;
import com.yupi.springbootinit.model.vo.PostVO;
import com.yupi.springbootinit.model.vo.UserVO;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.mapper.ArticleFileMapper;
import com.yupi.springbootinit.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 86188
 * @description 针对表【article_file(传入文本文章表)】的数据库操作Service实现
 * @createDate 2025-04-14 14:20:06
 */
@Service
public class ArticleFileServiceImpl extends ServiceImpl<ArticleFileMapper, ArticleFile>
        implements ArticleFileService {

    @Override
    public ArticleFileVO getArticleFileVO(ArticleFile articleFile, HttpServletRequest request) {
        // 封装articleFile到ArticleFileVO
        if (articleFile == null){
            return null;
        }else {
            ArticleFileVO articleFileVO = new ArticleFileVO();
            articleFileVO.setId(articleFile.getId());
            articleFileVO.setName(articleFile.getName());
            articleFileVO.setType(articleFile.getType());
            articleFileVO.setSize(articleFile.getSize());
            articleFileVO.setCreateTime(articleFile.getCreateTime());
//            if (articleFile.getType())
            articleFileVO.setFileUrl(CosClientConfig.cosHost+articleFile.getFileUrl());
            return articleFileVO;
        }
    }

    @Override
    public Page<ArticleFileVO> getArticleFileVOPage(Page<ArticleFile> articleFilePage, HttpServletRequest request) {
    // 封装articleFilePage到Page<ArticleFileVO>
        Page<ArticleFileVO> articleFileVOPage = new Page<>(articleFilePage.getCurrent(), articleFilePage.getSize(), articleFilePage.getTotal());
        if (CollUtil.isNotEmpty(articleFilePage.getRecords())) {
            List<ArticleFileVO> articleFileVOList = articleFilePage.getRecords().stream().map(articleFile -> {
                ArticleFileVO articleFileVO = getArticleFileVO(articleFile, request);
                return articleFileVO;
            }).collect(Collectors.toList());
            articleFileVOPage.setRecords(articleFileVOList);
        }
        return articleFileVOPage;
    }

    /**
     * 获取查询包装类
     *
     * @param articleFileQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<ArticleFile> getQueryWrapper(ArticleFileQueryRequest articleFileQueryRequest) {
        QueryWrapper<ArticleFile> queryWrapper = new QueryWrapper<>();
        if (articleFileQueryRequest == null) {
            return queryWrapper;
        }

        Long id = articleFileQueryRequest.getId();
        String kimiId = articleFileQueryRequest.getKimiId();
        Long userId = articleFileQueryRequest.getUserId();
        String name = articleFileQueryRequest.getName();
        String size = articleFileQueryRequest.getSize();
        String type = articleFileQueryRequest.getType();
//        Date createTime = articleFileQueryRequest.getCreateTime();
        String sortField = articleFileQueryRequest.getSortField();
        String sortOrder = articleFileQueryRequest.getSortOrder();
        // 新增时间范围参数
        Date startTime = articleFileQueryRequest.getStartCreateTime();
        Date endTime = articleFileQueryRequest.getEndCreateTime();

        queryWrapper.eq(id != null && id > 0, "id", id);
        queryWrapper.eq(StringUtils.isNotBlank(kimiId), "kimiId", kimiId);
        queryWrapper.like(StringUtils.isNotBlank(name), "name", name);
        queryWrapper.eq(StringUtils.isNotBlank(type), "type", type);
        queryWrapper.eq(StringUtils.isNotBlank(size), "size", size);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);
//        queryWrapper.eq(ObjectUtils.isNotEmpty(createTime), "createTime", createTime);
        queryWrapper.eq("isDelete",false);

        // 添加时间范围查询条件
        if (startTime != null && endTime != null) {
            queryWrapper.between("createTime", startTime, endTime);
        } else if (startTime != null) {
            queryWrapper.ge("createTime", startTime); // 大于等于开始时间
        } else if (endTime != null) {
            queryWrapper.le("createTime", endTime); // 小于等于结束时间
        }

        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }


}




