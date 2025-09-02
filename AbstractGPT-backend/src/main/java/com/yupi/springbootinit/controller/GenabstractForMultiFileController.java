package com.yupi.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.GenabstractForMultiFileQueryRequest;

import com.yupi.springbootinit.model.entity.GenabstractForMultiFile;

import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.GenabstractForMultiFileVO;

import com.yupi.springbootinit.service.GenabstractForMultiFileService;
import com.yupi.springbootinit.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/GenabstractForMultiFile")
@Slf4j
public class GenabstractForMultiFileController {
    @Resource
    private UserService userService;

    @Resource
    private GenabstractForMultiFileService genabstractForMultiFileService;

    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<GenabstractForMultiFileVO>> listMyGenabstractForMultiFileVO(@RequestBody GenabstractForMultiFileQueryRequest genabstractForMultiFileQueryRequest, HttpServletRequest request){
        if (genabstractForMultiFileQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        genabstractForMultiFileQueryRequest.setUserId(loginUser.getId());
        long current = genabstractForMultiFileQueryRequest.getCurrent();
        long size = genabstractForMultiFileQueryRequest.getPageSize();

        Page<GenabstractForMultiFile> genabstractForMultiFilePage = genabstractForMultiFileService.page(new Page<>(current, size),
                genabstractForMultiFileService.getQueryWrapper(genabstractForMultiFileQueryRequest));
        return ResultUtils.success(genabstractForMultiFileService.getGenabstractForMultiFileVOPage(genabstractForMultiFilePage, request));
    }
}
