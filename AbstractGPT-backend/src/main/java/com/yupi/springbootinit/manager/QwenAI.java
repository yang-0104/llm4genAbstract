package com.yupi.springbootinit.manager;

// 建议dashscope SDK的版本 >= 2.12.0
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.lang.System;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.aigc.generation.SearchOptions;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.ResponseFormat;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import io.reactivex.Flowable;
import org.springframework.stereotype.Service;

@Service
public class QwenAI {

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
            "}";

    /**
     * 单轮对话
     */
    public static GenerationResult callWithMessage(String mode, int wordCount,String fileContent, String filename, String model , boolean isInternet) throws ApiException, NoApiKeyException, InputRequiredException {
        Generation gen = new Generation();
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("\n" +
                        "假设你是一位资深编辑和前端开发专家，你的任务是为一篇给定的文章生成精炼且信息丰富的摘要和思维导图前端代码")
                .build();
        Message fileMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(fileContent)
                .build();
        Message userMsg = Message.builder()
                .role(Role.ASSISTANT.getValue())
                .content("请给出"+ filename+ "这个文件的摘要,保留关键信息和主旨要点，字数保持在"+wordCount+"字,以Markdown格式给出；再给出基于前端ant design chart的data属性的TreeData类型的json字符串，合理地将文章以思维导图的形式显示出来，思维导图的语言和文章的主要语言必须一致\n" +
                        "两部分中间用@@@@@@分隔，"+"按照以下指定格式生成内容（此外不要输出任何多余的开头、结尾、注释）"+format)
                .build();
        GenerationParam param = GenerationParam.builder()
                // 若没有配置环境变量，请用百炼API Key将下行替换为：.apiKey("sk-xxx")
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                // 此处以qwen-plus为例，可按需更换模型名称。模型列表：https://help.aliyun.com/zh/model-studio/getting-started/models
                .model(model)
                .messages(Arrays.asList(systemMsg, fileMsg, userMsg))
                .temperature(0.3F)
                .maxTokens(2048)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .enableSearch(isInternet)
                .searchOptions(SearchOptions.builder().enableSource(true).enableCitation(true).forcedSearch(true).build())
                .build();
        return gen.call(param);
    }

