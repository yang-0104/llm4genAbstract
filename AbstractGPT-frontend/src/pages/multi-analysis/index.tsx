import { Button, Card, Col, Flex, Form, GetProp, InputNumber, InputNumberProps, message, Progress, Row, Slider, Spin, Tag, theme } from 'antd';
import { CheckCircleOutlined, ClockCircleOutlined, CloudUploadOutlined, SyncOutlined } from '@ant-design/icons';
import { Attachments, AttachmentsProps } from '@ant-design/x';
import React, { useState } from 'react';
import { FooterToolbar, ModalForm, ProList } from '@ant-design/pro-components';
import { request, useNavigate } from '@umijs/max';
import dayjs from 'dayjs';
import ReactMarkdown from 'react-markdown';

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

const StatusTag = ({ status }: { status?: ListItemDataType['status'] }) => {
  switch (status) {
    case 'success':
      return (
        <Tag icon={<CheckCircleOutlined />} color="success">
          已完成
        </Tag>
      );
    case 'waiting':
      return (
        <Tag icon={<ClockCircleOutlined />} color="default">
          waiting
        </Tag>
      );
    case 'processing':
    default:
      return (
        <Tag icon={<SyncOutlined spin />} color="processing">
          处理中
        </Tag>
      );
  }
};

type ListPagination = {
  total: number;
  pageSize: number;
  current: number;
};

const chartOptions = {
  type: 'boxed',
  autoFit: "view" as const,
  behaviors: ['drag-canvas', 'zoom-canvas', 'drag-node'],
  defaultExpandLevel: 1,
  transforms: (prev: any[]) => [
    ...prev.filter((transform) => transform.type !== 'collapse-expand-react-node'),
    {
      ...prev.find((transform) => transform.type === 'collapse-expand-react-node'),
      enable: true,
    },
  ],
};

type ExtractFunc<T> = T extends (...args: any) => any ? T : never;

const getPlaceholderFn = (
  inlinePlaceholder: ReturnType<ExtractFunc<AttachmentsProps['placeholder']>>,
) => {
  return (type: 'inline' | 'drop') =>
    type === 'drop'
      ? {
        title: 'Drop file here',
      }
      : inlinePlaceholder;
};

