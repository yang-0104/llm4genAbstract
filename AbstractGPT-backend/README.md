# AbstractGPT Backend

## 简介

这是项目的 Spring Boot 后端，负责以下核心能力：

- 文档上传与接入
- COS 存储
- Moonshot / Kimi 正文抽取
- 单文档层级式摘要
- 多文档对比分析
- AI 阅读 / 问答
- SSE 推送
- MySQL 持久化

## 运行环境

- Java 17
- Maven 3.9+
- MySQL 8

## 数据库初始化

依次执行：

```sql
sql/create_table.sql
sql/long_document_upgrade.sql
```

## 关键配置

`src/main/resources/application.yml` 支持通过环境变量覆盖：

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
- `APP_EXPERIMENTAL_AGENT_APP_ID`

## 启动方式

```bash
./mvnw clean package
java -jar target/AbstractGPT-backend-0.0.1-SNAPSHOT.jar
```

默认：

- 端口：`8101`
- context-path：`/api`

## 核心模块

### 文档接入

- `service/chat/DocumentIngestionService`
- `service/chat/adapter/CosStorageGateway`
- `service/chat/adapter/MoonshotDocumentGateway`

### 文档解析与长摘要

- `service/chat/DocumentParseOrchestrator`
- `service/chat/DocumentStructureBuilder`
- `service/chat/ChunkingStrategy`
- `service/chat/LongDocumentSummaryWorkflowService`
- `service/chat/StructuredJsonOutputService`

### 多文档分析

- `service/chat/MultiFileAnalysisWorkflowService`

### AI 阅读

- `service/chat/AiReadWorkflowService`
- `service/chat/ReadingAssistantService`
- `service/chat/RetrievalService`
- `service/chat/CitationAssembler`

## 核心接口

- `/api/chat/start/fromFile`
- `/api/chat/start/fromText`
- `/api/chat/sendForAdjust`
- `/api/chat/start/fromMultiFile`
- `/api/chat/get/analysisItems`
- `/api/chat/start/fromAnalysisItems`
- `/api/chat/start/AdvancedAnalysis`
- `/api/chat/send`
- `/api/articleFile/enterAiRead`
- `/api/chat/explainPassage`

## 核心数据表

- `parsed_document`
- `document_section`
- `document_chunk`
- `chunk_summary`
- `section_summary`
- `document_memory`
- `summary_job`
- `multi_doc_analysis_task`
- `multi_doc_analysis_task_file`

## 测试

建议在本地执行：

```bash
./mvnw test
```

重点测试位于：

- `src/test/java/com/yupi/springbootinit/service/chat/`