    public static Flowable<GenerationResult> streamCallWithMessage(String mode, int wordCount,String fileContent, String filename, String model , boolean isInternet) throws ApiException, NoApiKeyException, InputRequiredException {
        Generation gen = new Generation();
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("\n" +
                        "假设你是一位资深编辑和前端开发专家，你的任务是为一篇给定的文章生成精炼且信息丰富的摘要和思维导图前端代码")
                .build();
        Message fileMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(fileContent)
                .build();
        Message userMsg = Message.builder()
                .role(Role.ASSISTANT.getValue())
                .content("请给出"+ filename+ "这个文件的摘要,保留关键信息和主旨要点，字数保持在"+wordCount+"字,以Markdown格式给出；再给出基于前端ant design chart的data属性的TreeData类型的json字符串，合理地将文章以思维导图的形式显示出来，思维导图的语言和文章的主要语言必须一致\n" +
                        "两部分中间用@@@@@@分隔，"+"按照以下指定格式生成内容（此外不要输出任何多余的开头、结尾、注释）"+format)
                .build();
        GenerationParam param = GenerationParam.builder()
                // 若没有配置环境变量，请用百炼API Key将下行替换为：.apiKey("sk-xxx")
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                // 此处以qwen-plus为例，可按需更换模型名称。模型列表：https://help.aliyun.com/zh/model-studio/getting-started/models
                .model(model)
                .messages(Arrays.asList(systemMsg, fileMsg, userMsg))
                .temperature(0.3F)
                .maxTokens(2048)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .enableSearch(isInternet)
                .searchOptions(SearchOptions.builder().enableSource(true).enableCitation(true).forcedSearch(true).build())
                .build();
        return gen.streamCall(param);
    }

//    public static void main1(String[] args) {
//
//        // 1. 上传文件 获取文件id
//        String filepathname= "C:\\Users\\86188\\Desktop\\毕设\\大模型.pdf";
//        File pdfFile = new File(filepathname);
//        String uploadResponse = MoonshotAiUtils.uploadFile(pdfFile);
//        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
//        String fileId = fileResponse.getStr("id");
//
//        // 2. 获取文件内容
//        String fileContent = MoonshotAiUtils.getFileContent(fileId);
//
//        //3. 调用ai输出结果
//        try {
//            GenerationResult result = callWithMessage(fileContent,pdfFile.getName(),"qwen-plus");
//             输出Result
//            System.out.println(JsonUtils.toJson(result));
//            System.out.println(result.getOutput().getChoices().get(0).getMessage().getContent());
//
//            Flowable<GenerationResult> streamResult = streamCallWithMessage(fileContent);
//            // 创建订阅者处理流式响应
//            streamResult.subscribe(
//                    result -> { // onNext
//                        // 提取流式返回的增量内容
//                        String contentChunk = result.getOutput().getChoices().get(0).getMessage().getContent();
//                        System.out.print(contentChunk); // 实时打印到控制台
//                        System.out.flush(); // 确保及时输出
//                    },
//                    error -> { // onError
//                        System.err.println("\nStream error: " + error.getMessage());
//                    },
//                    () -> { // onComplete
//                        System.out.println("\n\nStream completed!");
//                    }
//            );
//        } catch (ApiException e) {
//            // 使用日志框架记录异常信息
//            System.err.println("An error occurred while calling the generation service: " + e.getMessage());
//        }
//        System.exit(0);
//    }

//    public static GenerationParam createGenerationParam(List<Message> messages) {
//        return GenerationParam.builder()
//                // 若没有配置环境变量，请用百炼API Key将下行替换为：.apiKey("sk-xxx")
//                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
//                // 模型列表：https://help.aliyun.com/zh/model-studio/getting-started/models
//                .model("qwen-plus")
//                .messages(messages)
//                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
//                .build();
//    }

//    public static void main(String[] args) {
//        try {
//            List<Message> messages = new ArrayList<>();
//            messages.add(createMessage(Role.SYSTEM, "You are a helpful assistant."));
//            for (int i = 0; i < 3;i++) {
//                Scanner scanner = new Scanner(System.in);
//                System.out.print("请输入：");
//                String userInput = scanner.nextLine();
//                if ("exit".equalsIgnoreCase(userInput)) {
//                    break;
//                }
//                messages.add(createMessage(Role.USER, userInput));
//                GenerationParam param = createGenerationParam(messages);
//                GenerationResult result = callGenerationWithMessages(param);
//                System.out.println("模型输出："+result.getOutput().getChoices().get(0).getMessage().getContent());
//                messages.add(result.getOutput().getChoices().get(0).getMessage());
//            }
//        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
//            e.printStackTrace();
//        }
//        System.exit(0);
//    }

    /*
        *多轮对话
     */
    public static Message createMessage(Role role, String content) {
        return Message.builder().role(role.getValue()).content(content).build();
    }
    public static GenerationResult callWithMessage(String mode, List<Message> messages, String model ,boolean isInternet) throws ApiException, NoApiKeyException, InputRequiredException {
        Generation gen = new Generation();
        GenerationParam param = GenerationParam.builder()
                // 若没有配置环境变量，请用百炼API Key将下行替换为：.apiKey("sk-xxx")
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                // 此处以qwen-plus为例，可按需更换模型名称。模型列表：https://help.aliyun.com/zh/model-studio/getting-started/models
                .model(model)
                .messages(messages)
                .temperature((float) 0.7)
                .maxTokens(2048)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .enableSearch(isInternet)
                .searchOptions(SearchOptions.builder().enableSource(true).enableCitation(true).forcedSearch(true).build())
                .build();
        return gen.call(param);
    }



    public static QwenEmbeddingModel getModel(String modelName) {
        return QwenEmbeddingModel.builder()
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .modelName(modelName)
                .build();
    }
}
