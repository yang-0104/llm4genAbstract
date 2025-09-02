package com.yupi.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.GenabstractForSingleFile.GenabstractForSingleFileQueryRequest;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.GenabstractForSingleFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.GenabstractForSingleFileVO;
import com.yupi.springbootinit.service.GenabstractForSingleFileService;
import com.yupi.springbootinit.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/GenabstractForSingleFile")
@Slf4j
public class GenabstractForSingleFileController {

    @Resource
    private UserService userService;

    @Resource
    private GenabstractForSingleFileService genabstractForSingleFileService;

    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<GenabstractForSingleFileVO>> listMyGenabstractForSingleFileVO(@RequestBody GenabstractForSingleFileQueryRequest genabstractForSingleFileQueryRequest, HttpServletRequest request){
        if (genabstractForSingleFileQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        genabstractForSingleFileQueryRequest.setUserId(loginUser.getId());
        long current = genabstractForSingleFileQueryRequest.getCurrent();
        long size = genabstractForSingleFileQueryRequest.getPageSize();
        Page<GenabstractForSingleFile> genabstractForSingleFilePage = genabstractForSingleFileService.page(new Page<>(current, size),
                genabstractForSingleFileService.getQueryWrapper(genabstractForSingleFileQueryRequest));
        return ResultUtils.success(genabstractForSingleFileService.getGenabstractForSingleFileVOPage(genabstractForSingleFilePage, request));
    }

}
