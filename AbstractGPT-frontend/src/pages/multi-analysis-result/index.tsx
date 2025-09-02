import React, { useEffect, useState } from 'react';
import { Alert, Button, Card, Cascader, CascaderProps, Col, ConfigProvider, Descriptions, Divider, Form, Input, InputNumber, InputNumberProps, message, Row, Select, Slider, Space, Spin, Steps, Switch, Tabs, theme, Upload } from 'antd';
import TextArea from 'antd/es/input/TextArea';
import { AntDesignOutlined, CoffeeOutlined, CopyOutlined, FireOutlined, InboxOutlined, SmileOutlined, } from '@ant-design/icons';
import { DefaultOptionType } from 'antd/es/select';
import ReactMarkdown from 'react-markdown';//引入
import { Prompts, PromptsProps, Sender } from '@ant-design/x';
import { sendMessageUsingPost, startFileAnalysisFromFileUsingPost, startFileAnalysisFromTextUsingPost, sendMessageForAdjustUsingPost } from '@/services/AbstractGPT/chatController';
import { Navigate, request, useLocation, useNavigate } from '@umijs/max';
import useStyle from './style.style';
import { MindMap } from '@ant-design/charts';
import AbstractGPT from '@/services/AbstractGPT';
import { ProList } from '@ant-design/pro-components';
import remarkGfm from 'remark-gfm';
import Analysis from '../dashboard/analysis';
import { set } from 'lodash';

async function getAnalysisItemsUsingPost(body: number[], options?: { [key: string]: any }) {
  return request<API.BaseResponseGenAbstractForMultiFileItemResponseVO_>(
    '/api/chat/get/analysisItems',
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      data: body,
      ...(options || {}),
    },
  );
}

/** startFileAnalysisFromAnalysisItems POST /api/chat/start/fromAnalysisItems */
async function startFileAnalysisFromAnalysisItemsUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.startFileAnalysisFromAnalysisItemsUsingPOSTParams,
  body: API.FileAnalysisRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponse>('/api/chat/start/fromAnalysisItems', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    params: {
      ...params,
    },
    data: body,
    ...(options || {}),
  });
}

type AnalysisItem = {
  id: number | undefined;
  title: string;
  content: string;
};

