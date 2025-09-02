package com.yupi.springbootinit.controller;

import cn.hutool.core.io.resource.InputStreamResource;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.annotation.AuthCheck;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.DeleteRequest;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.constant.UserConstant;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.exception.ThrowUtils;
import com.yupi.springbootinit.manager.QwenAI;
import com.yupi.springbootinit.model.dto.chart.*;
import com.yupi.springbootinit.model.entity.Chart;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.AIResponseVO;
import com.yupi.springbootinit.service.ChartService;
import com.yupi.springbootinit.service.UserService;
import com.yupi.springbootinit.utils.KimiUtils.java_sdk.MoonshotAiUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 帖子接口
 *
 * 
 * 
 */
@RestController
@RequestMapping("/chart")
@Slf4j
public class ChartController {

    @Resource
    private ChartService chartService;

    @Resource
    private UserService userService;

    @Resource
    private QwenAI qwenAI;

    // region 增删改查

    /**
     * 创建
     *
     * @param chartAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    public BaseResponse<Long> addChart(@RequestBody ChartAddRequest chartAddRequest, HttpServletRequest request) {
        if (chartAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Chart chart = new Chart();
        BeanUtils.copyProperties(chartAddRequest, chart);
        User loginUser = userService.getLoginUser(request);
        chart.setUserId(loginUser.getId());
        boolean result = chartService.save(chart);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        long newChartId = chart.getId();
        return ResultUtils.success(newChartId);
    }

    /**
     * 删除
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteChart(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.getLoginUser(request);
        long id = deleteRequest.getId();
        // 判断是否存在
        Chart oldChart = chartService.getById(id);
        ThrowUtils.throwIf(oldChart == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可删除
        if (!oldChart.getUserId().equals(user.getId()) && !userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean b = chartService.removeById(id);
        return ResultUtils.success(b);
    }

    /**
     * 更新（仅管理员）
     *
     * @param chartUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateChart(@RequestBody ChartUpdateRequest chartUpdateRequest) {
        if (chartUpdateRequest == null || chartUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Chart chart = new Chart();
        BeanUtils.copyProperties(chartUpdateRequest, chart);
        long id = chartUpdateRequest.getId();
        // 判断是否存在
        Chart oldChart = chartService.getById(id);
        ThrowUtils.throwIf(oldChart == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = chartService.updateById(chart);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 获取
     *
     * @param id
     * @return
     */
    @GetMapping("/get")
    public BaseResponse<Chart> getChartById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Chart chart = chartService.getById(id);
        if (chart == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        return ResultUtils.success(chart);
    }

//    /**
//     * 分页获取列表（仅管理员）
//     *
//     * @param chartQueryRequest
//     * @return
//     */
//    @PostMapping("/list/page")
//    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
//    public BaseResponse<Page<Chart>> listChartByPage(@RequestBody ChartQueryRequest chartQueryRequest) {
//        long current = chartQueryRequest.getCurrent();
//        long size = chartQueryRequest.getPageSize();
//        Page<Chart> chartPage = chartService.page(new Page<>(current, size),
//                chartService.getQueryWrapper(chartQueryRequest));
//        return ResultUtils.success(chartPage);
//    }

