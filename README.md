# 基于大模型的文档摘要生成系统

## 📌 项目概述

随着全球数字化文本数据指数级增长，信息过载问题日益突出，传统基于规则或统计的摘要方法（如 TextRank、LSA）难以处理复杂语境下的信息提取需求。本项目是一款基于大语言模型的**文档摘要生成系统**，旨在为用户提供高效、精准、灵活的文档核心内容提取工具，适用于学术论文总结、商业报告分析、新闻聚合等场景。

系统采用前后端分离架构，集成主流大模型能力与RAG技术，支持单 / 多文档处理、自定义摘要参数、交互式优化等核心功能，有效弥补通用大模型在垂直文档摘要场景的适配性不足问题。

![image-20250909155401832](./README2.assets/image-20250909155401832.png)

## 🛠️ 技术栈

### 前端技术

- **框架**: React + Umi + Ant Design Pro
- **可视化**: Ant Design Charts 、 Ant Design X、Ant Design、React-Markdown
- **文档预览**: 腾讯云数据万象服务

### 后端技术

- **核心框架**: SpringBoot 2.7.x
- **ORM**: MyBatis-Plus
- **文件存储**: 腾讯云COS + Mysql8
- **AI集成**: 阿里百炼平台API + LangChain4J、(多端低代码开发平台）
- **API 文档生成：**Swagger+Open API

### 大模型服务

**阿里百炼平台 ：**统一 API 框架，支持通义千问、DeepSeek 等多模型调用，简化模型集成与维护

**Kimi 大模型** ：预处理上传文件，实现格式规范化、内容提取、关键信息标注，优化输入数据质量

**LangChain4J ：**Java 版 RAG 框架，构建检索增强生成逻辑，提升摘要准确性与语义相关性

**text-embedding-v3 ：**通义千问嵌入模型，将文本转换为高维向量，支撑语义检索

**bge-reranker-v2-m3 ：**本地部署重排序模型，优化检索结果顺序，提升上下文对齐度

## 🚀 功能特性

### 1.**单文档摘要生成**

支持 PDF/Word/Markdown 等多格式上传 / 文本输入；自定义摘要长度、模型类型、参数（深度思考 / 联网搜索）；输出摘要 + 思维导图 + 文档大纲，支持用户输入指令调整摘要结果

<img src="./README2.assets/image-20250910012114078.png" alt="image-20250910012114078" style="zoom:150%;" />

![image-20250910012632710](./README2.assets/image-20250910012632710.png)



![image-20250910012645118](./README2.assets/image-20250910012645118.png)

![image-20250910012619820](./README2.assets/image-20250910012619820.png)

### **2.多文档对比分析**

批量上传 / 选择文档；自动分析文档关联性与差异；推荐分析角度（如技术栈对比、创新点）；生成结构化对比报告

![image-20250910013018971](./README2.assets/image-20250910013018971.png)

![image-20250910013033458](./README2.assets/image-20250910013033458.png)

![image-20250910013049815](./README2.assets/image-20250910013049815.png)

![image-20250910013059602](./README2.assets/image-20250910013059602.png)

![image-20250910013121524](./README2.assets/image-20250910013121524.png)

![image-20250910013143556](./README2.assets/image-20250910013143556.png)

### 3.AI 阅读辅助

双栏式交互界面（文档预览 + 智能问答）；支持选段解释、自由提问；基于 Markdown 渲染结构化答案

![image-20250910014846758](./README2.assets/image-20250910014846758.png)

![image-20250910014856393](./README2.assets/image-20250910014856393.png)

![image-20250910014906322](./README2.assets/image-20250910014906322.png)

### 4.历史记录管理

完整记录单 / 多文档摘要、AI 会话历史；支持按时间 / 关键词 / 文件类型检索；支持结果复制 / 下载（Markdown 格式）

![image-20250910015551795](./README2.assets/image-20250910015551795.png)

![image-20250910015604625](./README2.assets/image-20250910015604625.png)

![image-20250910015620937](./README2.assets/image-20250910015620937.png)

![image-20250910015639116](./README2.assets/image-20250910015639116.png)

### 5.文档管理

多格式文档批量上传 / 筛选 / 预览；腾讯云存储保障文件安全；关联摘要生成 / AI 阅读功能入口

![image-20250910015752382](./README2.assets/image-20250910015752382.png)

### 6.大模型管理

支持多模型切换（DeepSeek/Qwen/Kimi 等）；自定义模型参数（temperature/top_p/max_tokens）；监控 Token 使用情况

![image-20250910015806866](./README2.assets/image-20250910015806866.png)

![image-20250910015820633](./README2.assets/image-20250910015820633.png)

![image-20250910015832493](./README2.assets/image-20250910015832493.png)

## 🖥️ 部署指南

### 环境要求

- JDK 17+
- MySQL 8.0+
- Node.js 16+
- 阿里云/腾讯云API密钥

### 后端部署

1. **环境准备**

- 安装 JDK 17 及以上版本
- 安装 Maven 3.6 及以上版本
- 配置好数据库（如 MySQL），并导入 `sql/create_table.sql` 初始化表结构

2. **修改配置**

编辑 `src/main/resources/application.yml`，根据实际情况填写数据库连接、端口、阿里云、腾讯云秘钥等信息

3.**构建并运行项目**

在项目根目录下执行：

`./mvnw clean package`

构建完成后，运行：

`java -jar target/*.jar`（默认端口为 8080，可在配置文件中修改）。

4. **验证服务**

访问 `http://localhost:8080`，确认服务启动成功。

### 前端部署

1. 安装依赖
    ```bash
    pnpm install
    # 或
    npm install
    ```
2. 配置环境变量（如有 .env 文件需求，可参考 .env.example）
    ```bash
    cp .env.example .env
    # 根据实际情况修改 .env
    ```
3. 启动开发服务器
    ```bash
    pnpm dev
    # 或
    npm run dev
    ```
4. 构建生产环境
    ```bash
    pnpm build
    # 或
    npm run build
    ```
5. 部署 dist 目录到 Web 服务器（如 Nginx、静态托管平台等）

## 📂 项目结构

### 前端

```bash
AbstractGPT-frontend/
├── ...工程配置文件（略）
├── config/
│   └── ...（略）
├── public/
│   └── ...（略）
├── src/
│   ├── components/
│   │   ├── Footer/
│   │   ├── HeaderDropdown/
│   │   └── RightContent/
│   ├── locales/
│   │   └── ...（多语言，略）
│   ├── pages/
│   │   ├── Welcome.tsx           # 欢迎页
│   │   ├── Admin.tsx             # 管理后台
│   │   ├── abstract-record/      # 摘要记录列表
│   │   ├── abstract-record-details/ # 摘要详情
│   │   ├── multi-abstract-record-details/ # 多文档摘要详情
│   │   ├── multi-analysis/       # 多文档分析
│   │   ├── multi-analysis-result/# 多文档分析结果
│   │   ├── advanced-analysis/    # 高级分析
│   │   ├── GenAI/                # AI 生成相关
│   │   ├── filelist/             # 文件列表
│   │   ├── fileupload/           # 文件上传
│   │   ├── result/               # 摘要结果展示
│   │   ├── user/                 # 用户中心
│   │   └── ...（其他页面略）
│   └── services/
│       ├── AbstractGPT/          # 摘要相关接口
│       ├── ...（其他服务略）
├── tests/
│   └── ...（略）
├── types/
│   └── ...（略）
└── cache/
    └── ...（略）
```



### **后端**

```bash
AbstractGPT-backend/
├── .gitignore
├── Dockerfile
├── fileContentFromKimi.json
├── mvnw / mvnw.cmd
├── pom.xml
├── README.md
├── doc/
│   └── swagger.png
├── sql/
│   ├── create_table.sql
│   └── post_es_mapping.json
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/yupi/springbootinit/
│   │   │       ├── MainApplication.java
│   │   │       ├── annotation/         # 注解
│   │   │       ├── aop/                # AOP拦截器
│   │   │       ├── common/             # 通用响应、请求等
│   │   │       ├── config/             # 配置类
│   │   │       ├── constant/           # 常量
│   │   │       ├── controller/         # 控制器
│   │   │       ├── esdao/              # ES相关
│   │   │       ├── exception/          # 异常处理
│   │   │       ├── generate/           # 生成相关
│   │   │       ├── job/                # 定时任务
│   │   │       ├── manager/            # 管理类
│   │   │       ├── mapper/             # MyBatis映射
│   │   │       ├── model/              # 实体类
│   │   │       ├── service/            # 业务服务
│   │   │       └── utils/              # 工具类
│   │   └── resources/
│   │       ├── application.yml / application-prod.yml / application-test.yml
│   │       ├── banner.txt
│   │       ├── mapper/                 # MyBatis XML
│   │       ├── META-INF/
│   │       ├── templates/              # 代码模板
│   │       └── 其他资源文件
│   └── test/
│       └── java/
│           └── com/yupi/springbootinit/
│               ├── MainApplicationTests.java
│               ├── manager/
│               ├── mapper/
│               ├── service/
│               └── utils/
```

