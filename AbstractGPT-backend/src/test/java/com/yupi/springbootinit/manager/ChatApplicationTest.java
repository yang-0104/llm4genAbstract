package com.yupi.springbootinit.manager;





import com.yupi.springbootinit.config.LlmConfig;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;

import dev.langchain4j.model.output.FinishReason;
import dev.langchain4j.model.output.TokenUsage;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import io.swagger.models.auth.In;
import org.apache.lucene.search.similarities.Independence;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest
public class ChatApplicationTest {

    @Resource
    ChatLanguageModel model;

    @Resource
    LlmConfig.Assistant assistant;

//    ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
//            .embeddingStore(embeddingStore)
//            .embeddingModel(embeddingModel)
//            .maxResults(5)
//            .minScore(0.75)
//            .build();

//    LlmConfig.Assistant assistant = AiServices.builder(LlmConfig.Assistant.class)
//            .chatLanguageModel(model)
//            .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
////            .contentRetriever(contentRetriever)
//            .build();



    @Test
    public void testChat(){
//        String generate = chatLanguageModel.chat("你好");
//        System.out.println(generate);

//        String answer = assistant.chat("Hello");
//        System.out.println(answer); // Hello, how can I help you?

//        Result<List<String>> result = assistant.generateOutlineFor("Java");
//        // 获取提纲内容
//        List<String> outline = result.content(); // 例如: ["1. Introduction", "2. Syntax", ...]
//
//        // 获取元数据
//        TokenUsage tokenUsage = result.tokenUsage();      // 本次调用消耗的 token 数
//        List<Content> sources = result.sources();        // 提纲生成依据的数据来源
//        FinishReason reason = result.finishReason();     // 调用结束原因（如 LENGTH）
//
//        System.out.println(outline);
//        System.out.println(tokenUsage);
//        System.out.println(sources);
//        System.out.println(reason);


        String text = "In 1968, amidst the fading echoes of Independence Day,\n" +
                "            a child named John arrived under the calm evening sky.\n" +
                "            This newborn, bearing the surname Doe, marked the start of a new journey.\n" +
                "            He was welcomed into the world at 345 Whispering Pines Avenue\n" +
                "            a quaint street nestled in the heart of Springfield\n" +
                "            an abode that echoed with the gentle hum of suburban dreams and aspirations.";

        LlmConfig.Person person = assistant.extractPersonFrom(text);

        System.out.println(person);

    }
}
