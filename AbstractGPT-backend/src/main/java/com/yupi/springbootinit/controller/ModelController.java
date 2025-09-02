package com.yupi.springbootinit.controller;


import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.exception.ThrowUtils;
import com.yupi.springbootinit.model.dto.model.ModelEditRequest;
import com.yupi.springbootinit.model.dto.post.PostEditRequest;
import com.yupi.springbootinit.model.entity.Model;
import com.yupi.springbootinit.model.entity.Post;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.service.ModelService;
import com.yupi.springbootinit.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/model")
@Slf4j
public class ModelController {

    @Resource
    private UserService userService;

    @Resource
    private ModelService modelService;

    @PostMapping("/my/list")
    public BaseResponse<List<Model>> listMyModel(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        List<Model> modelList = modelService.list(new QueryWrapper<Model>().eq("userId", loginUser.getId()));
        return ResultUtils.success(modelList);
    }

    @PostMapping("/edit")
    public BaseResponse<Boolean> editModel(@RequestBody ModelEditRequest modelEditRequest, HttpServletRequest request) {
        if (modelEditRequest == null || modelEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Model model = new Model();
        BeanUtils.copyProperties(modelEditRequest, model);

        boolean result = modelService.updateById(model);
        return ResultUtils.success(result);
    }

}
