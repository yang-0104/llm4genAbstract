package com.yupi.springbootinit.config;


import com.yupi.springbootinit.controller.ChatController;
import com.yupi.springbootinit.manager.QwenAI;
import dev.langchain4j.community.model.dashscope.QwenChatModel;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.structured.Description;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

// 配置类，用于定义Spring容器中的Bean
@Configuration
public class LlmConfig {

    public static final String format ="{\n" +
            "            \"genText\": \"### 摘要\n" +
            "本毕业设计聚焦“基于大模型的文档摘要生成系统的设计与实现”，旨在借助预训练大模型解决海量文档关键信息提取难题。随着信息技术发展，文档数量剧增，快速准确生成摘要意义重大。该系统具备单篇和多篇文档摘要生成、用户反馈优化、用户管理等功能，可应用于学术研究、新闻聚合等多领域。研究过程中，先调研大模型和摘要自动生成现状，选择合适技术与模型；接着开展需求分析与系统设计；随后配置环境、建立数据库、编码实现并整合模块；最后进行测试与优化。系统开发依软件工程思想，确保结构合理、功能完善、扩展性强。通过15周的工作推进，完成系统设计实现及论文撰写，为文档摘要生成提供高效解决方案。\n" +
            "\n" +
            "### 关键词\n" +
            "大模型；文档摘要生成；系统设计；软件工程\",\n" +
            "            \"genCode\": \"{\n" +
            "  \"id\": \"Modeling Methods\",\n" +
            "  \"children\": [\n" +
            "    {\n" +
            "      \"id\": \"Classification\",\n" +
            "      \"children\": [\n" +
            "        {\n" +
            "          \"id\": \"Logistic regression\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Linear discriminant analysis\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Rules\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Decision trees\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Naive Bayes\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"K nearest neighbor\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Probabilistic neural network\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Support vector machine\"\n" +
            "        }\n" +
            "      ]\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"Consensus\",\n" +
            "      \"children\": [\n" +
            "        {\n" +
            "          \"id\": \"Models diversity\",\n" +
            "          \"children\": [\n" +
            "            {\n" +
            "              \"id\": \"Different initializations\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"Different parameter choices\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"Different architectures\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"Different modeling methods\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"Different training sets\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"Different feature sets\"\n" +
            "            }\n" +
            "          ]\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Methods\",\n" +
            "          \"children\": [\n" +
            "            {\n" +
            "              \"id\": \"Classifier selection\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"Classifier fusion\"\n" +
            "            }\n" +
            "          ]\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Common\",\n" +
            "          \"children\": [\n" +
            "            {\n" +
            "              \"id\": \"Bagging\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"Boosting\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"id\": \"AdaBoost\"\n" +
            "            }\n" +
            "          ]\n" +
            "        }\n" +
            "      ]\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"Regression\",\n" +
            "      \"children\": [\n" +
            "        {\n" +
            "          \"id\": \"Multiple linear regression\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Partial least squares\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Multi-layer feedforward neural network\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"General regression neural network\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"id\": \"Support vector regression\"\n" +
            "        }\n" +
            "      ]\n" +
            "    }\n" +
            "  ]\n" +
            "}\",\n" +
            "            \"genOutline\": \"## 1. Abstract\n" +
            "- 提出自然语言理解任务面临的标注数据稀缺问题\n" +
            "- 提出两阶段解决方案：无监督预训练 + 有监督微调\n" +
            "- 在12个任务中9个达到SOTA，显著提升效果（如Story Cloze +8.9%）\n" +
            "\n" +
            "## 2. Introduction\n" +
            "### 2.1 研究背景\n" +
            "- NLP对监督学习的依赖问题\n" +
            "- 预训练词嵌入的成功经验\n" +
            "- 现有方法的两个主要挑战：\n" +
            "  - 优化目标选择困难\n" +
            "  - 表示迁移方法不统一\n" +
            "\n" +
            "### 2.2 本文贡献\n" +
            "- 提出通用两阶段框架：\n" +
            "  1. 无监督语言模型预训练\n" +
            "  2. 最小化架构修改的任务适配微调\n" +
            "- 采用Transformer架构处理长期依赖\n" +
            "- 在多种任务上验证有效性\n" +
            "\n" +
            "## 3. Related Work\n" +
            "### 3.1 NLP半监督学习\n" +
            "- 词/短语级统计特征\n" +
            "- 词嵌入方法\n" +
            "- 短语/句子级表示学习\n" +
            "\n" +
            "### 3.2 无监督预训练\n" +
            "- 计算机视觉等领域的应用\n" +
            "- 语言模型预训练相关研究\n" +
            "- 与本文方法的差异（LSTM vs Transformer）\n" +
            "\n" +
            "### 3.3 辅助训练目标\n" +
            "- 多任务学习框架\n" +
            "- 语言模型作为辅助目标\n" +
            "\n" +
            "## 4. Framework\n" +
            "### 4.1 无监督预训练\n" +
            "- 语言模型目标函数（公式1）\n" +
            "- Transformer解码器架构（公式2）\n" +
            "  - 多头自注意力机制\n" +
            "  - 位置前馈网络\n" +
            "\n" +
            "### 4.2 有监督微调\n" +
            "- 任务适配方法（公式3）\n" +
            "- 辅助语言模型目标（公式5）\n" +
            "  - λ超参数控制权重\n" +
            "  - 仅需新增线性层参数\n" +
            "\n" +
            "### 4.3 任务特定输入转换\n" +
            "- 文本蕴含： premise$hypothesis\n" +
            "- 相似度任务：双向序列拼接\n" +
            "- QA任务：文档+问题+答案拼接\n" +
            "- 通用分隔符处理\n" +
            "\n" +
            "## 5. Experiments\n" +
            "### 5.1 实验设置\n" +
            "- 数据集：BooksCorpus（7,000+书籍）\n" +
            "- 模型配置：\n" +
            "  - 12层Transformer\n" +
            "  - 768隐藏层/12头注意力\n" +
            "  - 40K BPE词表\n" +
            "\n" +
            "### 5.2 监督微调结果\n" +
            "- \u200B**自然语言推理**：\n" +
            "  - MultiNLI +1.5%，SciTail +5%\n" +
            "- \u200B**问答与常识推理**：\n" +
            "  - Story Cloze +8.9%，RACE +5.7%\n" +
            "- \u200B**语义相似度**：\n" +
            "  - STS-B +1.0 point\n" +
            "- \u200B**文本分类**：\n" +
            "  - CoLA +10.4（语法判断）\n" +
            "  - GLUE基准72.8（原68.9）\n" +
            "\n" +
            "### 5.3 分析\n" +
            "- 迁移层数影响（图2）\n" +
            "- 零样本学习能力：\n" +
            "  - 语言模型直接解决下游任务\n" +
            "  - 展示预训练获得的语言知识\n" +
            "- 消融实验：\n" +
            "  - 移除预训练：性能下降14.8%\n" +
            "  - LSTM替代：平均下降5.6分\n" +
            "  - 辅助目标的影响\n" +
            "\n" +
            "## 6. Conclusion\n" +
            "- 验证生成式预训练的有效性\n" +
            "- 证明Transformer架构优势\n" +
            "- 开辟无监督学习新研究方向\n" +
            "- 未来方向：多领域应用、改进预训练方法\",\n" +
            "        }";