const STORAGE_KEY = 'upload_page_data';
const PdfUploadViewer = () => {
  const { token } = theme.useToken();

  // const [items, setItems] = React.useState<GetProp<AttachmentsProps, 'items'>>([]);
  const [items, setItems] = React.useState<GetProp<AttachmentsProps, 'items'>>(() => {
    const saved = sessionStorage.getItem(STORAGE_KEY);
    return saved ? JSON.parse(saved).items : [];
  });

  const navigate = useNavigate();

  const sharedBorderStyle: React.CSSProperties = {
    borderRadius: token.borderRadius,
    overflow: 'hidden',
    background: token.colorBgContainer,
  };

  const [form] = Form.useForm();// 初始化一个Form表单实例，该实例用于管理表单的状

  const sharedAttachmentProps: AttachmentsProps = {
    beforeUpload: () => false,
    items,
    onChange: ({ fileList }) => {
      console.log('onChange:', fileList);
      setItems(fileList);
      console.log(fileList)
      //将 presetFiles 的文件名映射到 data 中
      const mappedData: ListItemDataType[] = fileList.map((file) => ({
        id: file.uid,
        fileName: file.name,
        fileType: file.type,
        mode: "文档摘要",
        wordCount: 200,
        modelName: "qwen-long",
        status: 'waiting',
      }));
      // 3. 调用 setData 更新状态
      setData(mappedData);
      console.log("MappedData:" + mappedData);
    },
  };

  const handleSubmit = async () => {
    if (!items.length) {
      message.warning('请先上传文件');
      return;
    }
    // 遍历data，并设置加载状态
    data.forEach(data => {
      data.status = 'processing';
    });
    try {
      // 初始化加载状态
      setLoadingStates(prev => {
        // 复制当前的加载状态
        const newStates = { ...prev };
        // 遍历所有项目，以更新它们的加载状态
        data.forEach(data => {
          newStates[data.fileName] = true;
        });
        // 返回更新后的加载状态
        return newStates;
      });
      // 准备文件数据
      const files = items.map(item => item.originFileObj);
      const formData = new FormData();
      files.forEach(file => formData.append('files', file));
      // 创建EventSource连接
      const eventSource = new EventSource(`http://localhost:8101/api/chat/SSE`);
      // 3. 等待连接成功建立（通过 onopen 事件）
      await new Promise<void>((resolve, reject) => {
        // 替换 onopen，改用 addEventListener
        eventSource.addEventListener("open", () => {
          console.log("执行addEventListener回调，SSE 连接已建立，开始监听");
          resolve();
        });
        // eventSource.onopen = () => {
        //   message.success('SSE 连接成功');
        //   console.log("SSE 连接已建立");
        //   resolve(); // 连接成功后继续执行
        // };
        eventSource.onerror = (error) => {
          console.error('执行onerror回调，SSE 连接失败:', error);
          eventSource.close();
          reject(new Error('SSE 连接失败')); // 连接失败时抛出错误
        };
      });
      // 监听消息事件
      eventSource.onmessage =async (event) => {
        try {
          if (event.type != 'complete' && event.type != 'open') {
            const responseData = JSON.parse(event.data) as ListItemDataType;
            console.log('接收到SSE消息:', responseData);
            // 修改：当接收到数据时，关闭对应项目的加载状态
            setLoadingStates(prev => ({
              ...prev,
              [responseData.fileName]: false
            }));
            setData(prevData => {
              setFinishFileCount(prev => prev + 1)
              console.log('加一次变成' + finishFileCount);
              // 检查是否已存在相同文件名的数据
              const existingIndex = prevData.findIndex(item => (item.fileName === responseData.fileName));
              if (existingIndex >= 0) {
                // 如果存在则更新
                console.log('更新数据:', responseData);
                const newData = [...prevData];
                newData[existingIndex] = responseData;
                newData[existingIndex].status = 'success';
                return newData;
              } else {
                // 否则追加新数据
                console.log('追加新数据:', responseData);
                return [...prevData, responseData];
              }
            });
          }
        } catch (error) {
          console.error('解析SSE数据失败:', error);
        }
      };
      // SSE关闭
      eventSource.addEventListener("complete", () => {
        console.log("SSE 连接正常结束");
        eventSource.close();
      });
      // 监听错误事件
      eventSource.onerror = (error) => {
        console.error('SSE连接错误:', error);
        eventSource.close();
        // setProcessing(false);
        message.error('处理过程中出现错误');
      };
      console.log("已设置回调函数")
      // 发送文件数据
      console.log("'文件处理请求已发送'")
      await request<SseEmitter>('/api/chat/start/fromMultiFile', {
        method: 'POST',
        params: {
          model: "qwen-plus",
        },
        data: formData,
      });
    } catch (error) {
      console.error('提交失败:', error);
      message.error('提交失败，请重试');
    }
  };

  // const [data, setData] = React.useState<ListItemDataType[]>([]);
  // 初始化时读取存储
  const [data, setData] = React.useState<ListItemDataType[]>(() => {
    const saved = sessionStorage.getItem(STORAGE_KEY);
    return saved ? JSON.parse(saved).data : [];
  });

  const [loadingStates, setLoadingStates] = React.useState<Record<string, boolean>>({});

  const [expandedStates, setExpandedStates] = React.useState<Record<string, boolean>>({});

  // const [finishFileCount, setFinishFileCount] = React.useState<number>(0);
  const [finishFileCount, setFinishFileCount] = React.useState<number>(() => {
    const saved = sessionStorage.getItem(STORAGE_KEY);
    return saved ? JSON.parse(saved).finishFileCount || 0 : 0; 
  });

  const [inputValue, setInputValue] = useState(200);//// 输入框的默认值
  const onWordChange: InputNumberProps['onChange'] = (newValue) => {
    setInputValue(newValue as number);
    form.setFieldsValue({ wordCount: newValue });
  };

  const [selectedRowsState, setSelectedRows] = useState<ListItemDataType[]>([]);

  // 数据变化时保存
  React.useEffect(() => {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify({ data, items, finishFileCount }));
  }, [data, items]);


  return (
    <div>
      <div style={{
        display: 'flex',
        flexDirection: 'column',
        height: '100vh', // 父容器占满整个视口高度
        // padding: '10px', // 可根据需要调整
        paddingTop: '10px',
        paddingBottom: '10px',
        boxSizing: 'border-box', // 防止padding影响高度计算
      }}>
        {/* 第一个Card：flex-grow撑满剩余空间 */}
        <Card
          title="多文档上传"
          style={{
            width: '100%',
            flexShrink: 0, // 禁止压缩
          }}
          extra={
            <ModalForm
              title="参数"
              trigger={
                <Button type="primary">
                  调整参数
                </Button>
              }
              form={form}
            >
              <Form.Item name="wordCount" label="字数" labelCol={{ span: 3 }}>
                <Row>
                  <Col span={18}>
                    <Slider
                      min={50}
                      max={2000}
                      onChange={onWordChange}
                      defaultValue={200}
                      value={typeof inputValue === 'number' ? inputValue : 200}
                    />
                  </Col>
                  <Col span={6}>
                    <InputNumber
                      min={50}
                      max={2000}
                      style={{ margin: '0 16px' }}
                      value={inputValue}
                      defaultValue={200}
                      onChange={onWordChange}
                    />
                  </Col>
                </Row>
              </Form.Item>
            </ModalForm>
          }
        >
          <Flex
            vertical
            gap="middle"
            style={{
              // padding: 20,
              // background: token.colorBgContainerDisabled,
            }}
          >
            <div style={sharedBorderStyle}>
              <Attachments
                {...sharedAttachmentProps}
                placeholder={getPlaceholderFn({
                  icon: <CloudUploadOutlined />,
                  title: 'Click or Drop files here',
                })}
              />
            </div>
            <Flex gap="middle">
              <Button style={{ flex: '1 1 50%' }} disabled={!items.length} onClick={() => { setData([]); setItems([]); setFinishFileCount(0); }}>
                重置
              </Button>
              <Button style={{ flex: '1 1 50%' }} type="primary" onClick={handleSubmit}>
                提交
              </Button>
            </Flex>
          </Flex>
        </Card>
        <Card
          title="上传文件列表"
          style={{
            marginTop: '20px',
            height:400
            // flex: '1 1 auto', // 关键：占据剩余高度
            // minHeight: 0, // 防止内容溢出
            // marginBottom: '20px', // 与底部Card的间距
          }}
          styles={{
            body: { height: "100%" },
            extra: {
              width: '200px', // 确保 extra 区域足够宽
            },
          }}
          extra={
            <div>
              文档处理进度：
              <Progress percent={finishFileCount * 100 / data.length} steps={data.length} style={{ width: '100%', alignItems: 'center' }} />
            </div>
          }
        >
          <ProList<ListItemDataType, ListPagination>
            itemLayout="vertical"
            rowSelection={{ //行多选
              onChange: (_, selectedRows) => {
                setSelectedRows(selectedRows);
              },
            }}
            onRow={(record) => {
              return {
                onClick: () => {
                  console.log('点击了项目:', record);
                  // 在这里处理点击逻辑
                  navigate('/abstract-record-details', {
                    state: {
                      data: record,
                    }
                  });
                },
              };
            }}
            dataSource={data}
            metas={{
              title: {
                dataIndex: 'fileName',
                render: (_, row) => (
                  // 如果row.fileName不为null，则渲染
                  <div style={{
                    display: 'flex',
                    maxWidth: '600px', // 设置最大宽度
                    whiteSpace: 'nowrap', // 禁止换行
                    overflow: 'hidden', // 隐藏溢出
                    textOverflow: 'ellipsis', // 显示省略号
                    fontSize: 16,
                  }}>
                    <a
                      key="preview-link"
                      href={row.fileUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      style={{
                        flexShrink: 1, // 允许收缩
                        overflow: 'hidden',
                        textOverflow: 'ellipsis'
                      }}
                    >
                      {row.fileName}
                    </a>
                    <a style={{
                      flexShrink: 0, // 禁止收缩（可选）
                      marginLeft: 8 // 添加间距
                    }}>
                      {row.textTitle}
                    </a>
                  </div>
                ),
              },
              subTitle: {
                render: (_, row) => (
                  <>
                    {/* <Tag>{row.mode}</Tag>
                    <Tag
                      style={{
                        maxWidth: 100, // 设置最大宽度
                        textOverflow: 'ellipsis',
                        // overflow: 'hidden',
                        whiteSpace: 'nowrap' // 禁止换行
                      }}
                    >{row.fileType ? row.fileType : '文本'}</Tag> */}
                  </>
                ),
              },
              type: {
              },
              description: {
                render: (_, row) => (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                    {/* 第一行：状态Tag + 文件信息 */}
                    <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                      <StatusTag status={row.status} />
                    </div>
                    {/* 第2行：Tag标签 */}
                    <div style={{ display: 'flex', gap: 8 }}>
                      <Tag>{row.mode}</Tag>
                      <Tag style={{
                        maxWidth: 600,
                        textOverflow: 'ellipsis',
                        whiteSpace: 'nowrap',
                        overflow: 'hidden', // 需要配合textOverflow使用
                        fontSize: 15,
                      }}>
                        {row.fileType ? row.fileType : '文本'}
                      </Tag>
                    </div>
                    {/* 第3行：描述信息 */}
                    <div style={{
                      display: 'flex',
                      gap: 24, // 调整间距
                      alignItems: 'center',
                      fontSize: 15,
                      color: 'rgba(0, 0, 0, 0.45)' // 次文本颜色
                    }}>
                      <span>{dayjs(row.createTime).format('YYYY-MM-DD HH:mm')}</span>
                      <span>字数: {row.wordCount}</span>
                      <span>模型: {row.modelName || 'deepseek'}</span>
                    </div>
                  </div>
                ),
              },
              actions: {
                render: (_, row) =>
                  <a style={{ color: 'red' }} key="delete" onClick={() => { setData(prev => prev.filter(item => item.id !== row.id)); setItems(prev => prev.filter(item => item.uid !== row.id)); }}>
                    删除
                  </a>,
              },
              extra: {
                dataIndex: 'abstractContent',
                render: (_, record) => {
                  const isExpanded = expandedStates[record.id] || false;
                  const abstractContent = record.abstractContent;
                  return (
                    <div>
                      <Card style={{ width: 500, height: 150 }}>
                        <div style={{
                          display: isExpanded ? 'block' : '-webkit-box',
                          WebkitLineClamp: isExpanded ? 'unset' : 4,
                          WebkitBoxOrient: 'vertical',
                          overflow: 'hidden'
                        }}>
                          <Spin spinning={loadingStates[record.fileName] || false} />
                          <ReactMarkdown>{abstractContent}</ReactMarkdown>
                        </div>
                      </Card>
                      <a onClick={() => setExpandedStates({
                        ...expandedStates,
                        [record.id]: !isExpanded
                      })}>
                        {isExpanded ? '收起' : '展开更多'}
                      </a>
                    </div>
                  );
                },
              },
            }}
          >
          </ProList>
        </Card>
      </div>
      {selectedRowsState?.length > 0 && (
        <FooterToolbar
          style={{ height: 80 }
          }
          extra={
            <div>
              已选择{' '}
              <a
                style={{
                  fontWeight: 500,
                }}
              >
                {selectedRowsState.length}
              </a>{' '}
              项 &nbsp;&nbsp;
            </div>
          }
        >
          <Button
            type='primary'
            onClick={() => {
              navigate('/multi-analysis-result', {
                state: {
                  data
                }
              });
            }}
          >批量进入多文档摘要</Button>
          <Button
            key="cancel"
            onClick={() => {
              setSelectedRows([]);
            }}
          >
            取消选中
          </Button>
        </FooterToolbar>
      )}
    </div>
  );
};
export default PdfUploadViewer;
