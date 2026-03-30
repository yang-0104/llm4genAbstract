package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.manager.QwenAI;
import com.yupi.springbootinit.service.chat.adapter.QwenChatGateway;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class StructuredJsonOutputService {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Resource
    private QwenChatGateway qwenChatGateway;

    @Resource
    private ModelResolver modelResolver;

    public <T> T parseOrRepair(String rawResponse, Class<T> clazz, String schemaHint) {
        String normalized = stripJsonFence(rawResponse);
        try {
            return objectMapper.readValue(normalized, clazz);
        } catch (Exception firstError) {
            log.warn("Structured parse failed, try repair. target={}", clazz.getSimpleName(), firstError);
            List<Message> repairMessages = new ArrayList<>();
            repairMessages.add(QwenAI.createMessage(Role.SYSTEM, "你是一名严格的 JSON 修复器，只能输出合法 JSON。"));
            repairMessages.add(QwenAI.createMessage(Role.USER,
                    "请把下面内容修复成严格 JSON，不要补充解释，不要输出 Markdown 代码块。\n目标结构：" + schemaHint + "\n原始内容：\n" + rawResponse));
            GenerationResult repairResult = qwenChatGateway.generate(
                    repairMessages,
                    modelResolver.resolveChatModel(null),
                    false
            );
            String repaired = repairResult.getOutput().getChoices().get(0).getMessage().getContent();
            try {
                return objectMapper.readValue(stripJsonFence(repaired), clazz);
            } catch (Exception secondError) {
                log.error("Structured parse repair failed, target={}", clazz.getSimpleName(), secondError);
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "结构化结果解析失败");
            }
        }
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "结构化结果序列化失败");
        }
    }

    public <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(StringUtils.defaultString(json, "{}"), clazz);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "结构化结果解析失败");
        }
    }

    public String stripJsonFence(String response) {
        String trimmed = StringUtils.trimToEmpty(response);
        if (trimmed.startsWith("```")) {
            int firstLineBreak = trimmed.indexOf('\n');
            int fenceEnd = trimmed.lastIndexOf("```");
            if (firstLineBreak > 0 && fenceEnd > firstLineBreak) {
                return trimmed.substring(firstLineBreak + 1, fenceEnd).trim();
            }
        }
        return trimmed;
    }
}
