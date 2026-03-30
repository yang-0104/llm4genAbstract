-- 长文档摘要 / 多文档分析升级脚本
-- 与现有 create_table.sql 配合使用

use abstract_gpt;

create table if not exists parsed_document
(
    id           bigint auto_increment comment 'id' primary key,
    file_id      bigint                             null comment '关联文件 id',
    text_id      bigint                             null comment '关联文本 id',
    title        text                               null comment '标题',
    source_type  varchar(32)                        null comment '来源类型(file/text)',
    raw_text     longtext                           null comment '原始文本',
    cleaned_text longtext                           null comment '清洗后文本',
    total_tokens int                                null comment '总 token 估算',
    parse_status varchar(32)                        not null comment '解析状态',
    create_time  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '解析后的文档';

create table if not exists document_section
(
    id                bigint auto_increment comment 'id' primary key,
    document_id       bigint                             not null comment '文档 id',
    parent_section_id bigint                             null comment '父章节 id',
    heading           text                               null comment '章节标题',
    level             int                                null comment '章节层级',
    order_no          int                                null comment '顺序',
    start_offset      int                                null comment '起始偏移',
    end_offset        int                                null comment '结束偏移',
    page_no           int                                null comment '页码',
    summary_status    varchar(32)                        null comment '摘要状态',
    create_time       datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '文档章节';

create table if not exists document_chunk
(
    id               bigint auto_increment comment 'id' primary key,
    document_id      bigint                             not null comment '文档 id',
    section_id       bigint                             null comment '章节 id',
    chunk_index      int                                not null comment 'chunk 序号',
    text             longtext                           not null comment 'chunk 文本',
    token_count      int                                null comment 'token 估算',
    page_no          int                                null comment '页码',
    start_offset     int                                null comment '起始偏移',
    end_offset       int                                null comment '结束偏移',
    embedding_status varchar(32)                        null comment '向量状态',
    summary_status   varchar(32)                        null comment '摘要状态',
    create_time      datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '文档切片';

create table if not exists chunk_summary
(
    id               bigint auto_increment comment 'id' primary key,
    chunk_id         bigint                             not null comment 'chunk id',
    short_summary    text                               null comment '简短摘要',
    keywords_json    text                               null comment '关键词 json',
    entities_json    longtext                           null comment '实体 json',
    facts_json       longtext                           null comment '事实 json',
    source_reference text                               null comment '来源引用',
    status           varchar(32)                        not null comment '状态',
    create_time      datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time      datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment 'chunk 级摘要';

create table if not exists section_summary
(
    id             bigint auto_increment comment 'id' primary key,
    section_id     bigint                             not null comment '章节 id',
    summary        longtext                           null comment '章节摘要',
    outline_json   longtext                           null comment '章节大纲 json',
    keywords_json  text                               null comment '关键词 json',
    entities_json  longtext                           null comment '实体 json',
    status         varchar(32)                        not null comment '状态',
    create_time    datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time    datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '章节级摘要';

create table if not exists document_memory
(
    id                  bigint auto_increment comment 'id' primary key,
    document_id         bigint                             not null comment '文档 id',
    short_summary       text                               null comment '短摘要',
    long_summary        longtext                           null comment '长摘要',
    global_outline_json longtext                           null comment '全局大纲 json',
    themes_json         longtext                           null comment '主题 json',
    entity_cards_json   longtext                           null comment '实体卡片 json',
    timeline_json       longtext                           null comment '时间线 json',
    relation_graph_json longtext                           null comment '关系图 json',
    status              varchar(32)                        not null comment '状态',
    create_time         datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time         datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '文档全局记忆';

create table if not exists summary_job
(
    id                   bigint auto_increment comment 'id' primary key,
    document_id          bigint                             null comment '文档 id',
    job_type             varchar(64)                        not null comment '任务类型',
    status               varchar(32)                        not null comment '状态',
    stage                varchar(64)                        null comment '阶段',
    progress             int                                null comment '进度',
    error_message        text                               null comment '错误信息',
    retry_count          int      default 0                 not null comment '重试次数',
    payload_json         longtext                           null comment '任务参数快照',
    result_snapshot_json longtext                           null comment '结果快照',
    started_at           datetime                           null comment '开始时间',
    finished_at          datetime                           null comment '结束时间',
    create_time          datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time          datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '长任务状态表';

create table if not exists multi_doc_analysis_task
(
    id                      bigint auto_increment comment 'id' primary key,
    user_id                 bigint                             not null comment '用户 id',
    session_id              varchar(64)                        null comment '会话 id',
    status                  varchar(32)                        not null comment '状态',
    progress                int                                null comment '进度',
    selected_dimensions_json longtext                          null comment '已选维度 json',
    structured_result_json  longtext                           null comment '结构化结果 json',
    final_markdown          longtext                           null comment '最终 markdown',
    error_message           text                               null comment '错误信息',
    create_time             datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time             datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '多文档分析任务';

create table if not exists multi_doc_analysis_task_file
(
    id          bigint auto_increment comment 'id' primary key,
    task_id     bigint                             not null comment '任务 id',
    document_id bigint                             not null comment '文档 id',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间'
) comment '多文档分析任务-文档关系';
