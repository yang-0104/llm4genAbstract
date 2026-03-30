package com.yupi.springbootinit.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yupi.springbootinit.utils.KimiUtils.java_demo.*;
import com.yupi.springbootinit.utils.KimiUtils.java_sdk.*;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Slf4j
public class KimiAI {
    private static final String API_KEY = System.getenv("MOONSHOT_API_KEY");
    private static final String MODEL = "moonshot-v1-32k";




    public static void main2(String[] args) {
            if (API_KEY == null || API_KEY.isBlank()) {
                throw new IllegalStateException("MOONSHOT_API_KEY is not configured");
            }

            Client client = new Client(API_KEY);

            // 1. 上传文件 获取文件id
            String filepathname= "C:\\Users\\86188\\Desktop\\毕设\\大模型.pdf";
            File pdfFile = new File(filepathname);
            String uploadResponse = MoonshotAiUtils.uploadFile(pdfFile);
            JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
            String fileId = fileResponse.getStr("id");

            // 2. 获取文件内容
            String fileContent = MoonshotAiUtils.getFileContent(fileId);

            // 3. 构建消息列表
            final List<ChatCompletionMessage> messages = List.of(
                    new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(),
                            "你是 Kimi，由 Moonshot AI 提供的人工智能助手，你更擅长中文和英文的对话。你会为用户提供安全，有帮助，准确的回答。同时，你会拒绝一些涉及恐怖主义，种族歧视，黄色暴力等问题的回答。Moonshot AI 为专有名词，不可翻译成其他语言。"),
                    new ChatCompletionMessage(ChatMessageRole.USER.value(),
                            fileContent),
                    new ChatCompletionMessage(ChatMessageRole.ASSISTANT.value(),
                            "请简单介绍 大模型.pdf 讲了啥")
            );

            // 4. 发起请求
            try {
                ChatCompletionResponse response = client.ChatCompletion(new ChatCompletionRequest(
                        MODEL,
                        messages,
                        500,
                        0.3f,
                        1
                ));
                for (ChatCompletionChoice choice : response.getChoices()) {
                    log.info("Kimi content: {}", choice.getMessage().getContent());
                }
            } catch (IOException e) {
                log.error("Kimi chat completion failed", e);
            }
            // 4. 发起请求-流式输出
            try {
                client.ChatCompletionStream(new ChatCompletionRequest(
                        MODEL,
                        messages,
                        50,
                        0.3f,
                        1
                )).subscribe(
                        streamResponse -> {
                            if (streamResponse.getChoices().isEmpty()) {
                                return;
                            }
                            for (ChatCompletionStreamChoice choice : streamResponse.getChoices()) {
                                String finishReason = choice.getFinishReason();
                                if (finishReason != null) {
                                    log.info("Kimi finish reason: {}", finishReason);
                                    continue;
                                }
                                log.debug("Kimi stream chunk: {}", choice.getDelta().getContent());
                            }
                        },
                        error -> log.error("Kimi stream failed", error),
                        () -> log.info("Kimi stream complete")
                );
            } catch (Exception e) {
                log.error("Kimi streaming request failed", e);
            }
    }
}
