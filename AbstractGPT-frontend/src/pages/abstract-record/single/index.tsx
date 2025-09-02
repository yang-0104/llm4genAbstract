import { Input, Card, Col, Form, Row, Select, Button, Tag, message, Badge, Statistic, Tooltip, DatePicker } from 'antd';
import type { FC, Key } from 'react';
import { categoryOptions } from '../mock';
import StandardFormRow from './components/StandardFormRow';
import TagSelect from './components/TagSelect';
import useStyles from './style.style';

import React, { useRef, useState } from 'react';
import { FileTextOutlined, FileWordOutlined, LikeOutlined, MessageOutlined, StarOutlined } from '@ant-design/icons';
import { ActionType, FooterToolbar, ProList } from '@ant-design/pro-components';
import { ListItemDataType, ListPagination } from './data';
import { listMyGenabstractForSingleFileVoUsingPost } from '@/services/AbstractGPT/genabstractForSingleFileController';
import ReactMarkdown from 'react-markdown';
import { MindMap } from '@ant-design/charts';
import dayjs from 'dayjs';
import { useNavigate } from '@umijs/max';

const FormItem = Form.Item;
const { Search } = Input;

/**
 * 渲染一个包含图标和文本的组件
 * 
 * 此组件接受一个图标组件和一个文本字符串作为输入，
 * 并将它们作为一个整体渲染出来，主要用于在界面上
 * 显示带有图标装饰的文本
 * 
 * @param {Object} props - 组件的属性对象
 * @param {any} props.icon - 要渲染的图标组件，通常是一个React组件
 * @param {string} props.text - 要显示的文本内容
 * @returns {JSX.Element} - 渲染出包含图标和文本的span元素
 */
const IconText = ({ icon, text }: { icon: any; text: string }) => (
  <span>
    {React.createElement(icon, { style: { marginInlineEnd: 8 } })}
    {text}
  </span>
);

/*
 * 定义MindMap组件的属性对象，用于定义MindMap组件的属性
*/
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

