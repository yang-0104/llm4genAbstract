import { useNavigate } from '@umijs/max';
import { Card, Col, Collapse, DatePicker, Form, Input, List, message, Row } from 'antd';
import type { FC } from 'react';
import { useRef, useState } from 'react';
import StandardFormRow from './components/StandardFormRow';
import type { ListItemDataType, ListPagination } from './data';
import useStyles from './style.style';
import FormItem from 'antd/es/form/FormItem';
import { ActionType, ProList } from '@ant-design/pro-components';
import { listMyGenabstractForMultiFileVoUsingPost } from '@/services/AbstractGPT/genabstractForMultiFileController';

const { Search } = Input;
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

const MutiArticle: FC = () => {
  const { styles } = useStyles();
  const actionRef = useRef<ActionType>();
  const { RangePicker } = DatePicker;
  const [searchParams, setSearchParams] = useState<API.GenabstractForSingleFileQueryRequest>({});
  const [ghost, setGhost] = useState<boolean>(false);
  const navigate = useNavigate();
  
  return (
    <div className={styles.coverCardList}>
      <Card bordered={false}>
        <Form
          layout="inline"
          onValuesChange={(_, values) => {
            // 表单项变化时请求数据
            const newParams = {
              ...searchParams,
              startCreateTime: values.createTime?.[0]?.format('YYYY-MM-DD HH:mm:ss'),
              endCreateTime: values.createTime?.[1]?.format('YYYY-MM-DD HH:mm:ss'),
              fileName: values.title,
              current: 1, // 重置到第一页
            };
            setSearchParams(newParams)
            console.log(searchParams)
            actionRef.current?.reload(); // 强制刷新
          }}
        >
          <StandardFormRow title="上传信息" grid last>
            <Row gutter={16}>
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
          itemLayout="vertical"
          rowKey="id"
          // grid={{ gutter: 16, column: 2 }}
          // dataSource={dataSource}
          onRow={(record) => {
            return {
              onClick: () => {
                console.log('点击了项目:', record);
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
              const res = await listMyGenabstractForMultiFileVoUsingPost({
                ...searchParams, // 使用搜索参数
                current: params.current,
                pageSize: params.pageSize,
                sortField: Object.keys(sort)[0] || 'createTime', // 排序字段名（如 createTime）
                sortOrder: sort[Object.keys(sort)[0]] || 'descend', // 若为 null 则默认降序
              });
              console.log(res.data?.records);
              // setData(res.data?.records || []);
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
            description: {
              dataIndex: 'createTime',
              valueType: 'dateTime',
            },
            extra: {
              render: (_, record) => {
                const collapseItems = record.items?.map((item) => ({
                  key: item.id?.toString(),
                  label: (
                    <span style={{
                      fontSize: '14px',       // 字体大小
                      fontWeight: 500,        // 字体粗细
                      fontFamily: 'Arial'     // 字体类型
                    }}>
                      {item.title || '无标题'}
                    </span>
                  ),
                  children: <div>{item.description}</div>
                })) || [];
                return (
                  <div>
                    <Card title="分析角度"
                      style={{
                        width: '100%', // 让Card宽度自适应
                        minWidth: 400, // 设置最小宽度（可选）
                      }}
                      variant="borderless"
                      bodyStyle={{
                        padding: 0, // 移除Card内边距
                        height: '100%', // 高度填满
                      }}>
                      <Collapse
                        ghost
                        items={collapseItems}
                        bordered={false}
                        style={{
                          width: '100%',
                          height: '100%',
                          border: 'none', // 确保无边框
                        }}
                      />
                    </Card>
                    <a
                      style={{
                        marginTop: 28,
                        fontSize: '16px',
                        display: 'block',
                        color: '#1890ff',
                        textAlign: 'right',
                      }}
                      onClick={() => {
                        navigate('/multi-abstract-record-details', {
                          state: {
                            data: record
                          }
                        });
                      }}
                    >
                      查看分析结果
                    </a>
                  </div>

                );
              },
            },
            content: {
              render: (_, record) => {
                return (
                  <div>
                    <List
                      itemLayout="horizontal"
                      dataSource={record.fileNames}
                      renderItem={(item, index) => (
                        <List.Item>
                          <span style={{
                            fontSize: '16px',
                            fontWeight: '500',
                            color: '#1677ff',
                            fontFamily: 'Arial, sans-serif'
                          }}>
                            {index + 1}{'.  '}{item}
                          </span>
                        </List.Item>
                      )}
                    />
                  </div>
                );
              },
            },
          }}
        />
      </Card>
    </div>
  );
};

export default MutiArticle;
