package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.yupi.springbootinit.manager.QwenAI;
import com.yupi.springbootinit.model.entity.AdjustForAbstract;
import com.yupi.springbootinit.model.entity.ResultForSingleFile;
import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ChatPromptFactory {

    private static final String SUMMARY_SYSTEM_PROMPT =
            "假设你是一位资深学者，你的任务是为一篇给定的文章生成精炼且信息丰富的摘要、显示文章框架和思路的思维导图和文章的大纲三部分";

    private static final String TEXT_SUMMARY_SYSTEM_PROMPT =
            "假设你是一位资深学者，你的任务是为一篇给定的文章生成精炼且信息丰富的摘要和显示文章框架和思路的思维导图";

    private static final String AI_READ_SYSTEM_PROMPT =
            "假设你是一位资深学者，你的任务是认真分析这个文件，为我解答后续关于该文章的一系列问题";

    private static final String ANALYSIS_SYSTEM_PROMPT =
            "假如你是一名多文档分析师，如果用户想同时快速浏览上传的多篇文档的主要内容，而不是一篇一篇地看，请你根据下面上传的的多篇文档的内容，有针对性地给出可分析的维度框架，即可以从哪些方面对多文档内容进行概要，请注意，你仅需要给出可以分析的方面或角度，而不是具体的分析内容分析";

    private static final String ANALYSIS_ITEMS_USER_PROMPT =
            "请你根据下面上传的的多篇文档的内容，有针对性地给出可分析的维度框架，即可以从哪些方面对多文档内容进行概要，请注意，你仅需要给出可以分析的方面或角度，而不是具体的分析内容,以json字符串的形式给出";

    private static final String ANALYSIS_ITEMS_REQUIREMENT =
            "请参考下面的回答样例1,不要回复除json字符串以外的其他内容。回答样例1：";

    private static final String ADJUSTMENT_REQUIREMENT =
            "仍然给出，摘要、代码、大纲三部分，注意：摘要、代码、大纲三部分用@@@@@@分隔,注意只是参考下面的格式，而不参考内容:";

    private static final String SAMPLE_ANALYSIS_ITEMS = "{\n" +
            "  \"sections\": [\n" +
            "    {\n" +
            "      \"title\": \"研究主题和方向\",\n" +
            "      \"description\": \"文档涵盖了机器学习、自然语言处理（NLP）、深度学习模型及其优化方法等。例如，有文章讨论了过参数化神经网络的学习、低秩矩阵近似、生成对抗性再编程（WARP）、以及大型语言模型（LLM）在无监督多任务学习中的应用。\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"title\": \"关键技术与算法\",\n" +
            "      \"description\": \"提到了多种技术如随机梯度下降（SGD）、交替最小化、Adam优化器、Layer Normalization、Transformer架构、注意力机制（Attention Mechanism）、强化学习（Reinforcement Learning）、基于规则的奖励系统、知识蒸馏、Prefix-Tuning等。\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"title\": \"实验设置与结果\",\n" +
            "      \"description\": \"多个实验展示了不同模型和技术在特定任务上的表现，比如在GLUE基准上的性能改进、在语义文本相似性任务（STS）、问答系统（QA）、抽象摘要（abstractive summarization）等方面的应用效果。\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"title\": \"数据集和评估指标\",\n" +
            "      \"description\": \"文档中提到了使用不同的数据集如MNLI、SQuAD、WikiSQL、SAMSum等，并采用了准确率、BLEU分数、pass@k评价标准等多种评估指标来衡量模型的表现。\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"title\": \"应用场景\",\n" +
            "      \"description\": \"描述了这些技术和模型如何被应用于实际问题解决中，如对话摘要、结构化数据记录到文本的生成（DART）、从RDF数据生成文本、代码生成和数学问题解答等。\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"title\": \"创新点与挑战\",\n" +
            "      \"description\": \"各文献强调了自己的创新之处，例如提出新的训练策略或模型架构，同时也指出了当前工作面临的挑战，如处理高维度输出目标时的低秩矩阵因子分解问题、模型推理能力的提升以及避免重复计算等问题。\"\n" +
            "    }\n" +
            "  ]\n" +
            "}";

    private static final String SAMPLE_ANALYSIS_REPORT = "------\n" +
            "\n" +
            "### **1. 学术表现与能力对比**\n" +
            "\n" +
            "| 推荐人         | 课程/项目  | 成绩/表现                                       | 创新思维体现                                    |\n" +
            "| -------------- | ---------- | ----------------------------------------------- | ----------------------------------------------- |\n" +
            "| **Shi Shuo**   | 嵌入式系统 | 课程成绩95分，掌握STM32、MCU架构等复杂知识      | 提出创新解决方案优化实验项目                    |\n" +
            "| **Xu Zhihong** | 编译原理   | 最高等级（A），深入理解语义分析、错误处理等难点 | 探索编译器与AI语言模型结合（如NLP增强错误诊断） |\n" +
            "| **Liu Jing**   | 大数据分析 | 编程能力突出，熟练使用Python和大数据分析工具    | 未明确提及，但强调抗压能力和复杂问题解决能力    |\n" +
            "\n" +
            "**关键结论**：\n" +
            "\n" +
            "- **Xu Zhihong**的推荐信突出理论深度与前沿交叉创新，**Shi Shuo**强调实践应用创新，**Liu Jing**侧重编程与抗压能力。\n" +
            "\n" +
            "------\n" +
            "\n" +
            "### **2. 技术领域与研究兴趣对比**\n" +
            "\n" +
            "| 推荐人         | 技术领域             | 研究方向/兴趣                                                | 技术工具掌握情况                         |\n" +
            "| -------------- | -------------------- | ------------------------------------------------------------ | ---------------------------------------- |\n" +
            "| **Shi Shuo**   | 嵌入式系统、机器视觉 | 基于机器视觉的零件尺寸测量系统                               | Linux, Python, Raspberry Pi, STM32       |\n" +
            "| **Xu Zhihong** | 编译器、AI语言模型   | 编译器优化（如语义分析）、AI与编译技术结合（NLP增强代码生成） | 编译器设计、自然语言处理模型             |\n" +
            "| **Liu Jing**   | 大数据分析           | 复杂数据处理与分析                                           | Python, 大数据分析工具（如Pandas/Spark） |\n" +
            "\n" +
            "**关键结论**：\n" +
            "\n" +
            "- **Xu Zhihong**关注**AI与系统软件交叉领域**，**Shi Shuo**聚焦**硬件-软件协同开发**，**Liu Jing**偏向**数据驱动型技术**。\n" +
            "\n" +
            "------\n" +
            "\n" +
            "### **3. 实验与实践成果对比**\n" +
            "\n" +
            "| 推荐人         | 项目/竞赛经历            | 成果亮点                                         | 团队协作与领导力                             |\n" +
            "| -------------- | ------------------------ | ------------------------------------------------ | -------------------------------------------- |\n" +
            "| **Shi Shuo**   | 校内机器视觉项目         | 独立开发Raspberry Pi控制系统，实现设备通信与集成 | 主动协调团队成员，优化系统整合               |\n" +
            "| **Xu Zhihong** | 编译器模块实现           | 设计高鲁棒性编译器模块（如错误处理机制）         | 未明确提及，但多次参与团队建模竞赛并担任队长 |\n" +
            "| **Liu Jing**   | 数学建模竞赛、大数据项目 | 在紧迫时间内高质量完成项目                       | 多次担任团队领导，沟通能力突出               |\n" +
            "\n" +
            "**关键结论**：\n" +
            "\n" +
            "- **Shi Shuo**和**Liu Jing**突出**实际项目落地能力**，**Xu Zhihong**的成果更偏向**理论验证型**。";

    private static final String CHUNK_SUMMARY_SCHEMA = "{\"shortSummary\":\"...\",\"keywords\":[\"...\"],\"entities\":[\"...\"],\"facts\":[\"...\"],\"sourceReference\":{\"section\":\"...\",\"pageNo\":1,\"startOffset\":0,\"endOffset\":120,\"chunkIndex\":0}}";

    private static final String SECTION_SUMMARY_SCHEMA = "{\"sectionSummary\":\"...\",\"sectionOutline\":[\"...\"],\"sectionKeywords\":[\"...\"],\"sectionEntities\":[\"...\"]}";

    private static final String DOCUMENT_MEMORY_SCHEMA = "{\"shortSummary\":\"...\",\"longSummary\":\"...\",\"globalOutline\":[\"...\"],\"themes\":[\"...\"],\"entityCards\":[{\"name\":\"...\",\"type\":\"...\",\"summary\":\"...\"}],\"timeline\":[{\"time\":\"...\",\"event\":\"...\"}],\"relationGraph\":[{\"source\":\"...\",\"target\":\"...\",\"relation\":\"...\"}]}";

    private static final String MARKDOWN_SCHEMA = "{\"markdown\":\"...\"}";

    private static final String MINDMAP_SCHEMA = "{\"id\":\"文档标题\",\"children\":[{\"id\":\"一级主题\",\"children\":[{\"id\":\"要点\"}]}]}";

    private static final String DIMENSION_SCHEMA = "{\"dimensions\":[{\"id\":\"theme\",\"title\":\"研究主题与目标\",\"description\":\"比较主题、目标与问题定义\"}]}";

    private static final String READING_QA_SCHEMA = "{\"answer\":\"...\",\"citations\":[{\"chunkId\":1,\"quote\":\"...\",\"reason\":\"...\"}]}";

    private static final String PASSAGE_EXPLANATION_SCHEMA = "{\"explanation\":\"...\",\"citations\":[{\"chunkId\":1,\"quote\":\"...\",\"reason\":\"...\"}]}";

    public List<Message> buildFileSummaryMessages(String title, String fileContent, Integer wordCount) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM, SUMMARY_SYSTEM_PROMPT));
        messages.add(QwenAI.createMessage(Role.USER, fileContent));
        messages.add(QwenAI.createMessage(Role.ASSISTANT, buildSummaryRequirement(title, wordCount)));
        return messages;
    }

    public List<Message> buildTextSummaryMessages(String title, String content, Integer wordCount) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM, TEXT_SUMMARY_SYSTEM_PROMPT));
        messages.add(QwenAI.createMessage(Role.USER, content));
        messages.add(QwenAI.createMessage(Role.ASSISTANT, buildSummaryRequirement(title, wordCount)));
        return messages;
    }

    public List<Message> buildAiReadMessages(String fileContent) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM, AI_READ_SYSTEM_PROMPT));
        messages.add(QwenAI.createMessage(Role.USER, fileContent));
        return messages;
    }

    public List<Message> buildAnalysisItemMessages(List<String> fileContents) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM, ANALYSIS_SYSTEM_PROMPT));
        messages.add(QwenAI.createMessage(Role.USER, ANALYSIS_ITEMS_USER_PROMPT));
        messages.add(QwenAI.createMessage(Role.USER, ANALYSIS_ITEMS_REQUIREMENT + SAMPLE_ANALYSIS_ITEMS));
        for (String fileContent : fileContents) {
            messages.add(QwenAI.createMessage(Role.USER, fileContent));
        }
        return messages;
    }

    public void appendAnalysisPrompt(List<Message> messages, List<GenAbstractForMultiFileItemVO> items) {
        StringBuilder analysisItems = new StringBuilder();
        for (GenAbstractForMultiFileItemVO item : items) {
            analysisItems.append(StringUtils.defaultString(item.getTitle()))
                    .append(":")
                    .append(StringUtils.defaultString(item.getDescription()))
                    .append("\n");
        }
        messages.add(QwenAI.createMessage(Role.USER, "请修改你的回答模式，回答格式请参考下面的样例2。回答样例2：" + SAMPLE_ANALYSIS_REPORT));
        messages.add(QwenAI.createMessage(Role.USER, "请基于下面的我选择的几个方面对这些上传的文档内容进行对比分析，以Markdown代码给出，回答格式请参考下面的样例2。选择的几个方面：" + analysisItems));
        messages.add(QwenAI.createMessage(Role.USER, "请严格按照回答样例2的格式要求，使用Markdown代码块形式输出，禁止使用JSON格式。回答样例2：" + SAMPLE_ANALYSIS_REPORT));
    }

    public void appendSummaryAssistantReply(List<Message> messages, ResultForSingleFile result) {
        messages.add(QwenAI.createMessage(Role.ASSISTANT, buildSummaryResponse(result)));
    }

    public void replayAdjustments(List<Message> messages, List<AdjustForAbstract> adjustments, List<ResultForSingleFile> results) {
        for (int i = 0; i < adjustments.size(); i++) {
            AdjustForAbstract adjustment = adjustments.get(i);
            ResultForSingleFile result = results.get(i);
            messages.add(QwenAI.createMessage(Role.USER, adjustment.getPrompt()));
            messages.add(QwenAI.createMessage(Role.USER, buildAdjustmentRequirement()));
            if (result != null) {
                messages.add(QwenAI.createMessage(Role.ASSISTANT, buildSummaryResponse(result)));
            }
        }
    }

    public String buildAdjustmentRequirement() {
        return ADJUSTMENT_REQUIREMENT + QwenAI.format;
    }

    public List<Message> buildChunkSummaryMessages(String title,
                                                   String sectionHeading,
                                                   String chunkText,
                                                   Integer chunkIndex,
                                                   Integer pageNo,
                                                   Integer startOffset,
                                                   Integer endOffset) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名长文档分析助手。请只输出合法 JSON，用于后续程序聚合，不要输出解释。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n章节：" + StringUtils.defaultIfBlank(sectionHeading, "正文") +
                        "\nchunkIndex：" + chunkIndex +
                        "\npageNo：" + pageNo +
                        "\nstartOffset：" + startOffset +
                        "\nendOffset：" + endOffset +
                        "\n请总结下面这个文档片段，提炼关键事实、关键词、实体，并保留来源位置信息。\n片段内容：\n" + chunkText +
                        "\n输出 schema：" + CHUNK_SUMMARY_SCHEMA));
        return messages;
    }

    public List<Message> buildSectionSummaryMessages(String title,
                                                     String sectionHeading,
                                                     String chunkSummariesJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名长文档结构分析助手。请根据多个 chunk 摘要聚合出章节摘要，只能输出 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n章节标题：" + StringUtils.defaultIfBlank(sectionHeading, "正文") +
                        "\n下面是该章节下多个 chunk 的结构化摘要 JSON，请聚合成章节摘要、章节大纲、章节关键词与实体。\nchunkSummaries=" + chunkSummariesJson +
                        "\n输出 schema：" + SECTION_SUMMARY_SCHEMA));
        return messages;
    }

    public List<Message> buildDocumentMemoryMessages(String title, String sectionSummariesJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名长文档理解助手。请根据章节摘要构建文档级 memory，只能输出 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n下面是各章节结构化摘要 JSON，请生成文档级 short_summary、long_summary、global_outline、themes、entity_cards、timeline、relation_graph。\nsectionSummaries=" + sectionSummariesJson +
                        "\n输出 schema：" + DOCUMENT_MEMORY_SCHEMA));
        return messages;
    }

    public List<Message> buildDocumentAbstractMessages(String title, String memoryJson, Integer wordCount) {
        int safeWordCount = wordCount == null || wordCount <= 0 ? 300 : wordCount;
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名摘要写作助手。基于文档 memory 生成面向用户展示的 Markdown 摘要，只能输出 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n目标摘要字数：" + safeWordCount +
                        "\n请根据下面的 document memory 生成中文 Markdown 摘要，要求包含标题、摘要、关键词三个部分。\ndocumentMemory=" + memoryJson +
                        "\n输出 schema：" + MARKDOWN_SCHEMA));
        return messages;
    }

    public List<Message> buildOutlineMessages(String title, String memoryJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名文档大纲生成助手。请根据 document memory 生成 Markdown 大纲，只能输出 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n请根据下面的 document memory 输出 Markdown 大纲。\ndocumentMemory=" + memoryJson +
                        "\n输出 schema：" + MARKDOWN_SCHEMA));
        return messages;
    }

    public List<Message> buildMindMapMessages(String title, String memoryJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名思维导图生成助手。请输出给前端直接 JSON.parse 使用的树形 JSON，不要输出代码块。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n请根据下面的 document memory 生成中文思维导图树形数据，字段只允许 id 和 children。\ndocumentMemory=" + memoryJson +
                        "\n输出 schema：" + MINDMAP_SCHEMA));
        return messages;
    }

    public List<Message> buildSummaryRewriteMessages(String title,
                                                     String memoryJson,
                                                     String currentSummary,
                                                     String currentOutline,
                                                     String currentMindMap,
                                                     String instruction) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名摘要改写助手。请基于已有摘要和文档 memory 做重写，不要重新阅读全文。只输出合法 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n用户改写要求：" + instruction +
                        "\n现有摘要：" + currentSummary +
                        "\n现有大纲：" + currentOutline +
                        "\n现有思维导图：" + currentMindMap +
                        "\n文档 memory：" + memoryJson +
                        "\n请输出新的摘要、Markdown 大纲和思维导图树形数据，schema={\"summary\":" + MARKDOWN_SCHEMA + ",\"outline\":" + MARKDOWN_SCHEMA + ",\"mindmap\":" + MINDMAP_SCHEMA + "}"));
        return messages;
    }

    public List<Message> buildDimensionProposalMessages(List<String> documentProfilesJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名多文档分析助手。输入是多篇文档的结构化 profile，请输出推荐分析维度 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "下面是多篇文档的 profile JSON，请给出适合横向比较的维度。\ndocumentProfiles=" + documentProfilesJson +
                        "\n输出 schema：" + DIMENSION_SCHEMA));
        return messages;
    }

    public List<Message> buildDimensionComparisonMessages(List<String> documentProfilesJson, List<GenAbstractForMultiFileItemVO> items) {
        StringBuilder selected = new StringBuilder();
        for (GenAbstractForMultiFileItemVO item : items) {
            selected.append("- ").append(StringUtils.defaultString(item.getTitle()))
                    .append("：").append(StringUtils.defaultString(item.getDescription()))
                    .append("\n");
        }
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名多文档比较报告生成助手。输入是多个文档 profile，请先分析相同点、差异点、冲突点，再输出 Markdown 报告。只输出 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "多文档 profile JSON=" + documentProfilesJson +
                        "\n用户选择的比较维度：\n" + selected +
                        "\n请生成 overview、perDimensionSections、similarities、differences、conflicts、conclusion 和 finalMarkdown。" +
                        "schema={\"overview\":\"...\",\"perDimensionSections\":[{\"dimensionId\":\"...\",\"title\":\"...\",\"content\":\"...\"}],\"similarities\":[\"...\"],\"differences\":[\"...\"],\"conflicts\":[\"...\"],\"conclusion\":\"...\",\"finalMarkdown\":\"...\"}"));
        return messages;
    }

    public List<Message> buildReadingQaMessages(String title,
                                                String question,
                                                String memoryJson,
                                                String sectionSummariesJson,
                                                String retrievedChunksJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名带引用的阅读问答助手。请只基于给定检索结果回答，并输出 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n问题：" + question +
                        "\ndocumentMemory=" + memoryJson +
                        "\nsectionSummaries=" + sectionSummariesJson +
                        "\nretrievedChunks=" + retrievedChunksJson +
                        "\n输出 schema：" + READING_QA_SCHEMA));
        return messages;
    }

    public List<Message> buildPassageExplanationMessages(String title,
                                                         String passage,
                                                         String memoryJson,
                                                         String sectionSummariesJson,
                                                         String retrievedChunksJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(QwenAI.createMessage(Role.SYSTEM,
                "你是一名学术阅读解释助手。请结合局部段落、相邻上下文和文档 memory 做解释，只输出 JSON。"));
        messages.add(QwenAI.createMessage(Role.USER,
                "文档标题：" + StringUtils.defaultIfBlank(title, "未命名文档") +
                        "\n待解释段落：" + passage +
                        "\ndocumentMemory=" + memoryJson +
                        "\nsectionSummaries=" + sectionSummariesJson +
                        "\nretrievedChunks=" + retrievedChunksJson +
                        "\n输出 schema：" + PASSAGE_EXPLANATION_SCHEMA));
        return messages;
    }

    public String getChunkSummarySchema() {
        return CHUNK_SUMMARY_SCHEMA;
    }

    public String getSectionSummarySchema() {
        return SECTION_SUMMARY_SCHEMA;
    }

    public String getDocumentMemorySchema() {
        return DOCUMENT_MEMORY_SCHEMA;
    }

    public String getMarkdownSchema() {
        return MARKDOWN_SCHEMA;
    }

    public String getMindmapSchema() {
        return MINDMAP_SCHEMA;
    }

    public String getDimensionSchema() {
        return DIMENSION_SCHEMA;
    }

    public String getReadingQaSchema() {
        return READING_QA_SCHEMA;
    }

    public String getPassageExplanationSchema() {
        return PASSAGE_EXPLANATION_SCHEMA;
    }

    private String buildSummaryRequirement(String title, Integer wordCount) {
        String safeTitle = StringUtils.defaultIfBlank(title, "未命名文档");
        int safeWordCount = wordCount == null || wordCount <= 0 ? 300 : wordCount;
        return "1.请先给出" + safeTitle + "这个文件的摘要,保留关键信息和主旨要点，字数保持在" + safeWordCount + "字,以Markdown的格式给出，" +
                "并按照以下指定格式(包括标题、摘要、关键词这三部分)生成内容；2.再给出基于前端 ant design charts的代码，合理地将文章以中文的思维导图的形式显示出来，不要生成任何多余的内容，比如注释" +
                "3.生成该文件的大纲，以Markdown格式给出。摘要、代码、大纲三部分用@@@@@@分隔,注意只是参考下面的格式，而不参考内容:" + QwenAI.format + ".";
    }

    private String buildSummaryResponse(ResultForSingleFile result) {
        return StringUtils.defaultString(result.getAbstractContent()) +
                "@@@@@@" +
                StringUtils.defaultString(result.getMindMap()) +
                "@@@@@@" +
                StringUtils.defaultString(result.getOutline());
    }
}
