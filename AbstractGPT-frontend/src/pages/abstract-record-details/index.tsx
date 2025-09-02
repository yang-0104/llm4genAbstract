import { useLocation } from '@umijs/max';
import { Button, Card, Col, Descriptions, Divider, Drawer, message, Row } from 'antd';
import type { FC } from 'react';
import React, { useEffect, useState } from 'react';
import dayjs from 'dayjs';
import { CopyOutlined } from '@ant-design/icons';
import ReactMarkdown from 'react-markdown';
import { MindMap } from '@ant-design/charts';
import Mobi from '@mobi-aliyun/runtime-embed-react';

// 将JSON数据声明为常量
// 将JSON数据声明为常量
const DEFAULT_DATA = {
  id: 1919015283748229121,
  fileName: "大模型.pdf",
  fileType: "application/pdf",
  fileUrl: "/uploads/8fa05f71f27449b283eca58c89365830.pdf",
  textTitle: null,
  textContent: null,
  abstractContent: "### 摘要\n本文提出了一种通过生成性预训练和判别性微调实现自然语言理解的框架。研究发现，通过对大量未标注文本进行预训练，模型能够获取丰富的世界知识和处理长距离依赖的能力，并成功迁移到诸如问题回答、语义相似度评估、蕴含判断及文本分类等任务中。实验结果表明，在12个数据集中，该方法在9个上显著超越现有技术。此外，文章还探讨了不同层数迁移的影响以及零样本行为分析，验证了Transformer架构相较于LSTM的优势。\n\n### 关键词\n生成性预训练；判别性微调；自然语言理解；Transformer；迁移学习",
  mindMap: "{\n  \"id\": \"大模型论文结构\",\n  \"children\": [\n    {\n      \"id\": \"引言\",\n      \"children\": [\n        {\n          \"id\": \"研究背景\"\n        },\n        {\n          \"id\": \"研究目标\"\n        }\n      ]\n    },\n    {\n      \"id\": \"相关工作\",\n      \"children\": [\n        {\n          \"id\": \"半监督学习在NLP中的应用\"\n        },\n        {\n          \"id\": \"无监督预训练\"\n        },\n        {\n          \"id\": \"辅助训练目标\"\n        }\n      ]\n    },\n    {\n      \"id\": \"框架\",\n      \"children\": [\n        {\n          \"id\": \"无监督预训练\"\n        },\n        {\n          \"id\": \"有监督微调\"\n        },\n        {\n          \"id\": \"任务特定输入转换\"\n        }\n      ]\n    },\n    {\n      \"id\": \"实验\",\n      \"children\": [\n        {\n          \"id\": \"设置\"\n        },\n        {\n          \"id\": \"监督微调\"\n        },\n        {\n          \"id\": \"结果\"\n        }\n      ]\n    },\n    {\n      \"id\": \"分析\",\n      \"children\": [\n        {\n          \"id\": \"迁移层数影响\"\n        },\n        {\n          \"id\": \"零样本行为\"\n        },\n        {\n          \"id\": \"消融研究\"\n        }\n      ]\n    },\n    {\n      \"id\": \"结论\"\n    }\n  ]\n}",
  outline: "# 大纲\n\n## 第一章 引言\n- 研究背景与动机\n- 研究目标与贡献\n\n## 第二章 相关工作\n- 半监督学习在自然语言处理中的应用\n  - 早期方法：基于统计特征的方法\n  - 近期方法：基于词嵌入的方法\n- 无监督预训练\n  - 图像分类中的应用\n  - 自然语言处理中的应用\n- 辅助训练目标\n  - Collobert和Weston的工作\n  - Rei的工作\n\n## 第三章 框架\n- 无监督预训练\n  - 语言建模目标\n  - Transformer架构\n- 有监督微调\n  - 微调目标\n  - 辅助目标的作用\n- 任务特定输入转换\n  - 文本蕴含\n  - 语义相似度\n  - 问题回答和常识推理\n\n## 第四章 实验\n- 设置\n  - 数据集选择\n  - 模型规格\n- 监督微调\n  - 不同任务的微调细节\n- 结果\n  - 各任务上的性能比较\n\n## 第五章 分析\n- 迁移层数影响\n  - 不同层数对性能的影响\n- 零样本行为\n  - 生成模型在未见过任务上的表现\n- 消融研究\n  - 辅助目标的作用\n  - Transformer与LSTM的对比\n\n## 第六章 结论\n- 总结研究成果\n- 对未来工作的展望",
  session_id: "1cb573c3-659b-4737-ace9-eee87f76ebdc",
  modelName: null,
  mode: "Abstract",
  wordCount: 200,
  abstractAdjustVOList: [],
  createTime: "2025-05-04T13:04:31.000+00:00"
};

