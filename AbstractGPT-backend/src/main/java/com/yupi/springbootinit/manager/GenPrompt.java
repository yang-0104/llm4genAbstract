package com.yupi.springbootinit.manager;

import com.aliyun.bailian20231229.Client;
import com.aliyun.bailian20231229.models.GetPromptTemplateResponse;
import com.aliyun.bailian20231229.models.GetPromptTemplateResponseBody;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/*
*调用阿里百炼预制prompt提示词
 */

@Service
@Slf4j
public class GenPrompt {
    static String accessKeyId = System.getenv("BAILIAN_ACCESS_KEY_ID");
    static String accessKeySecret = System.getenv("BAILIAN_ACCESS_KEY_SECRET");
    static String wotkspaceId = System.getenv("BAILIAN_WORKSPACE_ID");
    static String promptTemplateId = System.getenv("BAILIAN_PROMPT_TEMPLATE_ID");

    Config config = new Config().setAccessKeyId(accessKeyId).setAccessKeySecret(accessKeySecret).setEndpoint(
            "bailian.cn-beijing.aliyuncs.com");

    com.aliyun.bailian20231229.Client client = new Client(config);

    public GenPrompt() throws Exception {
    }

    public static void main4(String[] args) throws Exception {
        GenPrompt prompt = new GenPrompt();
        Map<String, String> varsMap = new HashMap<>();
        varsMap.put("content", "******");
        GetPromptTemplateResponse response = prompt.client.getPromptTemplate(wotkspaceId,
                promptTemplateId);
        if (response.getStatusCode() == 200) {
            GetPromptTemplateResponseBody body = response.getBody();
            String content = body.getContent();
            for (Map.Entry<String, String> entry : varsMap.entrySet()) {
                content = content.replace(" + entry.getKey() + ", entry.getValue());
            }
            log.info("Loaded Bailian prompt template: {}", body.getPromptTemplateId());
            log.debug("Resolved Bailian prompt template content: {}", content);
        }
    }
}
