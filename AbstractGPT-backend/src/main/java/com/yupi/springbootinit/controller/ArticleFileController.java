package com.yupi.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.annotation.AuthCheck;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.DeleteRequest;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.constant.UserConstant;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.exception.ThrowUtils;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileAddRequest;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileEditRequest;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileQueryRequest;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileUpdateRequest;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.AiReadRecordVO;
import com.yupi.springbootinit.model.vo.ArticleFileVO;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.UserService;
import com.yupi.springbootinit.service.chat.AiReadWorkflowService;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 文件接口
 *
 * 
 * 
 */
@RestController
@RequestMapping("/article")
public class ArticleFileController {

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private UserService userService;

    @Resource
    private AiReadWorkflowService aiReadWorkflowService;

    // region 增删改查

    /**
     * 创建
     *
     * @param articleFileAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    public BaseResponse<Long> addArticleFile(@RequestBody ArticleFileAddRequest articleFileAddRequest, HttpServletRequest request) {
        if (articleFileAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ArticleFile articleFile = new ArticleFile();
        BeanUtils.copyProperties(articleFileAddRequest, articleFile);
        User loginUser = userService.getLoginUser(request);
        articleFile.setUserId(loginUser.getId());
        boolean result = articleFileService.save(articleFile);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        long newArticleFileId = articleFile.getId();
        return ResultUtils.success(newArticleFileId);
    }

    /**
     * 删除
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteArticleFile(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.getLoginUser(request);
        long id = deleteRequest.getId();
        // 判断是否存在
        ArticleFile oldArticleFile = articleFileService.getById(id);
        ThrowUtils.throwIf(oldArticleFile == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可删除
        if (!oldArticleFile.getUserId().equals(user.getId()) && !userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean b = articleFileService.removeById(id);
        return ResultUtils.success(b);
    }

    /**
     * 更新（仅管理员）
     *
     * @param articleFileUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateArticleFile(@RequestBody ArticleFileUpdateRequest articleFileUpdateRequest) {
        if (articleFileUpdateRequest == null || articleFileUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ArticleFile articleFile = new ArticleFile();
        BeanUtils.copyProperties(articleFileUpdateRequest, articleFile);
        long id = articleFileUpdateRequest.getId();
        // 判断是否存在
        ArticleFile oldArticleFile = articleFileService.getById(id);
        ThrowUtils.throwIf(oldArticleFile == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = articleFileService.updateById(articleFile);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 获取（封装类）
     *
     * @param id
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<ArticleFileVO> getArticleFileById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ArticleFile articleFile = articleFileService.getById(id);
        if (articleFile == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        return ResultUtils.success(articleFileService.getArticleFileVO(articleFile, request));
    }

    /**
     * 分页获取列表
     *
     * @param articleFileQueryRequest
     * @return
     */
    @PostMapping("/list/page")
//    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ArticleFile>> listArticleFileByPage(@RequestBody ArticleFileQueryRequest articleFileQueryRequest) {
        long current = articleFileQueryRequest.getCurrent();
        long size = articleFileQueryRequest.getPageSize();
        Page<ArticleFile> articleFilePage = articleFileService.page(new Page<>(current, size),
                articleFileService.getQueryWrapper(articleFileQueryRequest));
        return ResultUtils.success(articleFilePage);
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param articleFileQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<ArticleFileVO>> listArticleFileVOByPage(@RequestBody ArticleFileQueryRequest articleFileQueryRequest,
                                                                     HttpServletRequest request) {
        long current = articleFileQueryRequest.getCurrent();
        long size = articleFileQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<ArticleFile> articleFilePage = articleFileService.page(new Page<>(current, size),
                articleFileService.getQueryWrapper(articleFileQueryRequest));
        return ResultUtils.success(articleFileService.getArticleFileVOPage(articleFilePage, request));
    }

    /**
     * 分页获取当前用户创建的资源列表
     *
     * @param articleFileQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<ArticleFileVO>> listMyArticleFileVOByPage(@RequestBody ArticleFileQueryRequest articleFileQueryRequest,
                                                                       HttpServletRequest request) {
        if (articleFileQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        articleFileQueryRequest.setUserId(loginUser.getId());
        long current = articleFileQueryRequest.getCurrent();
        long size = articleFileQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<ArticleFile> articleFilePage = articleFileService.page(new Page<>(current, size),
                articleFileService.getQueryWrapper(articleFileQueryRequest));
        return ResultUtils.success(articleFileService.getArticleFileVOPage(articleFilePage, request));
    }

    // endregion

//    /**
//     * 分页搜索（从 ES 查询，封装类）
//     *
//     * @param articleFileQueryRequest
//     * @param request
//     * @return
//     */
//    @PostMapping("/search/page/vo")
//    public BaseResponse<Page<ArticleFileVO>> searchArticleFileVOByPage(@RequestBody ArticleFileQueryRequest articleFileQueryRequest,
//            HttpServletRequest request) {
//        long size = articleFileQueryRequest.getPageSize();
//        // 限制爬虫
//        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
//        Page<ArticleFile> articleFilePage = articleFileService.searchFromEs(articleFileQueryRequest);
//        return ResultUtils.success(articleFileService.getArticleFileVOPage(articleFilePage, request));
//    }

    /**
     * 编辑（用户）
     *
     * @param articleFileEditRequest
     * @param request
     * @return
     */
    @PostMapping("/edit")
    public BaseResponse<Boolean> editArticleFile(@RequestBody ArticleFileEditRequest articleFileEditRequest, HttpServletRequest request) {
        if (articleFileEditRequest == null || articleFileEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ArticleFile articleFile = new ArticleFile();
        BeanUtils.copyProperties(articleFileEditRequest, articleFile);
        User loginUser = userService.getLoginUser(request);
        long id = articleFileEditRequest.getId();
        // 判断是否存在
        ArticleFile oldArticleFile = articleFileService.getById(id);
        ThrowUtils.throwIf(oldArticleFile == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可编辑
        if (!oldArticleFile.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = articleFileService.updateById(articleFile);
        return ResultUtils.success(result);
    }

    /**
     * 进入AI阅读，返回aiReadRecordVO
     *
     * @param fileId
     * @param request
     * @return
     */
    @PostMapping("/enterAiRead")
    public BaseResponse<AiReadRecordVO> enterAiRead(Long fileId, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(aiReadWorkflowService.openAiRead(fileId, loginUser));
    }
}
