package com.yupi.springbootinit.controller;

import cn.hutool.core.io.resource.InputStreamResource;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.config.CosClientConfig;
import com.yupi.springbootinit.config.LlmConfig;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.exception.ThrowUtils;
import com.yupi.springbootinit.manager.CosManager;
import com.yupi.springbootinit.manager.QwenAI;
import com.yupi.springbootinit.model.dto.GenabstractForMultiFile.FileAnalysisRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromFileRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.entity.*;
import com.yupi.springbootinit.model.vo.*;
import com.yupi.springbootinit.service.*;
import com.yupi.springbootinit.utils.KimiUtils.java_sdk.MoonshotAiUtils;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.structured.Description;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static com.yupi.springbootinit.manager.QwenAI.createMessage;

@RestController
@RequestMapping("/chat")
@Slf4j
public class ChatController {

//    public static final String format ="## 任务书\n"+
//            "### 摘要\n" +
//                    "本毕业设计聚焦“基于大模型的文档摘要生成系统的设计与实现”，旨在借助预训练大模型解决海量文档关键信息提取难题。随着信息技术发展，文档数量剧增，快速准确生成摘要意义重大。该系统具备单篇和多篇文档摘要生成、用户反馈优化、用户管理等功能，可应用于学术研究、新闻聚合等多领域。研究过程中，先调研大模型和摘要自动生成现状，选择合适技术与模型；接着开展需求分析与系统设计；随后配置环境、建立数据库、编码实现并整合模块；最后进行测试与优化。系统开发依软件工程思想，确保结构合理、功能完善、扩展性强。通过15周的工作推进，完成系统设计实现及论文撰写，为文档摘要生成提供高效解决方案。\n" +
//                    "\n" +
//                    "### 关键词\n" +
//                    "大模型；文档摘要生成；系统设计；软件工程\n";


    public static final String format =
            "### 摘要\n" +
                    "本毕业设计聚焦“基于大模型的文档摘要生成系统的设计与实现”，旨在借助预训练大模型解决海量文档关键信息提取难题。随着信息技术发展，文档数量剧增，快速准确生成摘要意义重大。该系统具备单篇和多篇文档摘要生成、用户反馈优化、用户管理等功能，可应用于学术研究、新闻聚合等多领域。研究过程中，先调研大模型和摘要自动生成现状，选择合适技术与模型；接着开展需求分析与系统设计；随后配置环境、建立数据库、编码实现并整合模块；最后进行测试与优化。系统开发依软件工程思想，确保结构合理、功能完善、扩展性强。通过15周的工作推进，完成系统设计实现及论文撰写，为文档摘要生成提供高效解决方案。\n" +
                    "\n" +
                    "### 关键词\n" +
                    "大模型；文档摘要生成；系统设计；软件工程\n" +
                    "@@@@@@\n" +
                    "{\n" +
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
                    "}\n" + "@@@@@@\n" + "第一章 绪论\n" +
                    "1.1 研究背景与意义\n" +
                    "　- 信息过载与摘要需求\n" +
                    "　- 大模型在NLP领域的优势\n" +
                    "1.2 国内外研究现状\n" +
                    "　- 传统摘要生成技术（TextRank、BERT等）\n" +
                    "　- 大模型在摘要生成中的应用（文献[6][8][10]）\n" +
                    "1.3 研究目标与内容\n" +
                    "　- 系统（单文档/多文档摘要、用户反馈优化）\n" +
                    "1.4 论文结构安排\n" +
                    "\n" +
                    "\u200B第二章 相关技术与理论\n" +
                    "2.1 预训练大模型基础\n" +
                    "　- LLM原理（如GPT、T5等架构）\n" +
                    "　- 微调与Prompt工程（文献[11]）\n" +
                    "2.2 文本摘要生成方法\n" +
                    "　- 抽取式与生成式摘要对比（文献[1][5]）\n" +
                    "　- 多文档摘要关键技术（文献[4]）\n" +
                    "2.3 系统开发技术栈\n" +
                    "　- 后端：SpringBoot/MyBatis（文献[12][13]）\n" +
                    "　- 前端：Vue.js/交互设计\n" +
                    "　- 大模型API集成（如OpenAI、ChatGLM）\n" +
                    "\n" +
                    "\u200B第三章 系统需求分析\n" +
                    "3.1 功能性需求\n" +
                    "　- 用户管理（注册/登录/个性化设置）\n" +
                    "　- 文档处理（上传/格式转换/预处理）\n" +
                    "　- 摘要生成（单篇/多篇/优化反馈）\n" +
                    "3.2 非功能性需求\n" +
                    "　- 性能（响应速度、并发处理）\n" +
                    "　- 可扩展性（模型升级兼容）\n" +
                    "3.3 用例分析与流程图\n" +
                    "\n" +
                    "\u200B第四章 系统设计\n" +
                    "4.1 总体架构设计\n" +
                    "　- 分层架构（表现层/业务层/数据层）\n" +
                    "4.2 模块详细设计\n" +
                    "　- 文档预处理模块（噪声清洗/分词）\n" +
                    "　- 大模型交互模块（API封装/参数传递）\n" +
                    "　- 用户反馈优化模块（指令解析/迭代生成）\n" +
                    "4.3 数据库设计\n" +
                    "　- ER图与表结构（用户表/文档表/摘要记录表）\n" +
                    "\n" +
                    "\u200B第五章 系统实现与测试\n" +
                    "5.1 开发环境与工具\n" +
                    "　- 硬件配置、IDE、依赖库\n" +
                    "5.2 核心功能实现\n" +
                    "　- 大模型调用示例代码（Prompt设计）\n" +
                    "　- 多文档摘要合并算法\n" +
                    "5.3 系统测试\n" +
                    "　- 功能测试（用例覆盖）\n" +
                    "　- 性能测试（响应时间/负载能力）\n" +
                    "　- 摘要质量评估（ROUGE指标/用户调研）\n" +
                    "\n" +
                    "\u200B第六章 总结与展望\n" +
                    "6.1 研究成果总结\n" +
                    "　- 系统特色与创新点\n" +
                    "6.2 不足与改进方向\n" +
                    "　- 模型成本优化、多语言支持等\n" +
                    "\n" +
                    "\u200B参考文献\n" +
                    "按任务书所列文献规范排版（GB/T 7714）\n" +
                    "\u200B附录\n" +
                    "核心代码片段\n" +
                    "系统界面截图\n" +
                    "测试数据样本";

