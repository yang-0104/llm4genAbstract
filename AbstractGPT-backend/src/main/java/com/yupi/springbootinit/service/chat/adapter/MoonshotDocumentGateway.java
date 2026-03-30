package com.yupi.springbootinit.service.chat.adapter;

import cn.hutool.core.io.resource.InputStreamResource;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.utils.KimiUtils.java_sdk.MoonshotAiUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class MoonshotDocumentGateway {

    public String uploadForExtraction(InputStreamResource inputStreamResource) {
        String uploadResponse = MoonshotAiUtils.uploadFile(inputStreamResource);
        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
        String fileId = fileResponse.getStr("id");
        if (StringUtils.isBlank(fileId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传文件到 Kimi 失败");
        }
        return fileId;
    }

    public String getFileContent(String fileId) {
        String fileContent = MoonshotAiUtils.getFileContent(fileId);
        if (StringUtils.isBlank(fileContent)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "获取文件内容失败");
        }
        return fileContent;
    }
}
