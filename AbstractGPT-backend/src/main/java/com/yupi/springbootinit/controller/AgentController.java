package com.yupi.springbootinit.controller;

import cn.hutool.core.io.resource.InputStreamResource;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.dashscope.app.Application;
import com.alibaba.dashscope.app.ApplicationParam;
import com.alibaba.dashscope.app.ApplicationResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromFileRequest;
import com.yupi.springbootinit.model.dto.chart.GenChartByAiFromTextRequest;
import com.yupi.springbootinit.model.vo.ChatResponseVO;
import com.yupi.springbootinit.utils.KimiUtils.java_sdk.MoonshotAiUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;


@RestController
@RequestMapping("/agent")
@Slf4j
public class AgentController {

    //多文档分析
    @PostMapping("/start/fromMultiFiles")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromMultiFiles(@RequestPart("file") MultipartFile[] multipartFiles, HttpServletRequest request) throws NoApiKeyException, InputRequiredException, IOException {
        JSONArray resultArray = new JSONArray();
        long totalSize = 0;
        String MultiFilesContents = "";
        try {
            // 遍历所有文件
            for (int i = 0; i < multipartFiles.length; i++) {
                MultipartFile file = multipartFiles[i];
                JSONObject fileInfo = new JSONObject();
                // 记录文件基本信息
                fileInfo.set("index", i + 1);  // 序号从1开始
                fileInfo.set("fileName", file.getOriginalFilename());
                fileInfo.set("fileType", file.getContentType());
                totalSize += file.getSize();
                // 上传文件到Kimi API
                InputStreamResource inputStreamResource = new InputStreamResource(
                        file.getInputStream(),
                        file.getOriginalFilename()
                );
                String uploadResponse = MoonshotAiUtils.uploadFile(inputStreamResource);
                JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
                String fileId = fileResponse.getStr("id");
                // 获取文件内容
                String fileContent = MoonshotAiUtils.getFileContent(fileId);
                fileInfo.set("fileContent", fileContent);
                // 添加到结果数组
                resultArray.add(fileInfo);
                System.out.println("Kimi已经解析id"+i+1);
            }
            System.out.println("已全部上传KIMI，总大小: " + totalSize + " bytes");

            // 返回JSON字符串
            MultiFilesContents = JSONUtil.toJsonStr(resultArray);
        } catch (Exception e) {
            e.printStackTrace();
        }

//        System.out.println("MultiFilesContents: " + MultiFilesContents);

        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .appId("c59e76348b374686894fb9ce2a8048af")
                .prompt(MultiFilesContents)
                .build();

        // 调用Qwen Agent
        Application application = new Application();
        ApplicationResult result = application.call(param);


        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(result.getOutput().getSessionId());
        chatResponseVO.setGenReasonContent(null);
        chatResponseVO.setGenText(result.getOutput().getText());

        return ResultUtils.success(chatResponseVO);
    }



    // 普通摘要分析(上传文件)
    @PostMapping("/start/fromFile")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromFile(@RequestPart("file") MultipartFile multipartFile, GenChartByAiFromFileRequest
            genChartByAiFromFileRequest, HttpServletRequest request) throws IOException, NoApiKeyException, InputRequiredException {

        // 将MultipartFile转换为InputStreamResource
        InputStreamResource inputStreamResource = new InputStreamResource(multipartFile.getInputStream(), multipartFile.getOriginalFilename());

        // 1. 上传文件给kimi客户端 获取文件id
        String uploadResponse = MoonshotAiUtils.uploadFile(inputStreamResource);
        JSONObject fileResponse = JSONUtil.parseObj(uploadResponse);
        String fileId = fileResponse.getStr("id");
        System.out.println("已上传KIMI");

        // 2. 根据文件id从kimi客户端获取文件内容
        String fileContent = MoonshotAiUtils.getFileContent(fileId);
        System.out.println("已获取文件内容");
        System.out.println("字数"+fileContent.length());

        //把fileContent封装成文件下载到本地
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("fileContentFromKimi.json"))) {
            writer.write(fileContent);
            System.out.println("文件已成功下载到本地: fileContentFromKimi.json");
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("文件下载失败", e);
        }
        System.out.println("已下载文件到本地");

        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .appId("c59e76348b374686894fb9ce2a8048af")
                .prompt(fileContent)
                .build();

        // 调用Qwen Agent
        Application application = new Application();
        ApplicationResult result = application.call(param);

        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(result.getOutput().getSessionId());
        chatResponseVO.setGenReasonContent(null);
        chatResponseVO.setGenText(result.getOutput().getText());

        return ResultUtils.success(chatResponseVO);
    }

    // 普通摘要分析(上传文本)
    @PostMapping("/start/fromText")
    public BaseResponse<ChatResponseVO> startFileAnalysisFromText(@RequestBody GenChartByAiFromTextRequest genChartByAiFromTextRequest,
                                                                  HttpServletRequest request) throws NoApiKeyException, InputRequiredException {
        // 调用QwenAI
        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .appId("c59e76348b374686894fb9ce2a8048af")
                .prompt("标题为："+ genChartByAiFromTextRequest.getTitle() + "，内容是：" + genChartByAiFromTextRequest.getContent())
                .build();

        // 调用Qwen Agent
        Application application = new Application();
        ApplicationResult result = application.call(param);

        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(result.getOutput().getSessionId());
        chatResponseVO.setGenReasonContent(null);
        chatResponseVO.setGenText(result.getOutput().getText());

        return ResultUtils.success(chatResponseVO);
    }

//    // 针对PDF文档进行高级分析
//    @PostMapping("/start/AdvancedAnalysis")
//    public BaseResponse<ChatResponseVO> startAdvancedAnalysis(@RequestPart("file") MultipartFile multipartFile) throws IOException {
//
//        String sessionId = generateSessionId();
//
//        // 登录校验
////        User loginUser = userService.getLoginUser(request);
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
//        System.out.println("字数"+fileContent.length());
//
//        // 构建生成摘要的预设
//        List<Message> messages = new ArrayList<>();
//        messages.add(createMessage(Role.SYSTEM, "假设你是一位资深学者，你的任务是认真分析这个PDF文件，为我解答后续关于该文章的一系列问题"));
//        messages.add(createMessage(Role.USER, fileContent));
//        conversationHistory.put(sessionId, messages);
//
//        ChatResponseVO chatResponseVO = new ChatResponseVO();
//        chatResponseVO.setSessionId(sessionId);
//        chatResponseVO.setGenReasonContent(null);
//        chatResponseVO.setGenText(null);
//
//        return ResultUtils.success(chatResponseVO);
//    }


    @PostMapping("/send")
    public BaseResponse<ChatResponseVO> sendMessage(
            @RequestParam String sessionId,
            @RequestParam String message,
            HttpServletRequest request) throws NoApiKeyException, InputRequiredException {

        // 暂时固定模型为qwen-long todo

        System.out.println("sessionId:"+sessionId);

        // 调用QwenAI
        System.out.println("调用AI");
        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .appId("c59e76348b374686894fb9ce2a8048af")
                .sessionId(sessionId)
                .prompt(message)
                .build();

        // 调用Qwen Agent
        Application application = new Application();
        ApplicationResult result = application.call(param);

        System.out.println("大模型回复："+result);

        ChatResponseVO chatResponseVO = new ChatResponseVO();
        chatResponseVO.setSessionId(result.getOutput().getSessionId());
        chatResponseVO.setGenReasonContent(null);
        chatResponseVO.setGenText(result.getOutput().getText());

        return ResultUtils.success(chatResponseVO);
    }
}