    public static final String sample = "{\n" +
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

    public static final String sample2 = "------\n" +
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

    @Resource
    private InputArticleTextService inputArticleTextService;

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private UserService userService;

    @Resource
    private CosManager cosManager;

    @Resource
    private AiReadRecordService aiReadRecordService;

    @Resource
    private GenabstractForSingleFileService genabstractForSingleFileService;

    @Resource
    private ResultForSingleFileService resultForSingleFileService;

    @Resource
    private AdjustForAbstractService adjustForAbstractService;

    @Resource
    private GenabstractForMultiFileService genabstractForMultiFileService;

    // 使用ConcurrentHashMap存储会话历史，key为sessionId
    private final ConcurrentHashMap<String, List<Message>> conversationHistory = new ConcurrentHashMap<>();

    private SseEmitter sseEmitter = new SseEmitter(Long.MAX_VALUE);

    private String generateSessionId() {
        return java.util.UUID.randomUUID().toString();
    }

    @Resource
    EmbeddingStore<TextSegment> embeddingStore;

    @Resource
    EmbeddingModel embeddingModel;

    public static class AbstractResult {
        @Description("文章的摘要") // you can add an optional description to help an LLM have a better understanding
        String genText;
        @Description("文章思维导图的代码")
        String genCode;
        @Description("文章大纲(Markdown格式)")
        String genOutline;
    }

    // 普通摘要分析(上传文件)
    @PostMapping("/start/fromFile")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromFile(@RequestPart("file") MultipartFile multipartFile, GenChartByAiFromFileRequest
            genChartByAiFromFileRequest, HttpServletRequest request, String sessionId) throws IOException {

        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = generateSessionId();
        }

        // 提取请求信息
        String title = multipartFile.getOriginalFilename();
        String mode = genChartByAiFromFileRequest.getMode();// todo 这部分还没开发，默认是生成摘要
        Integer wordCount = genChartByAiFromFileRequest.getWordCount();
        String model = genChartByAiFromFileRequest.getModel();
        boolean isdeepSearch = genChartByAiFromFileRequest.isDeepSearch();
        boolean isinternet = genChartByAiFromFileRequest.isInternet();

        //校验
        ThrowUtils.throwIf(StringUtils.isBlank(model), ErrorCode.PARAMS_ERROR, "模型不能为空");

        //  登录校验
        User loginUser = userService.getLoginUser(request);

        if (model.equals("Deepseek") && isdeepSearch) {
            model = "deepseek-r1";
        } else if (model.equals("Deepseek") && !isdeepSearch) {
            model = "deepseek-v3";
        }

        // 将MultipartFile转换为InputStreamResource
        InputStreamResource inputStreamResource = new InputStreamResource(multipartFile.getInputStream(), multipartFile.getOriginalFilename());

        // 上传文件到腾讯云COS
        String fileUrl = uploadToCos(multipartFile);
        System.out.println("腾讯云cos地址:" + fileUrl);

        // 1. 上传文件给kimi客户端 获取文件id
        String uploadResponse = MoonshotAiUtils.uploadFile(inputStreamResource);
        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
        String fileId = fileResponse.getStr("id");
        System.out.println("已上传KIMI");

        // 2. 根据文件id从kimi客户端获取文件内容
        String fileContent = MoonshotAiUtils.getFileContent(fileId);
        System.out.println("已获取文件内容");
        System.out.println("字数" + fileContent.length());

        // 存储文件到数据库
        ArticleFile articleFile = new ArticleFile();
        articleFile.setKimiId(fileId);
        articleFile.setType(multipartFile.getContentType());
        articleFile.setName(multipartFile.getOriginalFilename());
        articleFile.setSize(String.valueOf((double) multipartFile.getSize() / 1024 / 1024));
        articleFile.setFileUrl(fileUrl);
        articleFile.setUserId(loginUser.getId());
        articleFileService.save(articleFile);
        System.out.println("已将文件存储到数据库");

        // 构建生成摘要的预设
        List<Message> messages = new ArrayList<>();
        messages.add(createMessage(Role.SYSTEM, "假设你是一位资深学者，你的任务是为一篇给定的文章生成精炼且信息丰富的摘要、显示文章框架和思路的思维导图和文章的大纲三部分"));
        messages.add(createMessage(Role.USER, fileContent));
        messages.add(createMessage(Role.ASSISTANT, "1.请先给出" + title + "这个文件的摘要,保留关键信息和主旨要点，字数保持在" + wordCount + "字,以Markdown的格式给出，" +
                "并按照以下指定格式(包括标题、摘要、关键词这三部分)生成内容；2.再给出基于前端 ant design charts的代码，合理地将文章以中文的思维导图的形式显示出来，不要生成任何多余的内容，比如注释" +
                "3.生成该文件的大纲，以Markdown格式给出。摘要和代码两部分用@@@@@@分隔,注意只是参考下面的格式，而不参考内容:" + format + "."));
        conversationHistory.put(sessionId, messages);

