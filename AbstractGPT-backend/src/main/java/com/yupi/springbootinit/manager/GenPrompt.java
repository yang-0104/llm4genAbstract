package com.yupi.springbootinit.manager;

import com.aliyun.bailian20231229.Client;
import com.aliyun.bailian20231229.models.GetPromptTemplateResponse;
import com.aliyun.bailian20231229.models.GetPromptTemplateResponseBody;
import com.aliyun.teaopenapi.models.Config;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/*
*调用阿里百炼预制prompt提示词
 */

@Service
public class GenPrompt {
    static String accessKeyId = "******";
    static String accessKeySecret = "******";
    static String wotkspaceId = "llm-gged5ely9bddw55o";
    static String promptTemplateId = "2fa25812b2d24717a8fe65d075e7d4ea";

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
            // 模板Id
            System.out.println(body.getPromptTemplateId());
            // 模板内容
            System.out.println(content);
        }
    }
}
