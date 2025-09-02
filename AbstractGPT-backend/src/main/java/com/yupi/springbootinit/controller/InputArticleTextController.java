package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.entity.InputArticleText;
import com.yupi.springbootinit.service.InputArticleTextService;
import com.yupi.springbootinit.service.UserService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 文章接口
 *
 * 
 * 
 */
@RestController
@RequestMapping("/inputArticleText")
@Slf4j
public class InputArticleTextController {

    @Resource
    private InputArticleTextService inputArticleTextService;

    @Resource
    private UserService userService;

    // region 查

    /**
     * 根据 id 获取
     *
     * @param id
     * @return
     */
    @GetMapping("/get")
    public BaseResponse<InputArticleText> getInputArticleTextVOById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        InputArticleText inputArticleText = inputArticleTextService.getById(id);
        if (inputArticleText == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        return ResultUtils.success(inputArticleText);
    }

//    /**
//     * 分页获取列表（仅管理员）
//     *
//     * @param inputArticleTextQueryRequest
//     * @return
//     */
//    @PostMapping("/list/page")
//    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
//    public BaseResponse<Page<InputArticleText>> listInputArticleTextByPage(@RequestBody InputArticleTextQueryRequest inputArticleTextQueryRequest) {
//        long current = inputArticleTextQueryRequest.getCurrent();
//        long size = inputArticleTextQueryRequest.getPageSize();
//        Page<InputArticleText> inputArticleTextPage = inputArticleTextService.page(new Page<>(current, size),
//                inputArticleTextService.getQueryWrapper(inputArticleTextQueryRequest));
//        return ResultUtils.success(inputArticleTextPage);
//    }
//
//    /**
//     * 分页获取列表（封装类）
//     *
//     * @param inputArticleTextQueryRequest
//     * @param request
//     * @return
//     */
//    @PostMapping("/list/page/vo")
//    public BaseResponse<Page<InputArticleTextVO>> listInputArticleTextVOByPage(@RequestBody InputArticleTextQueryRequest inputArticleTextQueryRequest,
//            HttpServletRequest request) {
//        long current = inputArticleTextQueryRequest.getCurrent();
//        long size = inputArticleTextQueryRequest.getPageSize();
//        // 限制爬虫
//        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
//        Page<InputArticleText> inputArticleTextPage = inputArticleTextService.page(new Page<>(current, size),
//                inputArticleTextService.getQueryWrapper(inputArticleTextQueryRequest));
//        return ResultUtils.success(inputArticleTextService.getInputArticleTextVOPage(inputArticleTextPage, request));
//    }
//
//    /**
//     * 分页获取当前用户创建的资源列表
//     *
//     * @param inputArticleTextQueryRequest
//     * @param request
//     * @return
//     */
//    @PostMapping("/my/list/page/vo")
//    public BaseResponse<Page<InputArticleTextVO>> listMyInputArticleTextVOByPage(@RequestBody InputArticleTextQueryRequest inputArticleTextQueryRequest,
//            HttpServletRequest request) {
//        if (inputArticleTextQueryRequest == null) {
//            throw new BusinessException(ErrorCode.PARAMS_ERROR);
//        }
//        User loginUser = userService.getLoginUser(request);
//        inputArticleTextQueryRequest.setUserId(loginUser.getId());
//        long current = inputArticleTextQueryRequest.getCurrent();
//        long size = inputArticleTextQueryRequest.getPageSize();
//        // 限制爬虫
//        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
//        Page<InputArticleText> inputArticleTextPage = inputArticleTextService.page(new Page<>(current, size),
//                inputArticleTextService.getQueryWrapper(inputArticleTextQueryRequest));
//        return ResultUtils.success(inputArticleTextService.getInputArticleTextVOPage(inputArticleTextPage, request));
//    }


}