    /**
     * 分页获取列表
     *
     * @param chartQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page")
    public BaseResponse<Page<Chart>> listChartByPage(@RequestBody ChartQueryRequest chartQueryRequest,
            HttpServletRequest request) {
        long current = chartQueryRequest.getCurrent();
        long size = chartQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Chart> chartPage = chartService.page(new Page<>(current, size),
                chartService.getQueryWrapper(chartQueryRequest));
        return ResultUtils.success(chartPage);
    }

    /**
     * 分页获取当前用户创建的资源列表
     *
     * @param chartQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/my/list/page")
    public BaseResponse<Page<Chart>> listMyChartByPage(@RequestBody ChartQueryRequest chartQueryRequest,
            HttpServletRequest request) {
        if (chartQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        chartQueryRequest.setUserId(loginUser.getId());
        long current = chartQueryRequest.getCurrent();
        long size = chartQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Chart> chartPage = chartService.page(new Page<>(current, size),
                chartService.getQueryWrapper(chartQueryRequest));
        return ResultUtils.success(chartPage);
    }

    // endregion

    /**
     * 编辑（用户）
     *
     * @param chartEditRequest
     * @param request
     * @return
     */
    @PostMapping("/edit")
    public BaseResponse<Boolean> editChart(@RequestBody ChartEditRequest chartEditRequest, HttpServletRequest request) {
        if (chartEditRequest == null || chartEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Chart chart = new Chart();
        BeanUtils.copyProperties(chartEditRequest, chart);
        User loginUser = userService.getLoginUser(request);
        long id = chartEditRequest.getId();
        // 判断是否存在
        Chart oldChart = chartService.getById(id);
        ThrowUtils.throwIf(oldChart == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可编辑
        if (!oldChart.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = chartService.updateById(chart);
        return ResultUtils.success(result);
    }

    @PostMapping("/gen/fromtext")
    public BaseResponse<AIResponseVO> genChartByAi(@RequestBody GenChartByAiFromTextRequest genChartByAiFromTextRequest, HttpServletRequest request) {

        String mode = genChartByAiFromTextRequest.getMode();// 这部分还没开发，默认是生成摘要
        Integer  wordCount = genChartByAiFromTextRequest.getWordCount();
        String title = genChartByAiFromTextRequest.getTitle();
        String content = genChartByAiFromTextRequest.getContent();
        String model = genChartByAiFromTextRequest.getModel();
        boolean isdeepSearch = genChartByAiFromTextRequest.isDeepSearch();
        boolean isinternet = genChartByAiFromTextRequest.isInternet();

        // todo:加登录校验

        // 校验
        ThrowUtils.throwIf(StringUtils.isBlank(content), ErrorCode.PARAMS_ERROR, "内容不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(model), ErrorCode.PARAMS_ERROR, "模型不能为空");

        if (model.equals("Deepseek") && isdeepSearch) {
            model = "deepseek-r1";
        } else if (model.equals("Deepseek") && !isdeepSearch) {
            model = "deepseek-v3";
        }

        // 调用AI（非KIMI）
        GenerationResult generationResult;
        try {
            generationResult = qwenAI.callWithMessage(mode, wordCount, content, title, model, isinternet);
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        //KIMI 待开发 todo

        // 拆分generationResult(仅针对deepseekv3)
        String answear = "null";
        String reasoning_content = "null"; // 深度思考内容
        answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        reasoning_content= generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent();
        System.out.println(reasoning_content+answear);
        
        //4.对返回结果进行拆分 todo:最好改方法
        String[] splits = answear.split("【【【【【");
        if (splits.length < 3) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "生成错误");
        }
        AIResponseVO aiResponseVO = new AIResponseVO();
        String resultText = splits[1].trim();
        String code = splits[2].trim();
        // 将code转换为json

        
        // 插入数据库 todo


        // 响应
        aiResponseVO.setGenReasonContent(reasoning_content);
        aiResponseVO.setGenText(resultText);
        aiResponseVO.setGenCode(code);
        aiResponseVO.setChartId(123456789L); // TODO: 2025/4/7 需要改 
        return ResultUtils.success(aiResponseVO);
    }

    @PostMapping("/gen/fromfile")
    // todo:做多文件传输
    public BaseResponse<AIResponseVO> genChartByAi(@RequestPart("file") MultipartFile multipartFile, GenChartByAiFromFileRequest genChartByAiFromFileRequest, HttpServletRequest request) throws IOException {

        String title = "";
        String mode = genChartByAiFromFileRequest.getMode();// todo 这部分还没开发，默认是生成摘要
        Integer wordCount = genChartByAiFromFileRequest.getWordCount();
        String model = genChartByAiFromFileRequest.getModel();
        boolean isdeepSearch = genChartByAiFromFileRequest.isDeepSearch();
        boolean isinternet = genChartByAiFromFileRequest.isInternet();

        // 校验
//        ThrowUtils.throwIf(StringUtils.isBlank(multipartFile), ErrorCode.PARAMS_ERROR, "内容不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(model), ErrorCode.PARAMS_ERROR, "模型不能为空");

        // 登录校验
//        User loginUser = userService.getLoginUser(request);

        // 将MultipartFile转换为InputStreamResource
        InputStreamResource inputStreamResource = new InputStreamResource(multipartFile.getInputStream(), multipartFile.getOriginalFilename());

        // 1. 上传文件给kimi客户端 获取文件id
        String uploadResponse = MoonshotAiUtils.uploadFile(inputStreamResource);
        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
        String fileId = fileResponse.getStr("id");
        System.out.println("已上传KIMI");

        // 2. 根据文件id从kimi客户端获取文件内容
        String fileContent = MoonshotAiUtils.getFileContent(fileId);
        System.out.println("已获取文件内容");
        System.out.println("字数"+fileContent.length());

        if (model.equals("Deepseek") && isdeepSearch) {
            model = "deepseek-r1";
        } else if (model.equals("Deepseek") && !isdeepSearch) {
            model = "deepseek-v3";
        }

        // 调用AI（非KIMI）
        GenerationResult generationResult;
        try {
            System.out.println("调用AI");
            generationResult = qwenAI.callWithMessage(mode, wordCount, fileContent, title, model, isinternet);
            System.out.println("已调用AI");
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        //KIMI 待开发 todo

        // 拆分generationResult(仅针对deepseekv3)
        String answear = "";
        String reasoning_content = ""; // 深度思考内容
        answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        reasoning_content= generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent();
        System.out.println(reasoning_content+answear);

        //4.对返回结果进行拆分 todo:最好改方法
        String[] splits = answear.split("@@@@@@");
        if (splits.length < 2) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "生成错误");
        }
        AIResponseVO aiResponseVO = new AIResponseVO();
        String resultText = splits[0].trim();
        String code = splits[1].trim();

        // 插入数据库 todo

        // 响应
        aiResponseVO.setGenReasonContent(reasoning_content);
        aiResponseVO.setGenText(resultText);
        aiResponseVO.setGenCode(code);
        aiResponseVO.setChartId(123456789L); // TODO: 2025/4/7 需要改
        return ResultUtils.success(aiResponseVO);

    }

}
