package com.yupi.springbootinit.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.config.CosClientConfig;
import com.yupi.springbootinit.constant.CommonConstant;
import com.yupi.springbootinit.model.dto.GenabstractForSingleFile.GenabstractForSingleFileQueryRequest;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileQueryRequest;
import com.yupi.springbootinit.model.entity.*;
import com.yupi.springbootinit.model.vo.AbstractAdjustVO;
import com.yupi.springbootinit.model.vo.GenabstractForSingleFileVO;
import com.yupi.springbootinit.service.*;
import com.yupi.springbootinit.mapper.GenabstractForSingleFileMapper;
import com.yupi.springbootinit.utils.SqlUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 86188
* @description 针对表【genabstract_for_single_file(单文档摘要生成记录表)】的数据库操作Service实现
* @createDate 2025-05-04 19:55:34
*/
@Service
public class GenabstractForSingleFileServiceImpl extends ServiceImpl<GenabstractForSingleFileMapper, GenabstractForSingleFile>
    implements GenabstractForSingleFileService {

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private InputArticleTextService inputArticleTextService;

    @Resource
    private ResultForSingleFileService  resultForSingleFileService;

    @Resource
    private AdjustForAbstractService  adjustForAbstractService;

    @Override
    public GenabstractForSingleFileVO genabstractForSingleFileVO(GenabstractForSingleFile genabstractForSingleFile, HttpServletRequest request){
        // 封装genabstractForSingleFile到genabstractForSingleFileVO
        if (genabstractForSingleFile == null){
            return null;
        }else {
            GenabstractForSingleFileVO genabstractForSingleFileVO = new GenabstractForSingleFileVO();
            Long id = genabstractForSingleFile.getId();
            genabstractForSingleFileVO.setId(id);
            genabstractForSingleFileVO.setSession_id(genabstractForSingleFile.getSession_id());
            genabstractForSingleFileVO.setMode(genabstractForSingleFile.getMode());
            genabstractForSingleFileVO.setWordCount(genabstractForSingleFile.getWordCount());
            genabstractForSingleFileVO.setModelName(null); // todo:此处需要改，等做到模型表后改
            genabstractForSingleFileVO.setCreateTime(genabstractForSingleFile.getCreateTime());

            Long fileId = genabstractForSingleFile.getFileId(); // 可能为空
            Long textId = genabstractForSingleFile.getTextId(); // 可能为空
            Long resultId = genabstractForSingleFile.getResultId();

            if(fileId!=null){
                ArticleFile articleFile = articleFileService.getById(fileId);
                genabstractForSingleFileVO.setFileId(fileId);
                genabstractForSingleFileVO.setFileName(articleFile.getName());
                genabstractForSingleFileVO.setFileType(articleFile.getType());
                genabstractForSingleFileVO.setFileUrl(CosClientConfig.cosHost+articleFile.getFileUrl());
            }

            if (textId!=null){
                InputArticleText inputArticleText = inputArticleTextService.getById(textId);
                genabstractForSingleFileVO.setTextTitle(inputArticleText.getTitle());
                genabstractForSingleFileVO.setTextContent(inputArticleText.getContent());
            }

            if (resultId!=null){
                ResultForSingleFile resultForSingleFile = resultForSingleFileService.getById(resultId);
                genabstractForSingleFileVO.setAbstractContent(resultForSingleFile.getAbstractContent());
                genabstractForSingleFileVO.setMindMap(resultForSingleFile.getMindMap());
                genabstractForSingleFileVO.setOutline(resultForSingleFile.getOutline());
            }

            ArrayList<AbstractAdjustVO> abstractAdjustVOS = new ArrayList<>();
            // 查询调整记录表中genAbstractId字段为id的所有项,并封装到abstractAdjustVOS
            List<AdjustForAbstract> adjustForAbstracts = adjustForAbstractService.list(new QueryWrapper<AdjustForAbstract>().eq("genAbstractId", id));
            for (AdjustForAbstract adjustForAbstract : adjustForAbstracts) {
                Long resultId_temp = adjustForAbstract.getResultId();
                ResultForSingleFile resultForSingleFile = resultForSingleFileService.getById(resultId_temp);

                AbstractAdjustVO abstractAdjustVO = new AbstractAdjustVO();
                abstractAdjustVO.setPrompt(adjustForAbstract.getPrompt());
                abstractAdjustVO.setAbstractContent(resultForSingleFile.getAbstractContent());
                abstractAdjustVO.setMindMap(resultForSingleFile.getMindMap());
                abstractAdjustVO.setOutline(resultForSingleFile.getOutline());
                abstractAdjustVO.setCreateTime(adjustForAbstract.getCreateTime());

                abstractAdjustVOS.add(abstractAdjustVO);
            }
            genabstractForSingleFileVO.setAbstractAdjustVOList(abstractAdjustVOS);

            return genabstractForSingleFileVO;
        }

    }

    @Override
    public Page<GenabstractForSingleFileVO> getGenabstractForSingleFileVOPage(Page<GenabstractForSingleFile> genabstractForSingleFilePage, HttpServletRequest request) {
        // 创建新的分页对象，保留原始分页信息
        Page<GenabstractForSingleFileVO> genabstractForSingleFileVOPage = new Page<>(
                genabstractForSingleFilePage.getCurrent(),
                genabstractForSingleFilePage.getSize(),
                genabstractForSingleFilePage.getTotal()
        );

        // 如果原始分页中有记录，则进行转换
        if (CollUtil.isNotEmpty(genabstractForSingleFilePage.getRecords())) {
            List<GenabstractForSingleFileVO> voList = genabstractForSingleFilePage.getRecords()
                    .stream()
                    .map(genabstract -> genabstractForSingleFileVO(genabstract, request))
                    .collect(Collectors.toList());

            genabstractForSingleFileVOPage.setRecords(voList);
        }

        return genabstractForSingleFileVOPage;
    }

    @Override
    public QueryWrapper<GenabstractForSingleFile> getQueryWrapper(GenabstractForSingleFileQueryRequest genabstractForSingleFileQueryRequest) {
        QueryWrapper<GenabstractForSingleFile> queryWrapper = new QueryWrapper<>();
        if (genabstractForSingleFileQueryRequest == null) {
            return queryWrapper;
        }

        // 获取查询参数
        Long id = genabstractForSingleFileQueryRequest.getId();
        Long userId = genabstractForSingleFileQueryRequest.getUserId();
        // 前端已经修改为不传fileName，用title同时搜文件和文本
//        String fileName = genabstractForSingleFileQueryRequest.getFileName();
        String fileType = genabstractForSingleFileQueryRequest.getFileType(); ////
        String title = genabstractForSingleFileQueryRequest.getTitle();  /////
        String mode = genabstractForSingleFileQueryRequest.getMode(); /////
        Date startCreateTime = genabstractForSingleFileQueryRequest.getStartCreateTime();
        Date endCreateTime = genabstractForSingleFileQueryRequest.getEndCreateTime();
        String sortField = genabstractForSingleFileQueryRequest.getSortField();
        String sortOrder = genabstractForSingleFileQueryRequest.getSortOrder();

        List<ArticleFile> articleFiles = articleFileService.list(new QueryWrapper<ArticleFile>().like(StringUtils.isNotBlank(title),"name", title).like(StringUtils.isNotBlank(fileType),"type", fileType));
        List<Long> fileIds = articleFiles.stream().map(ArticleFile::getId).collect(Collectors.toList());
        List<InputArticleText> inputArticleTexts = inputArticleTextService.list(new QueryWrapper<InputArticleText>().like(StringUtils.isNotBlank(title),"title", title));
        List<Long> textIds = inputArticleTexts.stream().map(InputArticleText::getId).collect(Collectors.toList());

        // 构建查询条件
        queryWrapper.eq(id != null && id > 0, "id", id);
        queryWrapper.eq(userId != null && userId > 0, "userId", userId);
//        queryWrapper.in(CollUtil.isNotEmpty(fileIds), "fileId", fileIds);
//        queryWrapper.in(CollUtil.isNotEmpty(textIds), "textId", textIds);
        // 修改为或关系
        queryWrapper.and(wrapper -> {
            wrapper.in(CollUtil.isNotEmpty(fileIds), "fileId", fileIds)
                    .or()
                    .in(CollUtil.isNotEmpty(textIds), "textId", textIds);
        });
        queryWrapper.eq(StringUtils.isNotBlank(mode), "mode", mode);

        // 添加时间范围查询条件
        if (startCreateTime != null && endCreateTime != null) {
            queryWrapper.between("create_time", startCreateTime, endCreateTime);
        } else if (startCreateTime != null) {
            queryWrapper.ge("create_time", startCreateTime); // 大于等于开始时间
        } else if (endCreateTime != null) {
            queryWrapper.le("create_time", endCreateTime); // 小于等于结束时间
        }

        // 添加排序条件
        queryWrapper.orderBy(SqlUtils.validSortField(sortField),
                sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);

        return queryWrapper;
    }
}




