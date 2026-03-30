# 面向长文档的层级式摘要与多文档分析系统

## 项目概述

这是一个前后端分离的文档理解系统，面向论文、报告、会议纪要、长文档阅读等场景，支持：

- 单文档摘要
- 多文档对比分析
- AI 阅读 / 问答
- 历史记录与文档管理

当前版本的后端已经从“全文直接塞 Prompt 一次性生成”的 demo 风格实现，重构为**长文档结构化处理中间层驱动**的实现：

- 单文档先做 `parse -> section -> chunk -> chunk summary -> section summary -> document memory`
- 最终摘要、提纲、思维导图分阶段独立生成
- 多文档分析基于 `DocumentProfile` 做维度推荐与对比报告生成
- AI 阅读基于文档 chunk 检索与 citation 回答，而不是单纯依赖“全文 + 历史对话”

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
- DashScope / 通义 / DeepSeek 模型调用
- Moonshot / Kimi 文档正文抽取
- SSE

说明：

- 仓库中保留了 `LangChain4j` 相关依赖，但当前主链路不是基于 LangChain4j 编排完成的。
- 当前主链路的长文档摘要、多文档分析、AI 阅读增强，主要由 `service/chat` 下的自定义 workflow 实现。

## 主要功能

### 1. 单文档摘要

支持文件上传或文本输入，兼容旧接口：

- `/api/chat/start/fromFile`
- `/api/chat/start/fromText`
- `/api/chat/sendForAdjust`

当前后端实现流程：

1. 文档上传、COS 存储、Moonshot/Kimi 正文抽取
2. 文本清洗与结构化解析
3. section-aware + token-aware chunk 切分
4. chunk 级结构化摘要
5. section 级聚合摘要
6. document memory 构建
7. 分别生成：
   - 摘要 Markdown
   - 大纲 Markdown
   - 思维导图 JSON
8. 兼容旧前端返回 `genText / genCode / genOutline`

二次调整不再依赖恢复整篇长会话，而是优先基于 `document memory + 当前结果` 做 rewrite。

### 2. 多文档分析

兼容旧接口：

- `/api/chat/start/fromMultiFile`
- `/api/chat/get/analysisItems`
- `/api/chat/start/fromAnalysisItems`
- `/api/chat/SSE`

当前后端实现流程：

1. 批量上传时，每篇文档先走新的长文档摘要 pipeline
2. 为每篇文档生成 `DocumentProfile`
3. 多文档分析阶段读取多个 `DocumentProfile`
4. 推荐分析维度时输出严格 JSON
5. 用户选择维度后，生成结构化 comparison result
6. 最终再组装 Markdown 报告

为了兼容旧前端和历史页：

- 新结果会写入新的 `multi_doc_analysis_task` / `multi_doc_analysis_task_file`
- 同时仍会兼容写入旧的 `genabstract_for_multi_file`

### 3. AI 阅读

兼容旧入口：

- `/api/chat/start/AdvancedAnalysis`
- `/api/chat/send`
- `/api/articleFile/enterAiRead`

当前实现：

- 打开文档时先确保生成解析结果与 document memory
- 问答时基于 chunk 检索，而不是直接全文问答
- 回答中支持 citation 返回
- 返回章节导航、主题、实体等后端数据

新增接口：

- `/api/chat/explainPassage`

用于对选中文本做局部解释，输入是选段文本，后端会结合：

- 当前 passage
- 检索到的相关 chunk
- 章节摘要
- document memory

生成解释结果和引用信息。

### 4. 历史记录与文档管理

- 单文档摘要历史
- 多文档分析历史
- AI 阅读记录
- 文件列表、筛选、预览

旧历史页面和接口保持可用。

## 当前后端核心架构

### Document Ingestion / Parsing Layer

核心类：

- [DocumentIngestionService](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/DocumentIngestionService.java)
- [DocumentParseOrchestrator](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/DocumentParseOrchestrator.java)
- [DocumentStructureBuilder](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/DocumentStructureBuilder.java)
- [ChunkingStrategy](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/ChunkingStrategy.java)