        // 调用QwenAI
        GenerationResult generationResult;
        System.out.println("调用QwenAI");
        try {
            generationResult = QwenAI.callWithMessage(mode, messages, model, isinternet);
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        //返回的结果存入数组
        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());

        // 拆分generationResult(仅针对deepseekv3)
        String answear = "";
        String reasoning_content = ""; // 深度思考内容
        answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        reasoning_content = generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent();

        //4.对返回结果进行拆分 todo:最好改方法
        String[] splits = answear.split("@@@@@@");
        if (splits.length < 3) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "生成错误");
        }
        String text = splits[0].trim();
        String code = splits[1].trim();
        String outline = splits[2].trim();

        //存储生成结果
        ResultForSingleFile resultForSingleFile = new ResultForSingleFile();
        resultForSingleFile.setAbstractContent(text);
        resultForSingleFile.setMindMap(code);
        resultForSingleFile.setOutline(outline);
        resultForSingleFileService.save(resultForSingleFile);
        System.out.println("已将生成结果存储到摘要生成结果表");

        // 存储单文章摘要生成记录
        GenabstractForSingleFile genabstractForSingleFile = new GenabstractForSingleFile();
        genabstractForSingleFile.setFileId(articleFile.getId());
        genabstractForSingleFile.setUserId(loginUser.getId());
        genabstractForSingleFile.setSession_id(sessionId);
        genabstractForSingleFile.setTextId(null);
        genabstractForSingleFile.setResultId(resultForSingleFile.getId());
        genabstractForSingleFile.setModelId(null);
        genabstractForSingleFile.setMode(mode);
        genabstractForSingleFile.setWordCount(wordCount);
        genabstractForSingleFile.setIsDeepSearch(isdeepSearch ? 1 : 0);
        genabstractForSingleFile.setIsInternet(isinternet ? 1 : 0);
        genabstractForSingleFile.setToken(generationResult.getUsage().getTotalTokens());
        genabstractForSingleFileService.save(genabstractForSingleFile);
        System.out.println("已将生成结果存储到单文章摘要生成结果表");

        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(sessionId);
        chatResponseVO.setGenReasonContent(reasoning_content);
        chatResponseVO.setGenText(text);
        chatResponseVO.setGenCode(code);
        chatResponseVO.setGenOutline(outline);
        chatResponseVO.setGenAbstractForSingleFileId(genabstractForSingleFile.getId());
        return ResultUtils.success(chatResponseVO);
    }

