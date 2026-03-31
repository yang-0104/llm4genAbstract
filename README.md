# 面向长文档的层级式摘要与多文档分析系统

## 项目概述

这是一个前后端分离的文档理解系统，面向论文、研究报告、会议纪要、课程资料和长篇文档阅读等场景。系统围绕“单文档摘要、多文档对比、AI 阅读问答”三条主线构建，提供文档上传、正文抽取、层级式摘要生成、多文档分析、阅读助手、历史记录与模型管理等完整能力。

系统架构如下：

![系统首页](./README.assets/image-20250909155401832.png)

## 核心功能

### 1. 单文档摘要与层级式理解

- 支持文件上传或文本输入，适配长报告、论文、项目文档等内容
- 文档接入后先进行正文抽取、文本清洗、章节识别与 chunk 切分
- 基于 chunk summary、section summary 和 document memory 生成最终摘要
- 分别输出摘要、文档大纲与思维导图数据
- 支持用户继续输入要求，对摘要结果做进一步调整

![单文档摘要入口](./README.assets/image-20250910012114078.png)

![摘要参数配置](./README.assets/image-20250910012540314.png)

![单文档摘要结果](./README.assets/image-20250910012632710.png)

![文档大纲展示](./README.assets/image-20250910012645118.png)

![摘要调整与交互](./README.assets/image-20250910012619820.png)

### 2. 多文档对比分析

- 支持批量上传文档并通过 SSE 实时返回分析进度
- 每篇文档先生成结构化的文档画像，用于后续多文档分析
- 自动推荐分析维度，如主题、方法、贡献、实验结果、结论等
- 支持按用户选中的维度逐项生成对比内容
- 最终输出 Markdown 格式的结构化对比报告

![多文档上传](./README.assets/image-20250910013018971.png)

![多文档处理中](./README.assets/image-20250910013033458.png)

![分析维度推荐](./README.assets/image-20250910013049815.png)

![分析维度选择](./README.assets/image-20250910013059602.png)

![多文档对比结果](./README.assets/image-20250910013121524.png)

![多文档报告详情](./README.assets/image-20250910013143556.png)

### 3. AI 阅读助手

- 支持文档预览与问答同屏交互
- 基于文档 chunk 检索完成阅读问答，而不是简单依赖整篇全文输入
- 支持选段解释、引用追溯、章节信息返回
- 为页面提供章节、主题、实体等导航相关后端数据

![AI 阅读页面](./README.assets/image-20250910014846758.png)

![AI 阅读问答](./README.assets/image-20250910014856393.png)

![选段解释与阅读交互](./README.assets/image-20250910014906322.png)

### 4. 历史记录管理

- 记录单文档摘要历史
- 记录多文档分析历史
- 记录 AI 阅读历史
- 支持按时间、标题、文件类型等条件查看与回溯结果

![单文档历史记录](./README.assets/image-20250910015551795.png)

![单文档结果详情](./README.assets/image-20250910015604625.png)

![多文档历史记录](./README.assets/image-20250910015620937.png)

![多文档结果详情](./README.assets/image-20250910015639116.png)

### 5. 文档空间与模型管理

- 提供文档列表、筛选、预览与复用入口
- 支持从文档空间直接进入 AI 阅读
- 提供模型查看与参数管理页面，支持多模型切换与信息展示

![文档空间](./README.assets/image-20250910015752382.png)

![模型列表](./README.assets/image-20250910015806866.png)

![模型详情](./README.assets/image-20250910015820633.png)

![模型参数管理](./README.assets/image-20250910015832493.png)

## 技术栈

### 前端

- React
- Umi
- Ant Design Pro
- Ant Design Charts
- React Markdown
- 腾讯云数据万象预览

### 后端

- Java 17
- Spring Boot 2.7.x
- MyBatis-Plus
- MySQL 8
- 腾讯云 COS
- Moonshot / Kimi 文档正文抽取
- DashScope / 通义 / DeepSeek 模型调用
- SSE

## 后端实现思路

### 文档接入与结构化解析

系统先完成文档上传、COS 存储与正文抽取，再对抽取后的文本进行清洗、章节识别和 token-aware chunk 切分。解析结果会落到结构化表中，供摘要、多文档分析和阅读问答复用。

核心实现位于：

- `DocumentIngestionService`
- `DocumentParseOrchestrator`
- `DocumentStructureBuilder`
- `ChunkingStrategy`

### 单文档层级式摘要

单文档摘要采用分层理解流程：

