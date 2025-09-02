package com.yupi.springbootinit.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.config.CosClientConfig;
import com.yupi.springbootinit.constant.CommonConstant;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.GenabstractForMultiFileQueryRequest;
import com.yupi.springbootinit.model.entity.GenabstractForMultiFile;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemVO;
import com.yupi.springbootinit.model.vo.GenabstractForMultiFileVO;
import com.yupi.springbootinit.model.vo.GenabstractForSingleFileVO;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.GenabstractForMultiFileService;
import com.yupi.springbootinit.mapper.GenabstractForMultiFileMapper;
import com.yupi.springbootinit.utils.SqlUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 86188
 * @description 针对表【genabstract_for_multi_file(多文档摘要生成记录表)】的数据库操作Service实现
 * @createDate 2025-05-10 08:34:53
 */


@Service
public class GenabstractForMultiFileServiceImpl extends ServiceImpl<GenabstractForMultiFileMapper, GenabstractForMultiFile>
        implements GenabstractForMultiFileService {

    @Resource
    private ArticleFileService  articleFileService;

    @Override
    public GenabstractForMultiFileVO genabstractForMultiFileVO(GenabstractForMultiFile genabstractForMultiFile, HttpServletRequest request) {
        GenabstractForMultiFileVO genabstractForMultiFileVO = new GenabstractForMultiFileVO();

        String session_id = genabstractForMultiFile.getSession_id();
        List<GenabstractForMultiFile> genabstractForMultiFiles = this.list(new QueryWrapper<GenabstractForMultiFile>().eq("session_id", session_id));
        ArrayList<Long> fileIds = new ArrayList<>();
        ArrayList<String> fileNames = new ArrayList<>();
        ArrayList<String> fileUrls = new ArrayList<>();
        // 遍历genabstractForMultiFiles
        for (GenabstractForMultiFile MultiFile : genabstractForMultiFiles) {
            fileIds.add(MultiFile.getFileId());
            fileNames.add(MultiFile.getFileName());
            fileUrls.add(CosClientConfig.cosHost+articleFileService.getById(MultiFile.getFileId()).getFileUrl());
        }
        genabstractForMultiFileVO.setId(genabstractForMultiFile.getId());
        genabstractForMultiFileVO.setFileIds(fileIds);
        genabstractForMultiFileVO.setFileNames(fileNames);
        genabstractForMultiFileVO.setFileUrls(fileUrls);
        genabstractForMultiFileVO.setSession_id(session_id);
        genabstractForMultiFileVO.setResult(this.getOne(new QueryWrapper<GenabstractForMultiFile>().eq("session_id", session_id).last("LIMIT 1")).getResult());
        genabstractForMultiFileVO.setCreateTime(genabstractForMultiFile.getCreateTime());

        ArrayList<GenAbstractForMultiFileItemVO> genAbstractForMultiFileItemVOS = new ArrayList<>();
        String items = genabstractForMultiFile.getItems();
        // 对items进行拆分封装
        // 按换行符拆分条目
        String[] entries = items.split("\n");
        for (String entry : entries) {
            // 按冒号拆分 title 和 description
            String[] parts = entry.split(":", 2); // 使用 limit=2 确保只分割第一个冒号
            if (parts.length == 2) {
                GenAbstractForMultiFileItemVO item = new GenAbstractForMultiFileItemVO();
                item.setTitle(parts[0]);
                item.setDescription(parts[1]);
                genAbstractForMultiFileItemVOS.add(item);
            }
        }
        genabstractForMultiFileVO.setItems(genAbstractForMultiFileItemVOS);

        return genabstractForMultiFileVO;
    }

    @Override
    public Page<GenabstractForMultiFileVO> getGenabstractForMultiFileVOPage(Page<GenabstractForMultiFile> genabstractForMultiFilePage, HttpServletRequest request) {
        Page<GenabstractForMultiFileVO> genabstractForMultiFileVOPage = new Page<>(
                genabstractForMultiFilePage.getCurrent(),
                genabstractForMultiFilePage.getSize(),
                genabstractForMultiFilePage.getTotal()
        );

        // 如果原始分页中有记录，则进行转换
        if (CollUtil.isNotEmpty(genabstractForMultiFilePage.getRecords())) {
            // 先按照session_id分组
            Map<String, List<GenabstractForMultiFile>> groupedBySessionId = genabstractForMultiFilePage.getRecords()
                    .stream()
                    .collect(Collectors.groupingBy(GenabstractForMultiFile::getSession_id));

            // 然后对每个分组进行转换
            List<GenabstractForMultiFileVO> voList = groupedBySessionId.values()
                    .stream()
                    .map(group -> group.get(0))
                    .map(genabstract -> genabstractForMultiFileVO(genabstract, request))
                    .collect(Collectors.toList());

            genabstractForMultiFileVOPage.setRecords(voList);
            genabstractForMultiFileVOPage.setTotal(groupedBySessionId.size());
        }
        return genabstractForMultiFileVOPage;
    }

    @Override
    public QueryWrapper<GenabstractForMultiFile> getQueryWrapper(GenabstractForMultiFileQueryRequest genabstractForMultiFileQueryRequest) {
        QueryWrapper<GenabstractForMultiFile> queryWrapper = new QueryWrapper<>();

        if (genabstractForMultiFileQueryRequest == null) {
            return queryWrapper;
        }
        // 获取查询参数
        Long id = genabstractForMultiFileQueryRequest.getId();
        Long userId = genabstractForMultiFileQueryRequest.getUserId();
        String fileName = genabstractForMultiFileQueryRequest.getFileName();
        Date startCreateTime = genabstractForMultiFileQueryRequest.getStartCreateTime();
        Date endCreateTime = genabstractForMultiFileQueryRequest.getEndCreateTime();
        String sortField = genabstractForMultiFileQueryRequest.getSortField();
        String sortOrder = genabstractForMultiFileQueryRequest.getSortOrder();

        queryWrapper.eq(id != null && id > 0, "id", id);
        queryWrapper.eq(userId != null && userId > 0, "userId", userId);
        queryWrapper.like(fileName != null, "fileName", fileName);

        // 添加时间范围查询条件
        if (startCreateTime != null && endCreateTime != null) {
            queryWrapper.between("create_time", startCreateTime, endCreateTime);
        } else if (startCreateTime != null) {
            queryWrapper.ge("create_time", startCreateTime); // 大于等于开始时间
        } else if (endCreateTime != null) {
            queryWrapper.le("create_time", endCreateTime); // 小于等于结束时间
        }

        // 添加排序条件
//        queryWrapper.orderBy(SqlUtils.validSortField(sortField),
//                sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
//                sortField);
        // 设置默认排序字段和顺序
        if (sortField == null || sortField.isEmpty()) {
            sortField = "create_time"; // 默认按创建时间排序
        }
        if (sortOrder == null || sortOrder.isEmpty()) {
            sortOrder = CommonConstant.SORT_ORDER_DESC; // 默认降序
        }
        queryWrapper.orderBy(SqlUtils.validSortField(sortField),
        sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
        sortField);

        return queryWrapper;
    }


}