////     普通摘要分析(上传文件)
//    @PostMapping("/start/fromFile")
//    public BaseResponse<ChatResponseVO> startFileAnalysisFromFile(@RequestPart("file") MultipartFile multipartFile, GenChartByAiFromFileRequest
//            genChartByAiFromFileRequest, HttpServletRequest request ,String sessionId) throws IOException {
//
////        // 创建sessionId
////        if (sessionId == null || sessionId.isEmpty()) {
////            sessionId = generateSessionId();
////        }
//
//        String title = "";
//        String mode = genChartByAiFromFileRequest.getMode();// todo 这部分还没开发，默认是生成摘要
//        Integer wordCount = genChartByAiFromFileRequest.getWordCount();
//        String model = genChartByAiFromFileRequest.getModel();
//        boolean isdeepSearch = genChartByAiFromFileRequest.isDeepSearch();
//        boolean isinternet = genChartByAiFromFileRequest.isInternet();
//
//        //校验
//        ThrowUtils.throwIf(StringUtils.isBlank(model), ErrorCode.PARAMS_ERROR, "模型项不能为空");
//
//        // 登录校验
//        User loginUser = userService.getLoginUser(request);
//
//        // 将MultipartFile转换为InputStreamResource
//        InputStreamResource inputStreamResource = new InputStreamResource(multipartFile.getInputStream(), multipartFile.getOriginalFilename());
//
//        // 1. 上传文件给kimi客户端 获取文件id
//        String uploadResponse = MoonshotAiUtils.uploadFile(inputStreamResource);
//        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
//        String fileId = fileResponse.getStr("id");
//        System.out.println("已上传KIMI");
//
//        // 2. 根据文件id从kimi客户端获取文件内容
//        String fileContent = MoonshotAiUtils.getFileContent(fileId);
//        System.out.println("已获取文件内容");
//        System.out.println("字数" + fileContent.length());
//
//        // 3.Kimi解析后并进行清洗后，使用LangChain4j处理Kimi输出的文档,分块
//        DocumentSplitter splitter = DocumentSplitters.recursive(300, 0);
//        List<TextSegment> segments = splitter.split(Document.from(fileContent));
//        System.out.println("分块完成");
//        // 4.向量化，并存储在内存的向量数据库
//        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
//        List<String> ids = embeddingStore.addAll(embeddings, segments);
//        System.out.println("向量化完成");
//
//        // 选择Deepseek模型
//        if (model.equals("Deepseek") && isdeepSearch) {
//            model = "deepseek-r1";
//        } else if (model.equals("Deepseek") && !isdeepSearch) {
//            model = "deepseek-v3";
//        }
//
//        // 构建模型
//        QwenChatModel chatModel = QwenChatModel.builder()
//                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
//                .modelName(model)
//                .build();
//
//        // RAG
//        EmbeddingStoreContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
//                .embeddingStore(embeddingStore)
//                .embeddingModel(embeddingModel)
//                .maxResults(5)
//                .minScore(0.3)
//                .build();
//
//        // 构建LangChain Assistant
//        LlmConfig.Assistant assistant = AiServices.builder(LlmConfig.Assistant.class)
//                .chatLanguageModel(chatModel)
//                .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
//                .contentRetriever(contentRetriever)
//                .build();
//
//        ArrayList<ChatMessage> chatMessages = new ArrayList<>();
//        chatMessages.add(UserMessage.from("你的任务是为一篇知识库里名为"+title+"的文章生成精炼且信息丰富的摘要、显示文章框架和思路的思维导图和文章的大纲三部分"+
//                "以下面的json的格式返回：" +
//                "        {\n" +
//                "            \"genText\": \"[文章摘要]\",\n" +
//                "            \"genCode\": \"[文章思维导图的代码]\",\n" +
//                "            \"genOutline\": \"[文章大纲]\",\n" +
//                "        }"));
//        chatMessages.add(UserMessage.from("1.请先给出" + title + "这个文件的摘要,保留关键信息和主旨要点，字数保持在" + wordCount + "字,以Markdown的格式给出，" +
//                "并按照以下指定格式(包括标题、摘要、关键词这三部分)生成内容；2.再给出基于前端 ant design charts的代码，合理地将文章以中文的思维导图的形式显示出来，不要生成任何多余的内容，比如注释" +
//                "3.生成该文件的大纲，以Markdown格式给出。以下为返回格式的示例，请只参考格式而不参考内容："+format));
//        // 返回摘要、代码、大纲
//        System.out.println("调用ai");
//        AbstractResult result = assistant.generateSingleAbstract(chatMessages);
//
//
////        // 存储数据库
////        ArticleFile articleFile = new ArticleFile();
////        articleFile.setKimiId(fileId);
////        articleFile.setType(multipartFile.getContentType());
////        articleFile.setName(multipartFile.getOriginalFilename());
////        articleFile.setSize(String.valueOf((double)multipartFile.getSize()/1024*1024)+"MB");
////        articleFile.setUserId(loginUser.getId());
////        articleFileService.save(articleFile);
////        System.out.println("已将文件存储到数据库");
////
////        // 构建生成摘要的预设
////        List<Message> messages = new ArrayList<>();
////        messages.add(createMessage(Role.SYSTEM, "假设你是一位资深学者，你的任务是为一篇给定的文章生成精炼且信息丰富的摘要、显示文章框架和思路的思维导图和文章的大纲三部分"));
////        messages.add(createMessage(Role.USER, fileContent));
////        messages.add(createMessage(Role.ASSISTANT, "1.请先给出" + title + "这个文件的摘要,保留关键信息和主旨要点，字数保持在" + wordCount + "字,以Markdown的格式给出，" +
////                "并按照以下指定格式(包括标题、摘要、关键词这三部分)生成内容；2.再给出基于前端 ant design charts的代码，合理地将文章以中文的思维导图的形式显示出来，不要生成任何多余的内容，比如注释" +
////                "3.生成该文件的大纲，以Markdown格式给出。摘要和代码两部分用@@@@@@分隔,注意只是参考下面的格式，而不参考内容:" + format + "."));
////        conversationHistory.put(sessionId, messages);
//
//        // 调用QwenAI
////        GenerationResult generationResult;
////        try {
////            generationResult = QwenAI.callWithMessage(mode, messages, model, isinternet);
////        } catch (NoApiKeyException e) {
////            throw new RuntimeException(e);
////        } catch (InputRequiredException e) {
////            throw new RuntimeException(e);
////        }
//
////        //返回的结果存入数组
////        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());
//
//        // 拆分generationResult(仅针对deepseekv3)
////        String answear = "";
////        String reasoning_content = ""; // 深度思考内容
////        answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
////        reasoning_content = generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent();
//
//        //4.对返回结果进行拆分 todo:最好改方法
////        String[] splits = answear.split("@@@@@@");
////        if (splits.length < 3) {
////            throw new BusinessException(ErrorCode.OPERATION_ERROR, "生成错误");
////        }
////        String text = splits[0].trim();
////        String code = splits[1].trim();
////        String outline = splits[2].trim();
//
//        ChatResponseVO chatResponseVO = new ChatResponseVO();
//        chatResponseVO.setSessionId(String.valueOf(1L));
//        chatResponseVO.setGenReasonContent(null);
//        chatResponseVO.setGenText(result.genText);
//        chatResponseVO.setGenCode(result.genCode);
//        chatResponseVO.setGenOutline(result.genOutline);
//        return ResultUtils.success(chatResponseVO);
//    }


    // 普通摘要分析(上传文本)
    @PostMapping("/start/fromText")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromText(@RequestBody GenChartByAiFromTextRequest genChartByAiFromTextRequest,
                                                                  HttpServletRequest request, String sessionId) {

        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = generateSessionId();
        }

        // 提取请求信息
        String mode = genChartByAiFromTextRequest.getMode();// 这部分还没开发，默认是生成摘要
        Integer wordCount = genChartByAiFromTextRequest.getWordCount();
        String title = genChartByAiFromTextRequest.getTitle();
        String content = genChartByAiFromTextRequest.getContent();
        String model = genChartByAiFromTextRequest.getModel();
        boolean isdeepSearch = genChartByAiFromTextRequest.isDeepSearch();
        boolean isinternet = genChartByAiFromTextRequest.isInternet();

        //校验
        ThrowUtils.throwIf(StringUtils.isBlank(content), ErrorCode.PARAMS_ERROR, "内容不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(model), ErrorCode.PARAMS_ERROR, "模型不能为空");

        // 登录校验
        User loginUser = userService.getLoginUser(request);

        if (model.equals("Deepseek") && isdeepSearch) {
            model = "deepseek-r1";
        } else if (model.equals("Deepseek") && !isdeepSearch) {
            model = "deepseek-v3";
        }

        // 存储数据库
        InputArticleText inputArticleText = new InputArticleText();
        inputArticleText.setTitle(title);
        inputArticleText.setContent(content);
        inputArticleText.setUserId(loginUser.getId());
        inputArticleTextService.save(inputArticleText);

        // 构建生成摘要的预设
        List<Message> messages = new ArrayList<>();
        messages.add(createMessage(Role.SYSTEM, "假设你是一位资深学者，你的任务是为一篇给定的文章生成精炼且信息丰富的摘要和显示文章框架和思路的思维导图"));
        messages.add(createMessage(Role.USER, content));
        messages.add(createMessage(Role.ASSISTANT, "1.请先给出" + title + "这个文件的摘要,保留关键信息和主旨要点，字数保持在" + wordCount + "字,以Markdown的格式给出" +
                "并按照以下指定格式(包括标题、摘要、关键词这三部分)生成内容；2.再给出基于前端 ant design charts的代码，合理地将文章以思维导图的形式显示出来，不要生成任何多余的内容，比如注释;不要以Markdown格式给出" +
                "3.生成该文件的大纲，以Markdown格式给出。摘要、代码、大纲三部分用@@@@@@分隔,注意只是参考下面的格式，而不参考内容:" + format + "."));
        conversationHistory.put(sessionId, messages);
        // 调用QwenAI
        GenerationResult generationResult;
        try {
            generationResult = QwenAI.callWithMessage(mode, messages, model, isinternet);
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        //返回的结果存入数组
        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());

        // 拆分generationResult(仅针对deepseekv3)
        String answear = "";
        String reasoning_content = ""; // 深度思考内容
        answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        reasoning_content = generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent();

        //4.对返回结果进行拆分 todo:最好改方法
        String[] splits = answear.split("@@@@@@");
        if (splits.length < 3) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "生成错误");
        }
        String text = splits[0].trim();
        String code = splits[1].trim();
        String outline = splits[2].trim();

        //存储生成结果
        ResultForSingleFile resultForSingleFile = new ResultForSingleFile();
        resultForSingleFile.setAbstractContent(text);
        resultForSingleFile.setMindMap(code);
        resultForSingleFile.setOutline(outline);
        resultForSingleFileService.save(resultForSingleFile);
        System.out.println("已将生成结果存储到摘要生成结果表");

        // 存储单文章摘要生成记录
        GenabstractForSingleFile genabstractForSingleFile = new GenabstractForSingleFile();
        genabstractForSingleFile.setFileId(null);
        genabstractForSingleFile.setUserId(loginUser.getId());
        genabstractForSingleFile.setSession_id(sessionId);
        genabstractForSingleFile.setTextId(inputArticleText.getId());
        genabstractForSingleFile.setResultId(resultForSingleFile.getId());
        genabstractForSingleFile.setModelId(null);
        genabstractForSingleFile.setMode(mode);
        genabstractForSingleFile.setWordCount(wordCount);
        genabstractForSingleFile.setIsDeepSearch(isdeepSearch ? 1 : 0);
        genabstractForSingleFile.setIsInternet(isinternet ? 1 : 0);
        genabstractForSingleFile.setToken(generationResult.getUsage().getTotalTokens());
        genabstractForSingleFileService.save(genabstractForSingleFile);
        System.out.println("已将生成结果存储到单文章摘要生成结果表");

        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(sessionId);
        chatResponseVO.setGenReasonContent(reasoning_content);
        chatResponseVO.setGenText(text);
        chatResponseVO.setGenCode(code);
        chatResponseVO.setGenOutline(outline);
        return ResultUtils.success(chatResponseVO);
    }

    // 针对PDF文档进行高级分析
    @PostMapping("/start/AdvancedAnalysis")
    public BaseResponse<AiReadRecordVO> startAdvancedAnalysis(@RequestPart("file") MultipartFile multipartFile, HttpServletRequest request) throws IOException {

        String sessionId = generateSessionId();

//         登录校验
        User loginUser = userService.getLoginUser(request);

        // 将MultipartFile转换为InputStreamResource
        InputStreamResource inputStreamResource = new InputStreamResource(multipartFile.getInputStream(), multipartFile.getOriginalFilename());

        // 上传腾讯云
        String fileUrl = uploadToCos(multipartFile);
        System.out.println(fileUrl);

        // 1. 上传文件给kimi客户端 获取文件id
        String uploadResponse = MoonshotAiUtils.uploadFile(inputStreamResource);
        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
        String fileId = fileResponse.getStr("id");
        System.out.println("已上传KIMI");

        // 2. 根据文件id从kimi客户端获取文件内容
        String fileContent = MoonshotAiUtils.getFileContent(fileId);
        System.out.println("已获取文件内容");
        System.out.println("字数" + fileContent.length());

        AiReadRecord aiReadRecord = new AiReadRecord();
        ArticleFile articleFile = new ArticleFile();

        // 存储文件元信息到数据库
        articleFile.setKimiId(fileId);
        articleFile.setType(multipartFile.getContentType());
        articleFile.setName(multipartFile.getOriginalFilename());
        articleFile.setSize(String.valueOf((double) multipartFile.getSize() / 1024 / 1024));
        articleFile.setFileUrl(fileUrl);
        articleFile.setUserId(loginUser.getId());
        articleFileService.save(articleFile);

        // 存储AI阅读记录,存储文件id,sessionId,userId
        aiReadRecord.setFileId(articleFile.getId());
        aiReadRecord.setUserId(loginUser.getId());
        aiReadRecord.setSession_id(sessionId);
        aiReadRecordService.save(aiReadRecord);

        System.out.println("已将文件存储到数据库");

        // 构建生成摘要的预设
        List<Message> messages = new ArrayList<>();
        messages.add(createMessage(Role.SYSTEM, "假设你是一位资深学者，你的任务是认真分析这个文件，为我解答后续关于该文章的一系列问题"));
        messages.add(createMessage(Role.USER, fileContent));
        conversationHistory.put(sessionId, messages);

//        ChatResponseVO chatResponseVO = new ChatResponseVO();
//        chatResponseVO.setSessionId(sessionId);
//        chatResponseVO.setGenReasonContent(null);
//        chatResponseVO.setGenText(null);

        AiReadRecordVO aiReadRecordVO = new AiReadRecordVO();
        aiReadRecordVO.setSessionId(sessionId);
        aiReadRecordVO.setFileUrl(CosClientConfig.cosHost + articleFile.getFileUrl() + CosClientConfig.filePreView);
        // 新建一个空列表，类型为AiReadMessageVO
        aiReadRecordVO.setAiReadMessageVOList(new ArrayList<>());

        return ResultUtils.success(aiReadRecordVO);
    }


    @PostMapping("/send")
    public BaseResponse<ChatResponseVO> sendMessage(
            @RequestParam String sessionId,
            @RequestParam String message,
            HttpServletRequest request) {

        // 暂时固定模型为qwen-long todo

        // 登录校验
        User loginUser = userService.getLoginUser(request);

        // sessionID校验
        if (!conversationHistory.containsKey(sessionId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "找不到会话");
        }
        System.out.println("sessionId:" + sessionId);

        //从内存获取消息记录
        List<Message> messages = conversationHistory.get(sessionId);
        messages.add(createMessage(Role.USER, message));

        //存储上下文
        conversationHistory.put(sessionId, messages);

        // 调用QwenAI
        System.out.println("调用AI");
        GenerationResult generationResult;
        try {
            generationResult = QwenAI.callWithMessage(null, messages, "qwen-long", false); //todo:不应该写死
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        System.out.println("大模型回复：" + generationResult.getOutput().getChoices().get(0).getMessage().getContent());

        // 拆分generationResult(仅针对deepseekv3)
        String answear = "";
        String reasoning_content = ""; // 深度思考内容
        answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        reasoning_content = generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent();
        System.out.println("大模型回复：" + reasoning_content + answear);
//        // 添加回复内容到数组
        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());

        // 存储消息列表到数据库
        // 更新AiReadRecord表中sessionId为sessionId的message的值
        AiReadRecord aiReadRecord = aiReadRecordService.getOne(new QueryWrapper<AiReadRecord>().eq("session_id", sessionId));
        AiReadRecord newAiReadRecord = new AiReadRecord();
        newAiReadRecord.setUserId(aiReadRecord.getUserId());
        newAiReadRecord.setSession_id(sessionId);
        newAiReadRecord.setFileId(aiReadRecord.getFileId());
        newAiReadRecord.setMessage(message);
        newAiReadRecord.setStatus("local");
        aiReadRecordService.save(newAiReadRecord);

        newAiReadRecord.setId(new AiReadRecord().getId());
        newAiReadRecord.setMessage(answear);
        newAiReadRecord.setStatus("ai");
        aiReadRecordService.save(newAiReadRecord);
        System.out.println("已将消息列表存储到数据库");

        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(sessionId);
        chatResponseVO.setGenReasonContent(reasoning_content);
        chatResponseVO.setGenText(answear);

        return ResultUtils.success(chatResponseVO);
    }

    @PostMapping("/sendForAdjust")
    public BaseResponse<ChatResponseVO> sendMessageForAdjust(
            @RequestParam String sessionId,
            @RequestParam String message,
            HttpServletRequest request) {

        // 暂时固定模型为qwen-long todo

        // 登录校验
        User loginUser = userService.getLoginUser(request);

        // sessionID校验
        if (!conversationHistory.containsKey(sessionId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "找不到会话");
        }
        System.out.println("sessionId:" + sessionId);

        //从内存获取消息记录
        List<Message> messages = conversationHistory.get(sessionId);
        String requirement = "仍然给出，摘要、代码、大纲三部分，注意：摘要、代码、大纲三部分用@@@@@@分隔,注意只是参考下面的格式，而不参考内容:" + format;
        messages.add(createMessage(Role.USER, message));
        messages.add(createMessage(Role.USER, requirement));

        //存储上下文
        conversationHistory.put(sessionId, messages);

        // 调用QwenAI
        System.out.println("调用AI");
        GenerationResult generationResult;
        try {
            generationResult = QwenAI.callWithMessage(null, messages, "qwen-long", false); //todo:不应该写死
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        System.out.println("大模型回复：" + generationResult.getOutput().getChoices().get(0).getMessage().getContent());

        // 拆分generationResult(仅针对deepseekv3)
        String answear = "";
        String reasoning_content = ""; // 深度思考内容
        answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        reasoning_content = generationResult.getOutput().getChoices().get(0).getMessage().getReasoningContent();
        System.out.println("大模型回复：" + reasoning_content + answear);
//        // 添加回复内容到数组
        messages.add(generationResult.getOutput().getChoices().get(0).getMessage());

        //4.对返回结果进行拆分 todo:最好改方法
        String[] splits = answear.split("@@@@@@");
        if (splits.length < 3) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "生成错误");
        }
        String text = splits[0].trim();
        String code = splits[1].trim();
        String outline = splits[2].trim();

        //存储消息
        ResultForSingleFile resultForSingleFile = new ResultForSingleFile();
        resultForSingleFile.setAbstractContent(text);
        resultForSingleFile.setMindMap(code);
        resultForSingleFile.setOutline(outline);
        resultForSingleFileService.save(resultForSingleFile);
        AdjustForAbstract adjustForAbstract = new AdjustForAbstract();
        adjustForAbstract.setPrompt(message);
        adjustForAbstract.setResultId(resultForSingleFile.getId());
        GenabstractForSingleFile genabstractForSingleFile = genabstractForSingleFileService.getOne(new QueryWrapper<GenabstractForSingleFile>().eq("session_id", sessionId));
        adjustForAbstract.setGenAbstractId(genabstractForSingleFile.getId());
        adjustForAbstractService.save(adjustForAbstract);
        System.out.println("已将消息列表存储到数据库");

        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(sessionId);
        chatResponseVO.setGenReasonContent(reasoning_content);
        chatResponseVO.setGenText(text);
        chatResponseVO.setGenCode(code);
        chatResponseVO.setGenOutline(outline);
        return ResultUtils.success(chatResponseVO);
    }

