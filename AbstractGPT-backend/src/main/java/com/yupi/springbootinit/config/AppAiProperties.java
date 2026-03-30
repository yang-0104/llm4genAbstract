package com.yupi.springbootinit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.ai")
@Data
public class AppAiProperties {

    /**
     * 默认摘要模型
     */
    private String defaultSummaryModel = "qwen-long";

    /**
     * 默认聊天模型
     */
    private String defaultChatModel = "qwen-long";

    /**
     * 默认多文档分析模型
     */
    private String defaultAnalysisModel = "qwen-long";

    /**
     * 百炼实验 Agent 应用 id
     */
    private String experimentalAgentAppId;
}