    public static class Person {
        @Description("first name of a person") // you can add an optional description to help an LLM have a better understanding
        String firstName;
        String lastName;
        LocalDate birthDate;
    }

    public interface Assistant {

        @SystemMessage("You are a good friend of mine. Answer using slang.")
        String chat(String userMessage);

        @UserMessage("Generate an outline for the article on the following topic: {{it}}")
        Result<List<String>> generateOutlineFor(String topic);

        @UserMessage("        Extract person information from the text below.\n" +
                "        Return data in EXACTLY this format:\n" +
                "        {\n" +
                "            \"firstName\": \"[first name]\",\n" +
                "            \"lastName\": \"[last name]\",\n" +
                "            \"birthDate\": \"[date in yyyy-MM-dd]\",\n" +
                "        }\n" +
                "        \n" +
                "        Text: {{it}}")
        Person extractPersonFrom(String text);


        @SystemMessage("你是一位资深学者,请回答关于知识库里文章的问题")
        ChatController.AbstractResult generateSingleAbstract(List<ChatMessage> messages);


    }

//    @Bean
//    public ChatLanguageModel model() {
//        return QwenChatModel.builder()
//                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
//                .modelName("deepseek-v3")
//                .build();
//    }

//    @Bean
//    public ContentRetriever contentRetriever() {
//        return EmbeddingStoreContentRetriever.builder()
//                .embeddingStore(embeddingStore())
//                .embeddingModel(embeddingModel())
//                .maxResults(5)
//                .minScore(0.75)
//                .build();
//    }

//    @Bean
//    public Assistant assistant(ChatLanguageModel model) {
//        return AiServices.builder(LlmConfig.Assistant.class)
//                .chatLanguageModel(model)
//                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
//                .contentRetriever(contentRetriever())
//                .build();
//
//    }


    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(){
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    public EmbeddingModel embeddingModel(){
        return QwenAI.getModel("text-embedding-v2");
    }

}