const tabListNoTitle = [
  {
    key: 'abstract',
    label: '摘要',
  },
  {
    key: 'mindmap',
    label: '思维导图',
  },
  {
    key: 'headline',
    label: '大纲',
  },
];

const chartOptions = {
  type: 'boxed',
  autoFit: true,
  transforms: (prev: any[]) => [
    ...prev.filter((transform) => transform.type !== 'collapse-expand-react-node'),
    {
      ...prev.find((transform) => transform.type === 'collapse-expand-react-node'),
      enable: true,
    },
  ],
};

const Basic: FC = () => {
  const location = useLocation();
  const { data } = location.state || {};
  const [result, setResult] = useState<API.GenabstractForSingleFileVO>(DEFAULT_DATA);
  const [activeTabKey, setActiveTabKey] = useState<string>('abstract');
  const [adjustTabKeys, setAdjustTabKeys] = useState<Record<number, string>>({});

  const [selectedText, setSelectedText] = useState('');
  const [isDrawerVisible, setIsDrawerVisible] = useState(false);
  const [buttonPosition, setButtonPosition] = useState({ x: 0, y: 0, visible: false });

  useEffect(() => {
    setResult(data || DEFAULT_DATA);
    document.addEventListener('mouseup', handleTextSelection);
    return () => {
      document.removeEventListener('mouseup', handleTextSelection);
    };
  }, [data]);

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
    message.success('已复制到剪贴板');
  };

  const handleTabChange = (key: string, index?: number) => {
    if (index !== undefined) {
      setAdjustTabKeys((prev) => ({
        ...prev,
        [index]: key,
      }));
    } else {
      setActiveTabKey(key);
    }
  };

  const handleTextSelection = () => {
    const selection = window.getSelection();
    if (selection && selection.toString().trim() !== '') {
      const range = selection.getRangeAt(0);
      const rect = range.getBoundingClientRect();
      setSelectedText(selection.toString());
      setButtonPosition({
        x: rect.left - 10,  // 
        y: rect.top + window.scrollY - 40,   // 向上偏移
        visible: true
      });
    } else {
      setSelectedText('');
      setButtonPosition(prev => ({ ...prev, visible: false }));
    }
  };

  return (
    <div>
      {buttonPosition.visible && (
        <Button
          type="primary"
          size="small"
          style={{
            position: 'absolute',
            left: `${buttonPosition.x}px`,
            top: `${buttonPosition.y}px`,
            zIndex: 1000
          }}
          onClick={() => {
            setIsDrawerVisible(true)
          }}
        >
          解释
        </Button>
      )}
      <Drawer
        title="AI助手"
        placement="right"
        onClose={() => setIsDrawerVisible(false)}
        open={isDrawerVisible}
        bodyStyle={{ padding: 0, margin: 0 }}
      >
        <Mobi
          src="https://runtime.mobiapp.cloud/174861027212666/apps/174866134069168/"
          data={{ Prompt: selectedText }}
        />
      </Drawer>
      <Card bordered={false}>
        <Row gutter={16}>
          {/* 左侧信息列 */}
          <Col span={12}>
            <Descriptions
              title="基本信息"
              column={1}
              style={{ marginBottom: 32 }}
              labelStyle={{ paddingLeft: '50px' }}
            >
              <Descriptions.Item label="文档名称">
                {result?.fileName ?? result?.textTitle ?? '-'}
              </Descriptions.Item>
              <Descriptions.Item label="模型名称">{result?.modelName || '-'}</Descriptions.Item>
              <Descriptions.Item label="预期字数">{result?.wordCount || '-'}</Descriptions.Item>
              <Descriptions.Item label="模式">{result?.mode || '-'}</Descriptions.Item>
              <Descriptions.Item label="文件预览">
                {result?.fileUrl ? (
                  <a href={result.fileUrl + "?ci-process=doc-preview&dstType=html"} target="_blank" rel="noopener noreferrer">
                    {result.fileUrl}
                  </a>
                ) : (
                  '-'
                )}
              </Descriptions.Item>
              <Descriptions.Item label="文件下载"> <a href={result.fileUrl} target="_blank" rel="noopener noreferrer">
                点击下载
              </a></Descriptions.Item>
            </Descriptions>
          </Col>
          <Col span={12} style={{
            display: 'flex',
            justifyContent: 'center',
            alignItems: 'center',
            height: 400, // 固定高度
            overflow: 'hidden' // 空间不足时截断
          }}>
            <Descriptions labelStyle={{ paddingRight: '50px' }}>
              <Descriptions.Item label="预览">
                {result?.fileUrl ? (
                  <img
                    alt="文档预览图"
                    src={result.fileUrl + "?ci-process=doc-preview&dstType=jpg&page=1"}
                    style={{
                      width: 250,
                      maxHeight: 400,
                      objectFit: 'contain',
                      border: '1px solid #f0f0f0',
                      borderRadius: 4,
                    }}
                  />
                ) : (
                  <div style={{
                    maxHeight: 400,
                    overflow: 'hidden',
                    textOverflow: 'ellipsis',
                    display: '-webkit-box',
                    WebkitLineClamp: 10, // 限制显示行数
                    WebkitBoxOrient: 'vertical',
                    fontSize: 16, // 设置字体大小（单位：px）
                    lineHeight: 2, // 可选：调整行高，使文字更易读
                  }}>
                    {result?.textContent}
                  </div>
                )}
              </Descriptions.Item>



            </Descriptions>

          </Col>
        </Row>
        <Divider style={{ marginBottom: 32 }} />
        <Descriptions title="生成结果" style={{ marginBottom: 32 }}>
          <Descriptions.Item label="创建时间">
            {result?.createTime ? dayjs(result.createTime).format('YYYY-MM-DD HH:mm:ss') : '暂无'}
          </Descriptions.Item>
        </Descriptions>
        <Card
          style={{
            height: 300,
            display: "flex",
            flexDirection: "column",
          }}
          styles={{
            body: {
              flex: 1,
              overflowY: "scroll",
              padding: "16px",
            }
          }}
          tabList={tabListNoTitle}
          activeTabKey={activeTabKey}
          tabBarExtraContent={
            <Button
              type="text"
              icon={<CopyOutlined />}
              onClick={() => copyToClipboard(result?.abstractContent || '')}
            />
          }
          onTabChange={(key: string) => handleTabChange(key)}
          tabProps={{
            size: 'large',
          }}
        >
          {activeTabKey === 'abstract' && (
            <ReactMarkdown>{result?.abstractContent || ''}</ReactMarkdown>
          )}
          {activeTabKey === 'mindmap' && (
            <MindMap {...chartOptions} data={JSON.parse(result?.mindMap || "{}")} />
          )}
          {activeTabKey === 'headline' && (
            <ReactMarkdown>{result?.outline || ''}</ReactMarkdown>
          )}
        </Card>
        <Divider style={{ marginBottom: 32 }} />

        <Descriptions title="摘要结果微调" />

        {result?.abstractAdjustVOList?.map((adjustItem, index) => (
          <div className='abstract-adjust' key={index}>
            <Descriptions style={{ marginBottom: 32 }}>
              <Descriptions.Item label="创建时间">
                {adjustItem?.createTime ? dayjs(adjustItem?.createTime).format('YYYY-MM-DD HH:mm:ss') : '暂无'}
              </Descriptions.Item>
              <Descriptions.Item label="Prompt">
                {adjustItem?.prompt || '暂无'}
              </Descriptions.Item>
            </Descriptions>
            <Card
              style={{
                height: 300,
                display: "flex",
                flexDirection: "column",
              }}
              styles={{
                body: {
                  flex: 1,
                  overflowY: "scroll",
                  padding: "16px",
                }
              }}
              tabList={tabListNoTitle}
              activeTabKey={adjustTabKeys[index] || 'abstract'}
              tabBarExtraContent={
                <Button
                  type="text"
                  icon={<CopyOutlined />}
                  onClick={() => copyToClipboard(adjustItem?.abstractContent || '')}
                />
              }
              onTabChange={(key: string) => handleTabChange(key, index)}
              tabProps={{
                size: 'large',
              }}
            >
              {adjustTabKeys[index] === 'abstract' && (
                <ReactMarkdown>{adjustItem?.abstractContent || ''}</ReactMarkdown>
              )}
              {adjustTabKeys[index] === 'mindmap' && (
                <MindMap {...chartOptions} data={JSON.parse(adjustItem?.mindMap || "{}")} />
              )}
              {adjustTabKeys[index] === 'headline' && (
                <ReactMarkdown>{adjustItem?.outline || ''}</ReactMarkdown>
              )}
            </Card>
            <Divider style={{ marginBottom: 32 }} />
          </div>
        ))}
      </Card>
    </div>
  );
};

export default Basic;