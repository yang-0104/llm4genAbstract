package com.yupi.springbootinit.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.config.CosClientConfig;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.articleFile.ArticleFileQueryRequest;
import com.yupi.springbootinit.model.entity.AiReadRecord;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.GenabstractForSingleFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.AiReadMessageVO;
import com.yupi.springbootinit.model.vo.AiReadRecordVO;
import com.yupi.springbootinit.model.vo.ArticleFileVO;
import com.yupi.springbootinit.service.AiReadRecordService;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.GenabstractForSingleFileService;
import com.yupi.springbootinit.service.UserService;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/AiReadRecord")
@Slf4j
public class AiReadRecordController {
    @Resource
    private UserService userService;

    @Resource
    private AiReadRecordService aiReadRecordService;

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private GenabstractForSingleFileService genabstractForSingleFileService;

    @GetMapping("/my/list/vo")
    public BaseResponse<List<AiReadRecordVO>> listMyAiReadRecordVO(Integer number, HttpServletRequest request) {

        // 设置默认值
        if (number == null || number <= 0) {
            number = 4; // 默认返回4条记录
        }

        // 1. 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }


        // 查询最近上传的number个文件
        List<ArticleFile> articleFiles = articleFileService.list(new QueryWrapper<ArticleFile>().orderByDesc("createTime").last("LIMIT " + number));


        List<AiReadRecordVO> result = new ArrayList<>();
        // 遍历articleFiles
        for (ArticleFile articleFile : articleFiles) {
            AiReadRecordVO aiReadRecordVO = new AiReadRecordVO();
            aiReadRecordVO.setFileUrl(CosClientConfig.cosHost + articleFile.getFileUrl()+CosClientConfig.filePreView);
            aiReadRecordVO.setFileTitle(articleFile.getName());
            aiReadRecordVO.setImageUrl(CosClientConfig.cosHost+articleFile.getFileUrl()+CosClientConfig.fileImage);
            aiReadRecordVO.setCreateTime(articleFile.getCreateTime());

            Long id = articleFile.getId();
            // 遍历aiRead记录表中fileId为id的记录，并封装在List<AiReadMessageVO> aiReadMessageVOS 中
            List<AiReadRecord> aiReadRecords = aiReadRecordService.list(new QueryWrapper<AiReadRecord>().eq("fileId", id));
            if (aiReadRecords.size()>0){
                List<AiReadMessageVO> aiReadMessageVOList=aiReadRecords.stream()
                        .filter(aiReadRecord -> aiReadRecord.getStatus() != null) // 仅处理status不为null的记录
                        .map(aiReadRecord -> {
                            AiReadMessageVO aiReadMessageVO = new AiReadMessageVO();
                            aiReadMessageVO.setId(aiReadRecord.getId());
                            aiReadMessageVO.setMessage(aiReadRecord.getMessage());
                            aiReadMessageVO.setStatus(aiReadRecord.getStatus());
                            return aiReadMessageVO;
                        }).collect(Collectors.toList());
                aiReadRecordVO.setAiReadMessageVOList(aiReadMessageVOList);
                aiReadRecordVO.setMessageNum(aiReadRecords.size());
                aiReadRecordVO.setSessionId(aiReadRecords.get(0).getSession_id());
            } else {
                aiReadRecordVO.setAiReadMessageVOList(new ArrayList<>());
                aiReadRecordVO.setMessageNum(0);
                GenabstractForSingleFile genabstractForSingleFile = genabstractForSingleFileService.getOne(new QueryWrapper<GenabstractForSingleFile>().eq("fileId", id));
                aiReadRecordVO.setSessionId(genabstractForSingleFile.getSession_id());
            }
            result.add(aiReadRecordVO);
        }

//
//        // 1. 先查询最近的number个不同的sessionId
//        List<String> recentSessionIds = aiReadRecordService.listObjs(
//                new QueryWrapper<AiReadRecord>()
//                        .select("DISTINCT session_id") // 添加createTime到SELECT
//                        .eq("userId", loginUser.getId())
////                        .orderByDesc("createTime")
//                        .last("LIMIT " + number),
//                o -> (String) o
//        );
//
//        // 2. 查询这些sessionId的所有记录
//        List<AiReadRecord> records = aiReadRecordService.list(
//                new QueryWrapper<AiReadRecord>()
//                        .in("session_id", recentSessionIds)
//                        .orderByDesc("createTime")
//        );
//
//        // 3. 转换为VO对象
//        List<AiReadRecordVO> result = new ArrayList<>();
//        // 按sessionId分组
//        Map<String, List<AiReadRecord>> recordsBySession = records.stream()
//                .collect(Collectors.groupingBy(AiReadRecord::getSession_id));
//
//        // 遍历每个session的记录
//        for (Map.Entry<String, List<AiReadRecord>> entry : recordsBySession.entrySet()) {
//
//            // 对于每一个sessionId
//            String sessionId = entry.getKey();
//            List<AiReadRecord> sessionRecords = entry.getValue();
//
//            // 创建VO对象
//            AiReadRecordVO vo = new AiReadRecordVO();
//
//            // 将sessionRecords转换为List<AiReadMessageVO> aiReadMessageVOList
//            List<AiReadMessageVO> aiReadMessageVOList = sessionRecords.stream()
//                    .filter(aiReadRecord -> aiReadRecord.getStatus() != null) // 仅处理status不为null的记录
//                    .map(aiReadRecord -> {
//                AiReadMessageVO aiReadMessageVO = new AiReadMessageVO();
//                aiReadMessageVO.setId(aiReadRecord.getId());
//                aiReadMessageVO.setMessage(aiReadRecord.getMessage());
//                aiReadMessageVO.setStatus(aiReadRecord.getStatus());
//                return aiReadMessageVO;
//            }).collect(Collectors.toList());
//
//            vo.setAiReadMessageVOList(aiReadMessageVOList);
//            vo.setMessageNum(aiReadMessageVOList.size());
//            vo.setSessionId(sessionId);
//            // 获取该session的最新记录
//            AiReadRecord latestRecord = sessionRecords.get(0);
//            vo.setCreateTime(latestRecord.getCreateTime());
//            ArticleFile file = articleFileService.getById(latestRecord.getFileId());
//            vo.setFileUrl(CosClientConfig.cosHost+file.getFileUrl()+CosClientConfig.filePreView);
//            vo.setFileTitle(file.getName());
//            vo.setImageUrl(CosClientConfig.cosHost+file.getFileUrl()+CosClientConfig.fileImage);
//
//            result.add(vo);
//        }
//        // 按创建时间降序排序
//        result.sort((o1, o2) -> o2.getCreateTime().compareTo(o1.getCreateTime()));
//        // 确保只返回number个结果
//        if (result.size() > number) {
//            result = result.subList(0, number);
//        }
        return ResultUtils.success(result);
    }
}
