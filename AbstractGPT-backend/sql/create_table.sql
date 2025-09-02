# 数据库初始化
#
#

-- 创建库
create database if not exists abstract_gpt;

-- 切换库
use abstract_gpt;

-- 用户表
create table if not exists user
(
    id               bigint auto_increment comment 'id' primary key,
    userAccount      varchar(256)                           not null comment '账号',
    userPassword     varchar(512)                           not null comment '密码',
    userName         varchar(256)                           null comment '用户昵称',
    userAvatar       varchar(1024)                          null comment '用户头像',
    userEmail        varchar(128)                           null comment '用户邮箱',
    userIntroduction text                                   null comment '用户简介',
    userRole         varchar(256) default 'user'            not null comment '用户角色：user/admin',
    createTime       datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime       datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete         tinyint      default 0                 not null comment '是否删除',
    index idx_userAccount (userAccount)
) comment '用户' collate = utf8mb4_unicode_ci;

-- 图表表
create table if not exists chart
(
    id         bigint auto_increment comment 'id' primary key,
    goal       text                               null comment '分析目标',
    name       varchar(128)                       null comment '图表名称',
    chartDate  text                               null comment '图表数据',
    chartType  text                               null comment '图表类型',
    genChart   text                               null comment '生成的图表数据',
    genResult  text                               null comment '生成的总结',
    userId     bigint comment '用户ID',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除'
) comment '图表信息表' collate = utf8mb4_unicode_ci;

-- 传入文本文章表
create table if not exists input_Article_text
(
    id         bigint auto_increment comment 'id' primary key,
    title      text                               null comment '标题(可选)',
    content    text                               null comment '文章内容',
    userId     bigint comment '用户ID',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除'
) comment '传入文本文章表' collate = utf8mb4_unicode_ci;

-- 文档表
create table if not exists article_file
(
    id         bigint auto_increment comment 'id' primary key,
    kimiId     varchar(128)                       null comment 'kimiId',
#     aiReadId   bigint                             null comment 'AI阅读Id',
    name       text                               null comment '文档名称',
    type       text                               null comment '文件类型',
    size       text                               null comment '文件大小',
    fileurl    varchar(255)                       null comment '文件url',
    userId     bigint comment '用户ID',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除'
) comment '传入文本文章表' collate = utf8mb4_unicode_ci;

-- AI阅读记录表
create table if not exists ai_read_record
(
    id         bigint auto_increment comment 'id' primary key,
    userId     bigint comment '用户ID',
    fileId     bigint                             not null comment 'fileId',
    session_id varchar(64)                        not null comment '会话id',
    message    text                               null comment '消息内容',
    status     text                               null comment '会话角色(ai/local)',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment 'AI阅读记录表' collate = utf8mb4_unicode_ci;

-- 单文档摘要生成结果表
create table if not exists result_for_single_file
(
    id              bigint auto_increment comment 'id' primary key,
    abstractContent text                               null comment '摘要内容',
    mindMap         text                               null comment '思维导图',
    outline         text                               null comment '大纲',
    createTime      datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '单文档摘要生成结果表' collate = utf8mb4_unicode_ci;

-- 单文档摘要生成记录表
create table if not exists genAbstract_for_single_file
(
    id           bigint auto_increment comment 'id' primary key,
    userId       bigint comment '用户ID',
    fileId       bigint comment '上传文件Id',
    textId       bigint comment '上传文本Id',
    session_id   varchar(64)                        not null comment '会话id',
#     adjustId     bigint comment '摘要调整Id',
    resultId     bigint                             not null comment 'resultId',
    modelId      bigint comment '模型Id',
    mode         varchar(16)                        null comment '模式',
    wordCount    int                                null comment '字数',
    isDeepSearch int                                null comment '是否深度搜索',
    isInternet   int                                null comment '是否联网',
    token        int                                null comment 'token数',
    createTime   datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '单文档摘要生成记录表' collate = utf8mb4_unicode_ci;

-- 摘要调整表
create table if not exists adjust_for_abstract
(
    id            bigint auto_increment comment 'id' primary key,
    genAbstractId bigint comment '单文档摘要Id',
    prompt        text                               null comment '调整指令',
    resultId      bigint                             not null comment 'resultId',
    createTime    datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '摘要调整表' collate = utf8mb4_unicode_ci;

-- 大模型表
create table if not exists model
(
    id               bigint auto_increment comment 'id' primary key,
    userId           bigint comment '用户ID',
    name             text                               null comment '模型名称',
    description      text                               null comment '模型描述',
    url              text                               null comment '模型描述地址',
    icon_url         text                               null comment '模型图标地址',
    temperature      float                              null comment '模型温度',
    top_p            float                              null comment '核采样的概率阈值，控制模型生成文本的多样性。',
    top_k            int                                null comment '生成过程中采样候选集的大小',
    presence_penalty float                              null comment '控制模型生成文本时的内容重复度',
    seed             int                                null comment '随机种子',
    stop             text                               null comment '生成过程中使用的停止标记',
    max_tokens       int                                null comment '模型生成的最大token数',
    input_tokens     int                                null comment '输入的token数',
    output_tokens    int                                null comment '输出的token数',
    total_tokens     int                                null comment '总token数',
    createTime       datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '大模型表' collate = utf8mb4_unicode_ci;

-- 多文档摘要生成记录表
create table if not exists genAbstract_for_multi_file
(
    id         bigint auto_increment comment 'id' primary key,
    userId     bigint comment '用户ID',
    fileId     bigint comment '上传文件Id',
    fileName   text                               null comment '文件名称',
    session_id varchar(64)                        not null comment '会话id',
    items      text                               not null comment '分析项目',
    result     text                               not null comment '分析结果',
    token      int                                null comment 'token数',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '多文档摘要生成记录表' collate = utf8mb4_unicode_ci;

