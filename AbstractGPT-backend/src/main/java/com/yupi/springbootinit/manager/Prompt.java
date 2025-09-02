package com.yupi.springbootinit.manager;

import lombok.Data;
import net.bytebuddy.build.Plugin;

public enum Prompt {
    // 枚举项定义需放在最前

    DESCRIPTION("描述场景", "请描述以下场景：{scene}", new String[]{"scene"}),
    ANALYSIS("数据分析", "分析以下数据的趋势：\n{data}", new String[]{"data"}),
    COMPARE("对比分析", "对比{obj1}与{obj2}的优缺点：", new String[]{"obj1", "obj2"}),
    TRANSLATION("翻译服务", "将以下内容翻译为{lang}：\n{content}", new String[]{"lang", "content"}),
    SUMMARY("文章总结", "总结以下内容：\n{content}", new String[]{"content"});

    public static final String format = "【【【【【\n" +
            "本毕业设计旨在开发一个基于预训练大模型的文档摘要生成系统，解决海量信息处理中关键信息提取与摘要生成的需求。系统支持单篇文档快速摘要生成、多文档整合分析生成综合摘要，并具备用户反馈优化机制。功能模块包括文档格式转换、文本预处理、自定义摘要生成、交互式优化及用户管理。技术实现上，采用Java与JavaScript构建前后端，结合主流大模型API接口，遵循软件工程规范进行系统设计与开发。研究过程涵盖文献调研、模型选型、系统架构设计、模块编码集成及性能优化，历时15周完成从理论学习到系统部署的全流程。系统可应用于学术研究、新闻聚合等领域，提升信息处理效率与个性化服务能力。\n" +
            "【【【【【\n" +
            "{\n" +
            "    title: {\n" +
            "        text: '网站用户增长情况',\n" +
            "        subtext: ''\n" +
            "        },\n" +
            "    tooltip: {\n" +
            "        trigger: 'axis',\n" +
            "        axisPointer: {\n" +
            "            type: 'shadow'\n" +
            "            }\n" +
            "    },\n" +
            "    legend: {\n" +
            "        data: ['用户数']\n" +
            "        },\n" +
            "    xAxis: {\n" +
            "        data: ['1号', '2号', '3号']\n" +
            "    },\n" +
            "    yAxis: {},\n" +
            "    series: [{\n" +
            "        name: '用户数',\n" +
            "        type: 'bar',\n" +
            "        data: [10, 20, 30]\n" +
            "    }]\n" +
            "}" ;

    // 枚举属性
    private final String templateName;
    private final String template;
    private final String[] params;

    // 私有构造器（强制参数化）
    private Prompt(String templateName, String template, String[] params) {
        this.templateName = templateName;
        this.template = template;
        this.params = params;
    }

    // 获取格式化后的提示
    public String format(Object... values) {
        return String.format(template.replaceAll("\\{(\\w+)\\}", "%s"), values);
    }

    // 生成带参数的提示模板
    public String generatePrompt() {
        return template + "\n参数要求：" + String.join(", ", params);
    }

    // 通过名称查找枚举（网页3[3](@ref)）
    public static Prompt getByName(String name) {
        for (Prompt p : values()) {
            if (p.templateName.equals(name)) return p;
        }
        return null;
    }
}