const Projects: FC = () => {
  const { styles } = useStyles();
  const [selectedRowKeys, setSelectedRowKeys] = useState<Key[]>([]);
  const [ghost, setGhost] = useState<boolean>(false);
  const [expandedStates, setExpandedStates] = useState<Record<string, boolean>>({});

  const { RangePicker } = DatePicker;
  const [searchParams, setSearchParams] = useState<API.GenabstractForSingleFileQueryRequest>({});
  const actionRef = useRef<ActionType>();
  const navigate = useNavigate();
  const [selectedRowsState, setSelectedRows] = useState<ListItemDataType[]>([]);
  const [data, setData] = useState<ListItemDataType[]>([]);

  // 定义行选择配置对象
  const rowSelection = {
    // 当前选中行的键数组
    selectedRowKeys,
    // 当选中项发生变化时的回调函数
    onChange: (keys: Key[]) => setSelectedRowKeys(keys),
  };

  const formItemLayout = {
    wrapperCol: {
      xs: {
        span: 24,
      },
      sm: {
        span: 16,
      },
    },
  };


  return (
    <div className={styles.coverCardList}>
      <Card bordered={false}>
        <Form
          layout="inline"
          onValuesChange={(_, values) => {
            // 表单项变化时请求数据
            const newParams = {
              ...searchParams,
              mode: values.mode,
              startCreateTime: values.createTime?.[0]?.format('YYYY-MM-DD HH:mm:ss'),
              endCreateTime: values.createTime?.[1]?.format('YYYY-MM-DD HH:mm:ss'),
              fileType: values.fileType,
              current: 1, // 重置到第一页
            };
            setSearchParams(newParams)
            console.log(searchParams)
            actionRef.current?.reload(); // 强制刷新
          }}
        >
          <StandardFormRow
            title="生成信息"
            block
            style={{
              paddingBottom: 11,
            }}
          >
            <Row gutter={[16, 16]} align="middle">
              <Col lg={8} md={10} sm={10} xs={24}>
                <FormItem
                  label="模式"
                  name="mode"
                  labelCol={{ span: 8 }}
                  wrapperCol={{ span: 16 }}
                >
                  <Select
                    placeholder="请选择模式"
                    allowClear
                    style={{ width: '100%' }}
                    options={[
                      { label: '文章摘要', value: 'Abstract' },
                      { label: '商业报告', value: 'report' },
                      { label: '学术文献', value: 'Thesis' },
                    ]}
                  />
                </FormItem>
              </Col>
              <Col lg={8} md={10} sm={10} xs={24}>
                <FormItem
                  label="时间"
                  name="createTime"
                  labelCol={{ span: 8 }}
                  wrapperCol={{ span: 16 }}
                >
                  <RangePicker
                    showTime
                    allowClear
                    style={{ width: '100%' }}
                  />
                </FormItem>
              </Col>
            </Row>
          </StandardFormRow>

          <StandardFormRow title="上传信息" grid last>
            <Row gutter={16}>
              <Col lg={8} md={10} sm={10} xs={24}>
                <FormItem {...formItemLayout} label="文件类型" name="fileType" labelCol={{ span: 8 }}
                  wrapperCol={{ span: 16 }}>
                  <Select
                    placeholder="不限"
                    allowClear
                    style={{
                      width: '100%',
                    }}
                    options={[
                      {
                        label: 'PDF',
                        value: 'pdf',
                      },
                      {
                        label: 'Word',
                        value: 'word',
                      },
                      {
                        label: 'Excel',
                        value: 'excel',
                      },
                      {
                        label: 'PPT',
                        value: 'powerpoint',
                      },
                      {
                        label: 'TXT',
                        value: 'text',
                      }
                    ]}
                  />
                </FormItem>
              </Col>
              <Col lg={8} md={10} sm={10} xs={24}>
                <FormItem {...formItemLayout} label="文档名称" name="title" labelCol={{ span: 8 }}
                  wrapperCol={{ span: 16 }}>
                  <Search
                    placeholder="请输入文件或文本名"
                    allowClear
                    style={{ width: 300 }}
                    enterButton="搜索"
                    size="middle"
                    onSearch={(value: string) => {
                      const newParams = {
                        ...searchParams,
                        title: value,
                        current: 1, // 重置到第一页
                      };
                      setSearchParams(newParams);
                      actionRef.current?.reload(); // 强制刷新
                    }}
                  />
                </FormItem>
              </Col>
            </Row>
          </StandardFormRow>
        </Form>
      </Card>
      <Card
        style={{ marginTop: 24 }}
        bordered={false}
        bodyStyle={{ padding: '8px 32px 32px 32px' }}
      >
        <ProList<ListItemDataType, ListPagination>
          ghost={ghost}
          actionRef={actionRef}
          toolBarRender={() => {
            return [
              <Button key="3" type="primary"
                onClick={() => {
                  navigate('/test');
                }}
              >
                进入文档摘要
              </Button>,
            ];
          }}
          itemLayout="vertical"
          rowKey="id"
          headerTitle="多选进入多文档摘要"
          // grid={{ gutter: 16, column: 2 }}
          // dataSource={dataSource}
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
                    data: record
                  }
                });
              },
            };
          }}
          pagination={{
            showSizeChanger: true,
            showQuickJumper: true,
            pageSize: 5,
            pageSizeOptions: ['5', '10', '20'],
          }}
          request={async (
            // 接收自动生成的参数（包含分页、排序、筛选等）
            params: ListPagination & {
              current?: number;
              pageSize?: number;
            },
            sort
          ) => {
            try {
              console.log("请求")
              const res = await listMyGenabstractForSingleFileVoUsingPost({
                ...searchParams, // 使用搜索参数
                current: params.current,
                pageSize: params.pageSize,
                sortField: Object.keys(sort)[0] || 'createTime', // 排序字段名（如 createTime）
                sortOrder: sort[Object.keys(sort)[0]] || 'descend', // 若为 null 则默认降序
              });
              console.log(res.data?.records);
              setData(res.data?.records || []);
              return {
                data: res.data?.records || [],
                success: true,
                total: res.data?.total || 0,
              };
            } catch (error) {
              message.error('获取数据失败！');
              return {
                data: [],
                success: false,
                total: 0,
              };
            }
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
            subTitle: {
              render: (_, row) => (
                <>
                  {/* <Tag>{row.mode}</Tag>
                <Tag>{row.fileType ? row.fileType : '文本'}</Tag>
                <Tag>{row.abstractAdjustVOList?.length > 0 ? '有微调' : '无微调'}</Tag> */}
                </>
              ),
            },
            type: {
            },
            description: {
              render: (_, row) => (

                <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                  {/* 第1行：Tag标签 */}
                  <div style={{ display: 'flex', gap: 8 }}>
                    <Tag>{row.mode}</Tag>
                    <Tag style={{
                      maxWidth: 600,
                      textOverflow: 'ellipsis',
                      whiteSpace: 'nowrap',
                      overflow: 'hidden', // 需要配合textOverflow使用
                      fontSize: 14,
                    }}>
                      {row.fileType ? row.fileType : '文本'}
                    </Tag>
                  </div>
                  <div style={{ display: 'flex', gap: '100px', alignItems: 'center' }}>
                    <span>{dayjs(row.createTime).format('YYYY-MM-DD HH:mm')}</span>
                    <span>字数: {row.wordCount}</span>
                    <span>模型: deepseek</span>
                  </div>
                </div>


              ),
            },
            actions: {
              render: (_, row) => (
                <a key="preview-link"
                  href={row.fileUrl + "?ci-process=doc-preview&dstType=html"}
                  target="_blank"      // 在新标签页打开
                  rel="noopener noreferrer" // 安全优化
                >
                  在线预览
                </a>
              ),
            },
            extra: {
              render: (_: any, row: { mindMap: any; }) => (
                // <img
                //   width={400}
                //   alt="logo"
                //   src="https://gw.alipayobjects.com/zos/rmsportal/mqaQswcyDLcXyDKnZfES.png"
                // />
                <Card>
                  <div style={{ width: 400, height: 200 }}>
                    <MindMap
                      {...chartOptions}
                      data={JSON.parse(row.mindMap ?? "")}
                    />
                  </div>
                </Card>

              ),
            },
            content: {
              dataIndex: 'abstractContent',
              render: (_, record) => {
                const isExpanded = expandedStates[record.id] || false;
                const abstractContent = record.abstractContent.replace(/^### 摘要\s*\n?/, '');
                return (
                  <div>
                    <div style={{
                      display: isExpanded ? 'block' : '-webkit-box',
                      WebkitLineClamp: isExpanded ? 'unset' : 5,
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
          }}
        />
      </Card>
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
          <Button size='large' type='primary'
            onClick={() => {
              navigate('/multi-analysis-result', {
                state: {
                  data:selectedRowsState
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

export default Projects;