//    @PostMapping("/end")
//    public ChatResponse endConversation(@RequestParam String sessionId) {
//        conversationHistory.remove(sessionId);
//        return new ChatResponse(sessionId, "Conversation ended.", null);
//    }

    //传入sessionID，返回aireadrecord的方法,返回大模型对话历史记录
//    @PostMapping("/getAiReadRecord")
//    public BaseResponse<List<AiReadRecordVO>> getAiReadRecordBySessionId(String sessionId) {
//        List<AiReadRecord> aiReadRecords = aiReadRecordService.list(new QueryWrapper<AiReadRecord>().eq("session_id", sessionId).isNotNull("status"));
//        // 将aiReadRecords转换为AiReadRecordVOs
//        List<AiReadRecordVO> aiReadRecordVOs = aiReadRecords.stream()
//                .map(aiReadRecord -> {
//                    AiReadRecordVO aiReadRecordVO = new AiReadRecordVO();
//                    BeanUtils.copyProperties(aiReadRecord, aiReadRecordVO);
//                    return aiReadRecordVO;
//                })
//                .collect(Collectors.toList());
//        return ResultUtils.success(aiReadRecordVOs);
//    }

    // 普通摘要分析(上传多文件文件)
    @PostMapping("/start/fromMultiFile")
    public BaseResponse startFileAnalysisFromMultiFile(@RequestPart("files") MultipartFile[] multipartFiles, GenChartByAiFromFileRequest
            genChartByAiFromFileRequest, HttpServletRequest request, String sessionId) throws IOException {

        User loginUser = userService.getLoginUser(request);
        SseEmitter client = sseEmitter;
        HttpServletRequest req = request;

        try {
            for (MultipartFile file : multipartFiles) {
                System.out.println("调用AI处理");
                BaseResponse<ChatResponseVO> chatResponseVOBaseResponse = this.startFileAnalysisFromFile(file, genChartByAiFromFileRequest, req, sessionId);
                Long genAbstractForSingleFileId = chatResponseVOBaseResponse.getData().getGenAbstractForSingleFileId();
                // 封装成VO返回前端
                GenabstractForSingleFileVO genabstractForSingleFileVO = genabstractForSingleFileService.genabstractForSingleFileVO(genabstractForSingleFileService.getById(genAbstractForSingleFileId), req);
                // 发送处理结果
                System.out.println("发送处理结果");
                client.send(SseEmitter.event()
                        .id(String.valueOf(genabstractForSingleFileVO.getId())) // 设置唯一ID
                        .data(genabstractForSingleFileVO)); // 数据
                System.out.println("发送完成");
            }
            client.send(SseEmitter.event()
                    .name("complete")
                    .data("")); // 数据
            System.out.println("处理完成");
        } catch (Exception e) {
            client.completeWithError(e);
        }
        return ResultUtils.success("ok");
    }

    @GetMapping("/SSE")
    public SseEmitter SseSubscribe() throws IOException {
        // 设置SSE相关头信息
        SseEmitter emitter = new SseEmitter(600000L); // 超时时间设为1min
        emitter.onCompletion(() -> System.out.println("SSE连接结束")); // 连接完成回调
        emitter.onTimeout(() -> System.out.println("SSE连接超时")); // 超时回调
        emitter.onError((ex) -> System.out.println("SSE连接错误: " + ex.getMessage())); // 错误回调
        sseEmitter = emitter;
        // 立即发送一个初始化事件（触发前端 onopen）
        emitter.send(SseEmitter.event().name("open").data("CONNECTED")); // 关键修改
        System.out.println("连接成功");
        return emitter;
    }

    @PostMapping("/get/analysisItems")
    public BaseResponse<GenAbstractForMultiFileItemResponseVO> getAnalysisItems(@RequestBody long[] fileIds,  HttpServletRequest request) {
        String sessionId = generateSessionId();

        // 构建生成摘要的预设
        List<Message> messages = new ArrayList<>();
        messages.add(createMessage(Role.SYSTEM, "假如你是一名多文档分析师，如果用户想同时快速浏览上传的多篇文档的主要内容，而不是一篇一篇地看，请你根据下面上传的的多篇文档的内容，有针对性地给出可分析的维度框架，即可以从哪些方面对多文档内容进行概要，请注意，你仅需要给出可以分析的方面或角度，而不是具体的分析内容分析"));
        messages.add(createMessage(Role.USER, "请你根据下面上传的的多篇文档的内容，有针对性地给出可分析的维度框架，即可以从哪些方面对多文档内容进行概要，请注意，你仅需要给出可以分析的方面或角度，而不是具体的分析内容,以json字符串的形式给出"));
        messages.add(createMessage(Role.USER, "请参考下面的回答样例1,不要回复除json字符串以外的其他内容。回答样例1："+sample));

        System.out.println("长度"+fileIds.length);

        int number = 0;
        for (long fileId : fileIds) {
            String kimiId = articleFileService.getById(fileId).getKimiId();
            System.out.println("文件名："+articleFileService.getById(fileId).getName());
            // 2. 根据文件id从kimi客户端获取文件内容
            String fileContent = MoonshotAiUtils.getFileContent(kimiId);
            messages.add(createMessage(Role.USER, fileContent));
            System.out.println(fileContent);
            number += fileContent.length();
        }
        System.out.println("已获取文件内容，字数："+number);
//        messages.add(createMessage(Role.ASSISTANT, "请参考下面的示例,不要回复除json字符串以外的其他内容："+sample));
        conversationHistory.put(sessionId, messages);

        // 调用QwenAI
        GenerationResult generationResult;
        System.out.println("调用QwenAI");
        try {
            generationResult = QwenAI.callWithMessage("abstract", messages, "qwen-long", false);
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        String answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        Integer totalTokens = generationResult.getUsage().getTotalTokens();
        System.out.println(answear);
        System.out.println("总token："+totalTokens);
        System.out.println("输入token："+generationResult.getUsage().getInputTokens());
        System.out.println("输出token："+generationResult.getUsage().getOutputTokens());
        List<GenAbstractForMultiFileItemVO> genAbstractForMultiFileItemVOs = null;
        try {
            // 解析json字符串answear
            // 1. 解析整个 JSON
            JSONObject jsonObject = JSONUtil.parseObj(answear);
            // 2. 获取 sections 数组
            JSONArray sectionsArray = jsonObject.getJSONArray("sections");
            // 3. 使用 JSONUtil.toList 转换为 List<Section>
            genAbstractForMultiFileItemVOs = JSONUtil.toList(sectionsArray, GenAbstractForMultiFileItemVO.class);
        } catch (Exception e) {
            return ResultUtils.error(ErrorCode.PARAMS_ERROR, "解析json字符串失败");
        }

        GenAbstractForMultiFileItemResponseVO genAbstractForMultiFileItemResponseVO = new GenAbstractForMultiFileItemResponseVO();
        genAbstractForMultiFileItemResponseVO.setItems(genAbstractForMultiFileItemVOs);
        genAbstractForMultiFileItemResponseVO.setSession_id(sessionId);
        return ResultUtils.success(genAbstractForMultiFileItemResponseVO);
    }

    @PostMapping("/start/fromAnalysisItems")
    public BaseResponse startFileAnalysisFromAnalysisItems(String sessionId ,@RequestBody FileAnalysisRequest requestBody, HttpServletRequest request){

        List<GenAbstractForMultiFileItemVO> genAbstractForMultiFileItemVOs = requestBody.getItems();
        Long[] fileIds = requestBody.getFileIds();

        StringBuilder analysisItems = new StringBuilder();
        genAbstractForMultiFileItemVOs.forEach(genAbstractForMultiFileItemVO -> {
             analysisItems.append(genAbstractForMultiFileItemVO.getTitle());
             analysisItems.append(":");
             analysisItems.append(genAbstractForMultiFileItemVO.getDescription());
             analysisItems.append("\n");
        });

        System.out.println("选择的几个方面："+analysisItems);

        //从内存获取消息记录
        List<Message> messages = conversationHistory.get(sessionId);
        messages.add(createMessage(Role.USER, "请修改你的回答模式，回答格式请参考下面的样例2。回答样例2："+sample2));
        messages.add(createMessage(Role.USER, "请基于下面的我选择的几个方面对这些上传的文档内容进行对比分析，以Markdown代码给出，回答格式请参考下面的样例2。选择的几个方面："+analysisItems));
        messages.add(createMessage(Role.USER, "请严格按照回答样例2的格式要求，使用Markdown代码块形式输出，禁止使用JSON格式。回答样例2："+sample2));
        conversationHistory.put(sessionId, messages);

        // 调用QwenAI
        GenerationResult generationResult;
        System.out.println("调用QwenAI");
        try {
            generationResult = QwenAI.callWithMessage("abstract", messages, "qwen-long", false);
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }

        String answear = generationResult.getOutput().getChoices().get(0).getMessage().getContent();
        Integer totalTokens = generationResult.getUsage().getTotalTokens();


        // 保存到数据库
        // 遍历fileIds
        for (long fileId : fileIds) {
            GenabstractForMultiFile genabstractForMultiFile = new GenabstractForMultiFile();
            genabstractForMultiFile.setItems(analysisItems.toString());
            genabstractForMultiFile.setSession_id(sessionId);
            genabstractForMultiFile.setUserId(userService.getLoginUser(request).getId());
            genabstractForMultiFile.setResult(answear);
            genabstractForMultiFile.setToken(totalTokens);
            genabstractForMultiFile.setFileId(fileId);
            genabstractForMultiFile.setFileName(articleFileService.getById(fileId).getName());
            genabstractForMultiFileService.save(genabstractForMultiFile);
        }

        System.out.println(answear);
        System.out.println("总token："+totalTokens);
        System.out.println("输入token："+generationResult.getUsage().getInputTokens());
        System.out.println("输出token："+generationResult.getUsage().getOutputTokens());

        return ResultUtils.success(answear);
    }



    /**
     * 文件上传核心方法
     *
     * @param multipartFile 上传的文件
     * @return 文件在COS中的存储路径
     */
    public String uploadToCos(MultipartFile multipartFile) throws IOException {
        // 生成唯一文件名
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String originalFilename = multipartFile.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = uuid + fileExtension;

        // 设置存储路径
        String filepath = "/uploads/" + filename;

        // 创建临时文件并上传
        File tempFile = File.createTempFile("upload-", ".tmp");
        try {
            multipartFile.transferTo(tempFile);
            cosManager.putObject(filepath, tempFile);
            return filepath;
        } finally {
            tempFile.delete();
        }
    }

}
