package com.yupi.springbootinit.service.chat;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemVO;
import com.yupi.springbootinit.service.chat.model.StructuredSummaryResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SummaryResponseParser {

    private static final String SUMMARY_DELIMITER = "@@@@@@";

    public StructuredSummaryResult parseSummary(String response) {
        String[] parts = splitAndValidate(response, 3, "摘要生成结果格式错误");
        return new StructuredSummaryResult(parts[0], parts[1], parts[2]);
    }

    public String[] splitAndValidate(String response, int expectedParts, String errorMessage) {
        if (StringUtils.isBlank(response)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, errorMessage);
        }
        String[] splits = response.split(SUMMARY_DELIMITER);
        if (splits.length < expectedParts) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, errorMessage);
        }
        for (int i = 0; i < expectedParts; i++) {
            splits[i] = StringUtils.trimToEmpty(splits[i]);
        }
        return splits;
    }

    public List<GenAbstractForMultiFileItemVO> parseAnalysisItems(String response) {
        try {
            JSONObject jsonObject = JSONUtil.parseObj(stripJsonFence(response));
            JSONArray sectionsArray = jsonObject.getJSONArray("sections");
            return JSONUtil.toList(sectionsArray, GenAbstractForMultiFileItemVO.class);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "解析多文档分析项失败");
        }
    }

    private String stripJsonFence(String response) {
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