职责：

- 文件上传
- COS 存储
- Moonshot/Kimi 正文抽取
- 文本清洗
- section 识别
- chunk 切分
- offset / pageNo 近似映射

### Long Document Understanding Layer

核心类：

- [LongDocumentSummaryWorkflowService](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/LongDocumentSummaryWorkflowService.java)
- [StructuredJsonOutputService](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/StructuredJsonOutputService.java)
- [ChatPromptFactory](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/ChatPromptFactory.java)

职责：

- chunk summary
- section summary
- document memory
- abstract / outline / mindmap 独立生成
- summary rewrite
- JSON parse / repair
- job 状态记录

### Multi-Document Analysis Layer

核心类：

- [MultiFileAnalysisWorkflowService](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/MultiFileAnalysisWorkflowService.java)

职责：

- DocumentProfile 读取
- 维度推荐
- 多文档 comparison section 生成
- 最终 Markdown 报告生成
- 新旧存储兼容

### Reading Assistant Layer

核心类：

- [AiReadWorkflowService](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/AiReadWorkflowService.java)
- [ReadingAssistantService](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/ReadingAssistantService.java)
- [RetrievalService](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/RetrievalService.java)
- [CitationAssembler](./AbstractGPT-backend/src/main/java/com/yupi/springbootinit/service/chat/CitationAssembler.java)

职责：

- retrieval-based QA
- citation 组装
- passage explanation
- 章节 / 主题 / 实体导航支持

## 数据表

旧表仍然保留，新增的长文档相关表见：

- [AbstractGPT-backend/sql/long_document_upgrade.sql](./AbstractGPT-backend/sql/long_document_upgrade.sql)

新增表包括：

- `parsed_document`
- `document_section`
- `document_chunk`
- `chunk_summary`
- `section_summary`
- `document_memory`
- `summary_job`
- `multi_doc_analysis_task`
- `multi_doc_analysis_task_file`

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

说明：

- 默认端口：`8101`
- 默认 context-path：`/api`

3. 启动后端

在 `AbstractGPT-backend` 目录执行：

```bash
./mvnw clean package
java -jar target/AbstractGPT-backend-0.0.1-SNAPSHOT.jar
```

或使用 Dockerfile：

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
└── README.md
```

## 测试

当前补充了部分核心测试：

- [SummaryResponseParserTest](./AbstractGPT-backend/src/test/java/com/yupi/springbootinit/service/chat/SummaryResponseParserTest.java)
- [ModelResolverTest](./AbstractGPT-backend/src/test/java/com/yupi/springbootinit/service/chat/ModelResolverTest.java)
- [AiReadWorkflowServiceTest](./AbstractGPT-backend/src/test/java/com/yupi/springbootinit/service/chat/AiReadWorkflowServiceTest.java)
- [DocumentStructureBuilderTest](./AbstractGPT-backend/src/test/java/com/yupi/springbootinit/service/chat/DocumentStructureBuilderTest.java)
- [ChunkingStrategyTest](./AbstractGPT-backend/src/test/java/com/yupi/springbootinit/service/chat/ChunkingStrategyTest.java)

建议在本地有 JDK 17 的环境里执行：

```bash
cd AbstractGPT-backend
./mvnw test
```

## 当前边界

这次重构重点解决的是“主链路从 demo 风格走向可扩展的长文档 workflow”，但仍有边界：

- 结构化解析目前是基于抽取后纯文本的规则式 section / chunk 解析，不是版面级 PDF parser
- 检索当前主要是轻量 keyword-style retrieval，还不是完整向量检索 + rerank
- `pageNo` 当前是近似映射，不是 PDF 原生页码定位
- 旧的 `SummaryResponseParser` 和 `@@@@@@` 兼容逻辑仍保留在仓库里，但已不再是主链路核心协议

## 截图

项目截图仍可参考 `README.assets/` 中的页面效果，前端页面与交互入口基本保持不变，后端主链路已升级为新的实现。
