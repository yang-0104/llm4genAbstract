package com.yupi.springbootinit.manager;

// dashscope SDK的版本 >= 2.18.2
import java.io.File;
import java.util.Arrays;
import java.lang.System;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.yupi.springbootinit.utils.KimiUtils.java_sdk.MoonshotAiUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeepseekAI {
    public static GenerationResult callWithMessage(String fileContent) throws ApiException, NoApiKeyException, InputRequiredException {
        Generation gen = new Generation();
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("You are a helpful assistant.")
                .build();
        Message fileMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(fileContent)
                .build();
        Message userMsg = Message.builder()
                .role(Role.ASSISTANT.getValue())
                .content("请简单介绍 大模型.pdf 讲了啥")
                .build();
        GenerationParam param = GenerationParam.builder()
                // 若没有配置环境变量，请用百炼API Key将下行替换为：.apiKey("sk-xxx")
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                // 此处以qwen-plus为例，可按需更换模型名称。模型列表：https://help.aliyun.com/zh/model-studio/getting-started/models
                .model("deepseek-r1")
                .messages(Arrays.asList(systemMsg, fileMsg, userMsg))
                .temperature(0.3F)
                .maxTokens(512)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
        return gen.call(param);
    }
    public static void main3(String[] args) {

        // 1. 上传文件 获取文件id
        String filepathname= "C:\\Users\\86188\\Desktop\\毕设\\大模型.pdf";
        File pdfFile = new File(filepathname);
        String uploadResponse = MoonshotAiUtils.uploadFile(pdfFile);
        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
        String fileId = fileResponse.getStr("id");

        // 2. 获取文件内容
        String fileContent = MoonshotAiUtils.getFileContent(fileId);

        try {
            GenerationResult result = callWithMessage(fileContent);
            log.info("Deepseek reasoning: {}", result.getOutput().getChoices().get(0).getMessage().getReasoningContent());
            log.info("Deepseek content: {}", result.getOutput().getChoices().get(0).getMessage().getContent());
        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            log.error("An error occurred while calling the generation service", e);
        }
        System.exit(0);
    }
}
