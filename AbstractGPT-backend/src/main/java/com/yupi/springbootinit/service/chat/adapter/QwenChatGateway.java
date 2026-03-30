package com.yupi.springbootinit.service.chat.adapter;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.manager.QwenAI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class QwenChatGateway {

    public GenerationResult generate(List<Message> messages, String model, boolean internetSearch) {
        try {
            return QwenAI.callWithMessage(null, messages, model, internetSearch);
        } catch (NoApiKeyException | InputRequiredException e) {
            log.error("Call qwen failed, model={}", model, e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "调用大模型失败");
        } catch (Exception e) {
            log.error("Unexpected error when calling qwen, model={}", model, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "调用大模型失败");
        }
    }
}