type ListItemDataType = {
  abstractAdjustVOList?: API.AbstractAdjustVO[];
  abstractContent?: string; // 
  createTime?: string; // search 时间
  fileId?: number;
  fileName?: string; // search 搜索
  fileType?: string; //search 选择
  fileUrl?: string; //
  id?: number | string; //      
  mindMap?: string;
  mode?: string;// search 选择
  modelName?: string;//
  outline?: string;
  session_id?: string;
  textContent?: string;
  textTitle?: string; // search 搜索
  wordCount?: number; //
  status?: 'success' | 'processing' | 'waiting'; // 新增状态字段
};
const App: React.FC = () => {
  const [ghost, setGhost] = useState<boolean>(false);
  const [genResult, setGenResult] = useState<string>('');// AI返回的结果
  const navigate = useNavigate();

  const markdownTable = ``;

  const sections: API.GenAbstractForMultiFileItemVO[] = [
    {
      title: "研究主题和方向",
      description: "文档涵盖了机器学习、自然语言处理（NLP）、深度学习模型及其优化方法等。例如，有文章讨论了过参数化神经网络的学习、低秩矩阵近似、生成对抗性再编程（WARP）、以及大型语言模型（LLM）在无监督多任务学习中的应用。"
    },
    {
      title: "关键技术与算法",
      description: "提到了多种技术如随机梯度下降（SGD）、交替最小化、Adam优化器、Layer Normalization、Transformer架构、注意力机制（Attention Mechanism）、强化学习（Reinforcement Learning）、基于规则的奖励系统、知识蒸馏、Prefix-Tuning等。"
    },
    {
      title: "实验设置与结果",
      description: "多个实验展示了不同模型和技术在特定任务上的表现，比如在GLUE基准上的性能改进、在语义文本相似性任务（STS）、问答系统（QA）、抽象摘要（abstractive summarization）等方面的应用效果。"
    },
    {
      title: "数据集和评估指标",
      description: "文档中提到了使用不同的数据集如MNLI、SQuAD、WikiSQL、SAMSum等，并采用了准确率、BLEU分数、pass@k评价标准等多种评估指标来衡量模型的表现。"
    },
    {
      title: "应用场景",
      description: "描述了这些技术和模型如何被应用于实际问题解决中，如对话摘要、结构化数据记录到文本的生成（DART）、从RDF数据生成文本、代码生成和数学问题解答等。"
    },
    {
      title: "创新点与挑战",
      description: "各文献强调了自己的创新之处，例如提出新的训练策略或模型架构，同时也指出了当前工作面临的挑战，如处理高维度输出目标时的低秩矩阵因子分解问题、模型推理能力的提升以及避免重复计算等问题。"
    }
  ];

  const [resultData, setResultData] = useState<ListItemDataType[]>([]);
  const location = useLocation();
  const { data } = location.state || {};
  const [expandedStates, setExpandedStates] = useState<Record<string, boolean>>({});
  const [AnalysisData, setAnalysisData] = useState<API.GenAbstractForMultiFileItemVO[]>();
  const [session_id, setSession_id] = useState<string>();
  const [loading, setLoading] = useState(true);
  const [selectedRowsState, setSelectedRows] = useState<API.GenAbstractForMultiFileItemVO[]>([]);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [isGenerating, setIsGenerating] = useState(false);
  const [fileIds, setFileIds] = useState<number[]>([]);

  const FirstComponent = () => <div><Spin spinning={loading}>
    <Alert
      type="info"
      message="研究主题和方向"
      description="文档涵盖了机器学习、自然语言处理（NLP）......"
      style={{ marginBottom: 16 }}
    />
    <Alert
      type="info"
      message="关键技术与算法"
      description="提到了多种技术如随机梯度下降......"
      style={{ marginBottom: 16 }}
    />
    <Alert
      type="info"
      message="实验设置与结果"
      description="多个实验展示了不同模型和技术在特定任务上的表现......"
      style={{ marginBottom: 16 }}
    />
    <Alert message="......" type="info" />
  </Spin></div>;
  const SecondComponent = () => <div><ProList<API.GenAbstractForMultiFileItemVO>
    ghost={ghost}
    itemLayout="vertical"
    rowKey="title"
    dataSource={AnalysisData}
    rowSelection={{ //行多选
      selectedRowKeys, // 绑定选中的 key
      onChange: (selectedRowKeys, selectedRows) => {
        console.log('selectedRows', selectedRows);
        setSelectedRowKeys(selectedRowKeys); // 更新选中的 key
        setSelectedRows(selectedRows);
      },
    }}
    metas={{
      title: { dataIndex: 'title' },
      description: { dataIndex: 'description' },
    }}
  >
  </ProList></div>;

  const LastComponent = () => <div>
    {isGenerating ? (<Spin tip="大约需要40-50秒左右，请耐心等待..." />) : (
      <ReactMarkdown
        key={Date.now()}
        remarkPlugins={[remarkGfm]}
        components={{
          table: ({ node, ...props }) => (
            <div className="table-container">
              <table
                style={{
                  borderCollapse: 'collapse',
                  width: '100%',
                  margin: '16px 0',
                  border: '1px solid #e0e0e0',
                  borderRadius: '4px',
                  overflow: 'hidden',
                }}
                {...props}
              />
            </div>
          ),
          tr: ({ node, ...props }) => (
            <tr
              style={{
                backgroundColor: 'var(--color-canvas-default, #ffffff)',
                borderBottom: '1px solid #e0e0e0', // 改为底部边框（关键修改）
              }}
              {...props}
            />
          ),
          th: ({ node, ...props }) => (
            <th
              style={{
                padding: '8px 12px',
                border: '1px solid #e0e0e0',
                fontWeight: 600,
                backgroundColor: 'var(--color-canvas-subtle, #f8f8f8)',
                textAlign: 'left',
              }}
              {...props}
            />
          ),
          td: ({ node, ...props }) => (
            <td
              style={{
                padding: '8px 12px',
                border: '1px solid #e0e0e0',
              }}
              {...props}
            />
          ),
        }}
      >
        {genResult || 'No content generated yet'}
      </ReactMarkdown>
    )}
  </div>;
  const steps = [
    {
      title: 'First',
      description: '等待AI生成建议',
      content: <FirstComponent />,
    },
    {
      title: 'Second',
      description: '选择AI生成建议',
      content: <SecondComponent />,
    },
    {
      title: 'Third',
      description: '等待AI生成结果',
      content: <LastComponent />,
    },
  ];
  const items = steps.map((item) => ({ key: item.title, title: item.title, description: item.description }));
  const [current, setCurrent] = useState(0);
  const { token } = theme.useToken();
  const contentStyle: React.CSSProperties = {
    // lineHeight: '560px',
    // textAlign: 'center',
    color: token.colorTextTertiary,
    backgroundColor: token.colorFillAlter,
    borderRadius: token.borderRadiusLG,
    // border: `1px dashed ${token.colorBorder}`,
    marginTop: 26,
  };

  const next = () => {
    setCurrent(current + 1);
  };
  const prev = () => {
    setCurrent(current - 1);
  };


  useEffect(() => {
    console.log('data', data);
    setResultData(data || []);
    setAnalysisData(sections);
  }, [data]);

  useEffect(() => {
    console.log('resultData', resultData);
    const fileIds = resultData.map(item => item.fileId);
    setFileIds(fileIds)
    console.log('fileIds', fileIds);
    const fetchData = async () => {
      if (resultData.length > 0) {
        if (fileIds.length > 0) {
          const res = await getAnalysisItemsUsingPost(fileIds);
          setAnalysisData(res.data?.items)
          console.log(AnalysisData);
          setSession_id(res.data?.session_id)
          console.log(session_id);
          setLoading(false)
          setCurrent(1)
        }
        else {
          console.log('文件ID获取失败')
        }
      }
    };
    fetchData();
    setAnalysisData(sections)
  }, [resultData]);

  return (
    <div>
      <Row gutter={24}>
        <Col span={8}>
          <div style={{
            display: 'flex',
            flexDirection: 'column',
            height: '100vh', // 占满整个视口高度
            overflow: 'hidden' // 防止外层滚动
          }}>

            <Card
              title="摘要结果"
              style={{
                flex: 1, // 关键：占据剩余空间
                minHeight: 0, // 关键：允许内容收缩
                display: 'flex',
                flexDirection: 'column'
              }}
              styles={{
                body: {
                  flex: 1, // 内容区域占据剩余空间
                  minHeight: 0, // 允许内容收缩
                  overflow: 'auto' // 内容超出时显示滚动条
                },
              }}
            >
              <ProList
                ghost={ghost}
                itemLayout="vertical"
                rowKey="id"
                dataSource={resultData}
                onRow={(record) => {
                  return {
                    onClick: () => {
                      console.log('点击了项目:', record);
                      // 在这里处理点击逻辑
                      navigate('/abstract-record-details', {
                        state: {
                          data: record
                        }
                      });
                    },
                  };
                }}
                metas={{
                  title: {
                    dataIndex: 'fileName',
                    render: (_, row) => (
                      // 如果row.fileName不为null，则渲染
                      <div>
                        <a
                          key="preview-link"
                          href={row.fileUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                        >
                          {row.fileName}
                        </a>
                        <a>{row.textTitle}</a>
                      </div>
                    ),
                  },
                  description: {
                    dataIndex: 'abstractContent',
                    render: (_, record) => {
                      const isExpanded = expandedStates[record.id] || false;
                      const abstractContent = record.abstractContent.replace(/^### 摘要\s*\n?/, '');
                      return (
                        <div>
                          <div style={{
                            display: isExpanded ? 'block' : '-webkit-box',
                            WebkitLineClamp: isExpanded ? 'unset' : 4,
                            WebkitBoxOrient: 'vertical',
                            overflow: 'hidden'
                          }}>
                            <ReactMarkdown>{abstractContent}</ReactMarkdown>
                          </div>
                          <a onClick={(e) => {
                            e.stopPropagation(); // 阻止事件冒泡
                            setExpandedStates({
                              ...expandedStates,
                              [record.id]: !isExpanded
                            });
                          }}>
                            {isExpanded ? '收起' : '展开更多'}
                          </a>
                        </div>
                      );
                    },
                  },
                  content: {
                    dataIndex: 'abstractContent',
                    render: (_, record) => {
                      return (
                        <div>
                        </div>
                      );
                    },
                  },
                }}
              >
              </ProList>
            </Card>
          </div>
        </Col>
        <Col span={16}>
          <div style={{
            display: 'flex',
            flexDirection: 'column',
            height: '100vh', // 占满整个视口高度
            overflow: 'hidden' // 防止外层滚动
          }}>
            <Card style={{
              flex: 1, // 关键：占据剩余空间
              minHeight: 0, // 关键：允许内容收缩
              display: 'flex',
              flexDirection: 'column'
            }}
              styles={{
                body: {
                  flex: 1, // 内容区域占据剩余空间
                  minHeight: 0, // 允许内容收缩
                  overflow: 'auto' // 内容超出时显示滚动条
                },
              }}>
              <Steps current={current} items={items} />
              <div style={contentStyle}>
                <Card>
                  {steps[current].content}
                </Card>
              </div>
              <div style={{ marginTop: 20 }}>
                {current === 1 && (
                  <Button type="primary" onClick={
                    async () => {
                      next()
                      setIsGenerating(true)
                      console.log('fileIds'+fileIds)
                      const res = await startFileAnalysisFromAnalysisItemsUsingPost(
                        {
                          sessionId: session_id,
                        },
                        {
                          fileIds: fileIds,
                          items : selectedRowsState
                        }
                      )
                      if (res.data) {
                        // 先更新结果，再关闭加载状态
                        setGenResult(res.data);
                        // 添加微延迟确保状态更新
                        await new Promise(resolve => setTimeout(resolve, 50));
                        setIsGenerating(false);
                      }
                    }
                  }>
                    Next
                  </Button>
                )}
                {current === steps.length - 1 && (
                  <Button type="primary" onClick={() => message.success('Processing complete!')}>
                    Done
                  </Button>
                )}
                {current > 0 && (
                  <Button style={{ margin: '0 8px' }} onClick={() => prev()}>
                    Previous
                  </Button>
                )}
              </div>
            </Card>
          </div>
        </Col>
      </Row>
    </div>
  );
};

export default App;