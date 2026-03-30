package com.yupi.springbootinit.service.chat;

import cn.hutool.core.io.resource.InputStreamResource;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.dashscope.app.Application;
import com.alibaba.dashscope.app.ApplicationParam;
import com.alibaba.dashscope.app.ApplicationResult;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.config.AppAiProperties;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.vo.ChatResponseVO;
import com.yupi.springbootinit.service.chat.adapter.MoonshotDocumentGateway;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;

@Service
public class ExperimentalAgentService {

    @Resource
    private AppAiProperties appAiProperties;

    @Resource
    private MoonshotDocumentGateway moonshotDocumentGateway;

    public ChatResponseVO startFromMultiFiles(MultipartFile[] multipartFiles) throws IOException {
        if (multipartFiles == null || multipartFiles.length == 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择文件");
        }
        JSONArray resultArray = new JSONArray();
        for (int i = 0; i < multipartFiles.length; i++) {
            MultipartFile file = multipartFiles[i];
            InputStreamResource inputStreamResource = new InputStreamResource(file.getInputStream(), file.getOriginalFilename());
            String fileId = moonshotDocumentGateway.uploadForExtraction(inputStreamResource);
            String fileContent = moonshotDocumentGateway.getFileContent(fileId);
            JSONObject fileInfo = new JSONObject();
            fileInfo.set("index", i + 1);
            fileInfo.set("fileName", file.getOriginalFilename());
            fileInfo.set("fileType", file.getContentType());
            fileInfo.set("fileContent", fileContent);
            resultArray.add(fileInfo);
        }
        return callAgent(JSONUtil.toJsonStr(resultArray), null);
    }

    public ChatResponseVO startFromFile(MultipartFile multipartFile) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        InputStreamResource inputStreamResource = new InputStreamResource(multipartFile.getInputStream(), multipartFile.getOriginalFilename());
        String fileId = moonshotDocumentGateway.uploadForExtraction(inputStreamResource);
        String fileContent = moonshotDocumentGateway.getFileContent(fileId);
        return callAgent(fileContent, null);
    }

    public ChatResponseVO startFromText(GenChartByAiFromTextRequest request) {
        if (request == null || StringUtils.isBlank(request.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容不能为空");
        }
        return callAgent("标题为：" + request.getTitle() + "，内容是：" + request.getContent(), null);
    }

    public ChatResponseVO sendMessage(String sessionId, String message) {
        if (StringUtils.isBlank(sessionId) || StringUtils.isBlank(message)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话或消息不能为空");
        }
        return callAgent(message, sessionId);
    }

    private ChatResponseVO callAgent(String prompt, String sessionId) {
        String appId = appAiProperties.getExperimentalAgentAppId();
        if (StringUtils.isBlank(appId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "实验性 Agent 能力未配置");
        }

        ApplicationParam.Builder builder = ApplicationParam.builder()
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .appId(appId)
                .prompt(prompt);
        if (StringUtils.isNotBlank(sessionId)) {
            builder.sessionId(sessionId);
        }

        Application application = new Application();
        ApplicationResult result = application.call(builder.build());
        ChatResponseVO responseVO = new ChatResponseVO();
        responseVO.setSessionId(result.getOutput().getSessionId());
        responseVO.setGenText(result.getOutput().getText());
        return responseVO;
    }
}