1. 对 chunk 生成结构化摘要
2. 聚合同一 section 下的 chunk summary
3. 构建 document memory
4. 分别生成 abstract、outline 与 mindmap
5. 将结果落库并返回页面需要的摘要字段

这一流程适合处理整本书、超长报告、论文和较长会议纪要等文档内容。

核心实现位于：

- `LongDocumentSummaryWorkflowService`
- `StructuredJsonOutputService`
- `ChatPromptFactory`

### 多文档分析

多文档分析首先为每篇文档生成文档画像，再基于多个文档画像完成维度推荐、分维度比较和最终报告组装。分析过程优先利用单文档中间表示，而不是直接拼接多篇全文。

核心实现位于：

- `MultiFileAnalysisWorkflowService`

### AI 阅读与问答

AI 阅读基于检索式问答完成回答生成，并支持引用定位与选段解释。系统会结合当前文档 chunk、相关 section 信息和 document memory 输出结果。

核心实现位于：

- `AiReadWorkflowService`
- `ReadingAssistantService`
- `RetrievalService`
- `CitationAssembler`

### 结构化输出

系统的中间结果以 JSON 结构化输出为主，配合 parse / repair 机制处理模型输出漂移；面向用户展示的摘要、报告和阅读结果则以 Markdown 为主。

## 数据表

数据库初始化包含基础业务表和长文档理解相关表，建表脚本位于：

- `AbstractGPT-backend/sql/create_table.sql`
- `AbstractGPT-backend/sql/long_document_upgrade.sql`

长文档与分析主链路使用的核心表包括：

- `parsed_document`
- `document_section`
- `document_chunk`
- `chunk_summary`
- `section_summary`
- `document_memory`
- `summary_job`
- `multi_doc_analysis_task`
- `multi_doc_analysis_task_file`

## 核心接口

### 单文档摘要

- `/api/chat/start/fromFile`
- `/api/chat/start/fromText`
- `/api/chat/sendForAdjust`

### 多文档分析

- `/api/chat/start/fromMultiFile`
- `/api/chat/get/analysisItems`
- `/api/chat/start/fromAnalysisItems`
- `/api/chat/SSE`

### AI 阅读

- `/api/chat/start/AdvancedAnalysis`
- `/api/chat/send`
- `/api/articleFile/enterAiRead`
- `/api/chat/explainPassage`

## 部署说明

### 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8+
- Node.js 16+

### 后端启动

1. 初始化数据库

执行：

- `AbstractGPT-backend/sql/create_table.sql`
- `AbstractGPT-backend/sql/long_document_upgrade.sql`

2. 配置环境变量或 `application.yml`

至少需要关注：

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `COS_ACCESS_KEY`
- `COS_SECRET_KEY`
- `COS_REGION`
- `COS_BUCKET`
- `APP_DEFAULT_SUMMARY_MODEL`
- `APP_DEFAULT_CHAT_MODEL`
- `APP_DEFAULT_ANALYSIS_MODEL`

默认配置：

- 端口：`8101`
- context-path：`/api`

3. 启动后端

在 `AbstractGPT-backend` 目录执行：

```bash
./mvnw clean package
java -jar target/AbstractGPT-backend-0.0.1-SNAPSHOT.jar
```

也可以使用 Docker：

```bash
docker build -t abstractgpt-backend ./AbstractGPT-backend
docker run --rm -p 8101:8101 abstractgpt-backend
```

### 前端启动

在 `AbstractGPT-frontend` 目录执行：

```bash
pnpm install
pnpm dev
```

或：

```bash
npm install
npm run dev
```

## 项目结构

```bash
llm4genAbstract/
├── AbstractGPT-frontend/
├── AbstractGPT-backend/
│   ├── sql/
│   │   ├── create_table.sql
│   │   └── long_document_upgrade.sql
│   └── src/main/java/com/yupi/springbootinit/
│       ├── controller/
│       ├── mapper/
│       ├── model/
│       ├── service/
│       └── service/chat/
│           ├── adapter/
│           ├── longdoc/
│           ├── AiReadWorkflowService.java
│           ├── ChunkingStrategy.java
│           ├── CitationAssembler.java
│           ├── DocumentIngestionService.java
│           ├── DocumentParseOrchestrator.java
│           ├── DocumentStructureBuilder.java
│           ├── LongDocumentSummaryWorkflowService.java
│           ├── MultiFileAnalysisWorkflowService.java
│           ├── ReadingAssistantService.java
│           ├── RetrievalService.java
│           ├── StructuredJsonOutputService.java
│           └── SummaryWorkflowService.java
├── README.assets/
└── README.md
```
