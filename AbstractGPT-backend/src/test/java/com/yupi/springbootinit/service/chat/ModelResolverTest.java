package com.yupi.springbootinit.service.chat;

import com.yupi.springbootinit.config.AppAiProperties;
import com.yupi.springbootinit.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelResolverTest {

    private final ModelResolver modelResolver = new ModelResolver();
    private final AppAiProperties appAiProperties = new AppAiProperties();

    @BeforeEach
    void setUp() {
        appAiProperties.setDefaultSummaryModel("Deepseek");
        appAiProperties.setDefaultChatModel("qwen-long");
        appAiProperties.setDefaultAnalysisModel("qwen-turbo");
        ReflectionTestUtils.setField(modelResolver, "appAiProperties", appAiProperties);
    }

    @Test
    void resolveSummaryModelShouldMapDeepseekAliasToV3() {
        String model = modelResolver.resolveSummaryModel("Deepseek", false);

        assertEquals("deepseek-v3", model);
    }

    @Test
    void resolveSummaryModelShouldMapDeepseekAliasToR1WhenDeepSearchEnabled() {
        String model = modelResolver.resolveSummaryModel("Deepseek", true);

        assertEquals("deepseek-r1", model);
    }

    @Test
    void resolveSummaryModelShouldUseConfiguredDefaultWhenRequestMissing() {
        String model = modelResolver.resolveSummaryModel(null, true);

        assertEquals("deepseek-r1", model);
    }

    @Test
    void resolveChatModelShouldUseConfiguredDefault() {
        String model = modelResolver.resolveChatModel(null);

        assertEquals("qwen-long", model);
    }

    @Test
    void resolveAnalysisModelShouldRejectBlankModel() {
        appAiProperties.setDefaultAnalysisModel(" ");

        assertThrows(BusinessException.class, () -> modelResolver.resolveAnalysisModel(null));
    }
}
