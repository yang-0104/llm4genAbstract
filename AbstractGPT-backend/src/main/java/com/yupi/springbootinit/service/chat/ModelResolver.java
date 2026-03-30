package com.yupi.springbootinit.service.chat;

import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.config.AppAiProperties;
import com.yupi.springbootinit.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class ModelResolver {

    @Resource
    private AppAiProperties appAiProperties;

    public String resolveSummaryModel(String requestedModel, boolean deepSearch) {
        String candidate = StringUtils.isNotBlank(requestedModel)
                ? requestedModel
                : appAiProperties.getDefaultSummaryModel();
        return resolveDeepseekAlias(candidate, deepSearch);
    }

    public String resolveChatModel(String requestedModel) {
        String candidate = StringUtils.isNotBlank(requestedModel)
                ? requestedModel
                : appAiProperties.getDefaultChatModel();
        return requireModel(candidate);
    }

    public String resolveAnalysisModel(String requestedModel) {
        String candidate = StringUtils.isNotBlank(requestedModel)
                ? requestedModel
                : appAiProperties.getDefaultAnalysisModel();
        return requireModel(candidate);
    }

    private String resolveDeepseekAlias(String model, boolean deepSearch) {
        String candidate = requireModel(model);
        if ("Deepseek".equalsIgnoreCase(candidate)) {
            return deepSearch ? "deepseek-r1" : "deepseek-v3";
        }
        return candidate;
    }

    private String requireModel(String model) {
        if (StringUtils.isBlank(model)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "模型不能为空");
        }
        return model;
    }
}
