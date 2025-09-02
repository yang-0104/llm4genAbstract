import { enterAiReadUsingPost, listMyArticleFileVoByPageUsingPost } from '@/services/AbstractGPT/articleFileController';
import { useRef, useState } from 'react';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns, ProDescriptionsItemProps } from '@ant-design/pro-components';
import {
  FooterToolbar,
  ModalForm,
  ProDescriptions,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import { Button, Drawer, Input, message } from 'antd';

import type { FormValueType } from './components/UpdateForm';
import UpdateForm from './components/UpdateForm';
import type { TableListItem, TableListPagination } from './data';
import { addRule, removeRule, rule, updateRule } from './service';
import { useNavigate } from '@umijs/max';
/**
 * 添加节点
 *
 * @param fields
 */

const handleAdd = async (fields: TableListItem) => {
  const hide = message.loading('正在添加');
  try {
    await addRule({ ...fields });
    hide();
    message.success('添加成功');
    return true;
  } catch (error) {
    hide();
    message.error('添加失败请重试！');
    return false;
  }
};
/**
 * 更新节点
 *
 * @param fields
 */

const handleUpdate = async (fields: FormValueType, currentRow?: TableListItem) => {
  const hide = message.loading('正在配置');

  try {
    await updateRule({
      ...currentRow,
      ...fields,
    });
    hide();
    message.success('配置成功');
    return true;
  } catch (error) {
    hide();
    message.error('配置失败请重试！');
    return false;
  }
};
/**
 * 删除节点
 *
 * @param selectedRows
 */

const handleRemove = async (selectedRows: TableListItem[]) => {
  const hide = message.loading('正在删除');
  if (!selectedRows) return true;

  try {
    await removeRule({
      key: selectedRows.map((row) => row.key),
    });
    hide();
    message.success('删除成功，即将刷新');
    return true;
  } catch (error) {
    hide();
    message.error('删除失败，请重试');
    return false;
  }
};
const Filelist: React.FC = () => {

  // const initSearchParams: API.ArticleFileQueryRequest = { current: 1, pageSize: 10, sortField: 'createTime', sortOrder: 'descend' };
  // const [searchParams, setSearchParams] = useState<API.ArticleFileQueryRequest>({ ...initSearchParams });
  // const [fileList, setFileList] = useState<API.ArticleFileVO[]>([]);
  // const [total, setTotal] = useState<number>(0);

  // const loadData = async () => {
  //   try {
  //     const res = await listArticleFileVoByPageUsingPost(searchParams);
  //     if (res.data) {
  //       setFileList(res.data.records ?? []);
  //       setTotal(res.data.total ?? 0);
  //     } else {
  //       message.error('获取数据失败！');
  //     }
  //   } catch (error) {
  //     message.error('获取数据失败！');
  //   }
  // };

  // useEffect(() => {
  //   loadData();
  // }, [searchParams]);


  /** 新建窗口的弹窗 */
  const [createModalVisible, handleModalVisible] = useState<boolean>(false);
  /** 分布更新窗口的弹窗 */
  const [updateModalVisible, handleUpdateModalVisible] = useState<boolean>(false);
  const [showDetail, setShowDetail] = useState<boolean>(false);
  const actionRef = useRef<ActionType>();
  const [currentRow, setCurrentRow] = useState<TableListItem>();
  const [selectedRowsState, setSelectedRows] = useState<TableListItem[]>([]);

  const navigate = useNavigate();

  const columns: ProColumns<TableListItem>[] = [
    {
      title: '文件名',
      dataIndex: 'name',
      ellipsis: true,
      width: 250, // 固定宽度200px
      // tip: '规则名称是唯一的 key',
      render: (dom, entity) => {
        return (
          <a
            onClick={() => {
              setCurrentRow(entity);
              setShowDetail(true);
            }}
          >
            {dom}
          </a>
        );
      },
    },
    {
      title: '格式',
      dataIndex: 'type',
      valueType: 'textarea',
      ellipsis:  true,
    },
    {
      title: '文件大小',
      dataIndex: 'size',
      sorter: true,
      hideInForm: true,
      hideInSearch: true,
      ellipsis: true,
      renderText: (val: string) => `${val}MB`,
    },
    // {
    //   title: '状态',
    //   dataIndex: 'status',
    //   hideInForm: true,
    //   hideInSearch: true,
    //   valueEnum: {
    //     0: {
    //       text: '关闭',
    //       status: 'Default',
    //     },
    //     1: {
    //       text: '运行中',
    //       status: 'Processing',
    //     },
    //     2: {
    //       text: '已上线',
    //       status: 'Success',
    //     },
    //     3: {
    //       text: '异常',
    //       status: 'Error',
    //     },
    //   },
    // },
    {
      title: '创建时间',
      sorter: true,
      dataIndex: 'createTime',
      valueType: 'dateTime',
      defaultSortOrder: 'descend',
      hideInSearch: true,
      search: {
        transform: (value) => {
          // 将时间范围转换为开始时间和结束时间
          return {
            startTime: value?.[0],
            endTime: value?.[1],
          };
        },
      },
      renderFormItem: (item, { defaultRender, ...rest }, form) => {
        const status = form.getFieldValue('status');
        if (`${status}` === '0') {
          return false;
        }
        if (`${status}` === '3') {
          return <Input {...rest} placeholder="请输入异常原因！" />;
        }
        return defaultRender(item);
      },
    },
    {
      title: '时间范围',
      key: 'createTimeRange',
      valueType: 'dateRange', // 仅用于搜索
      hideInTable: true,      // 不在表格中显示
      search: {
        transform: (value) => ({
          startCreateTime: value?.[0],
          endCreateTime: value?.[1],
        }),
      },
      fieldProps: {
        placeholder: ['开始', '结束'],
      },
    },
    {
      title: '在线预览',
      dataIndex: 'fileUrl',
      hideInTable: true,      // 不在表格中显示
      valueType: 'textarea',  // 仅用于搜索
      hideInSearch: true,
      render: (_, record) => [
        <a
          key="preview-link"
          href={record.fileUrl + '?ci-process=doc-preview&dstType=html'}
          target="_blank"
          rel="noopener noreferrer"
        >
          <img
            src={record.fileUrl + '?ci-process=doc-preview&dstType=jpg&page=1'}
            alt="文档预览图"
            style={{
              width: '100%',      // 占满父容器宽度
              maxWidth: '300px',  // 最大宽度限制
              height: 'auto',     // 高度自适应
              aspectRatio: '1/1.4' // 保持固定比例（如A4纸比例）
            }}
          />
        </a>
      ]
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => [
        <a
          key="config"
          onClick={async () => {
            // handleUpdateModalVisible(true);
            setCurrentRow(record);
            try {
              const params = { fileId: record.id}
              const res = await enterAiReadUsingPost(params)
              if (res.code === 0) {
                message.success('AI阅读进入成功');
                // 获取sessionId
                const sessionId = res.data.sessionId;
                //获取腾讯云fileurl
                const fileUrl = res.data.fileUrl;
                //获取会话记录
                const aiReadMessage = res.data.aiReadMessageVOList;
                //带着sessionId和url到下一个页面
                // 导航到下一个页面并传递参数
                navigate('/advanced-analysis', {
                  state: {
                    sessionId,
                    fileUrl,
                    aiReadMessage
                  }
                });
              } else {
                message.error('AI阅读进入失败');
              }
            } catch (error) {
              message.error('AI阅读进入失败');
            }
          }}
        >
          AI阅读
        </a>,
        <a key="subscribeAlert" href={record.fileUrl} >
          下载
        </a>,
        <a key="preview-link"
          href={record.fileUrl + '?ci-process=doc-preview&dstType=html'}
          target="_blank"      // 在新标签页打开
          rel="noopener noreferrer" // 安全优化
        >
          在线预览
        </a>,
      ],
    },
  ];

  return (
    <div className="filelist">
      <ProTable<TableListItem, TableListPagination>
        headerTitle="查询表格"
        actionRef={actionRef}
        rowKey="id"
        search={{
          labelWidth: 120,
        }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              handleModalVisible(true);
            }}
          >
            <PlusOutlined /> 上传
          </Button>,
        ]}
        // 老方法是手动传入分页信息
        // dataSource={fileList}
        // pagination={{
        //   current: searchParams.current,  // 受控当前页
        //   pageSize: searchParams.pageSize, // 受控每页条数
        //   total: total,                  // 总数据量
        //   showSizeChanger: true,         // 显示分页大小切换器
        //   showQuickJumper: true,         // 显示快速跳转
        //   onChange: (page, pageSize) => { // 分页变化回调
        //     setSearchParams({
        //       ...searchParams,
        //       current: page,
        //       pageSize
        //     });
        //   },
        //   pageSizeOptions: ['10', '20', '30', '40'] // 自定义每页条数选项
        // }}
        pagination={{
          showSizeChanger: true,
          showQuickJumper: true,
          pageSize: 10,
          pageSizeOptions: ['10', '20', '30', '40'],
        }}
        request={async (
          // 接收 ProTable 自动生成的参数（包含分页、排序、筛选等）
          params: TableListPagination & {
            current?: number;
            pageSize?: number;
          },
          sort
        ) => {
          try {
            const res = await listMyArticleFileVoByPageUsingPost({
              ...params,
              // sortField: 'createTime',
              // sortOrder: 'desc',
              sortField: Object.keys(sort)[0] || 'createTime', // 排序字段名（如 createTime）
              sortOrder: sort[Object.keys(sort)[0]] || 'descend', // 若为 null 则默认降序
            });
            console.log(res.data?.records);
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
        columns={columns} // 表格列配置
        rowSelection={{ //行多选
          onChange: (_, selectedRows) => {
            setSelectedRows(selectedRows);
          },
        }}
      />
      {selectedRowsState?.length > 0 && (
        <FooterToolbar
          extra={
            <div>
              已选择{' '}
              <a
                style={{
                  fontWeight: 600,
                }}
              >
                {selectedRowsState.length}
              </a>{' '}
              项 &nbsp;&nbsp;
              <span>
                服务调用次数总计 {selectedRowsState.reduce((pre, item) => pre + item.callNo!, 0)} 万
              </span>
            </div>
          }
        >
          <Button
            onClick={async () => {
              await handleRemove(selectedRowsState);
              setSelectedRows([]);
              actionRef.current?.reloadAndRest?.();
            }}
          >
            批量删除
          </Button>
          <Button type="primary">批量审批</Button>
        </FooterToolbar>
      )}
      {/* 新建规则表单 */}
      <ModalForm
        title="新建规则"
        width="400px"
        open={createModalVisible}
        onVisibleChange={handleModalVisible}
        onFinish={async (value) => {
          const success = await handleAdd(value as TableListItem);
          if (success) {
            handleModalVisible(false);
            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
      >
        <ProFormText
          rules={[
            {
              required: true,
              message: '规则名称为必填项',
            },
          ]}
          width="md"
          name="name"
        />
        <ProFormTextArea width="md" name="desc" />
      </ModalForm>
      <UpdateForm
        onSubmit={async (value) => {
          const success = await handleUpdate(value, currentRow);

          if (success) {
            handleUpdateModalVisible(false);
            setCurrentRow(undefined);

            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
        onCancel={() => {
          handleUpdateModalVisible(false);
          setCurrentRow(undefined);
        }}
        updateModalVisible={updateModalVisible}
        values={currentRow || {}}
      />
      <Drawer
        width={600}
        open={showDetail}
        onClose={() => {
          setCurrentRow(undefined);
          setShowDetail(false);
        }}
        closable={false}
      >
        {currentRow?.name && (
          <ProDescriptions<TableListItem>
            column={2}
            title={currentRow?.name}
            request={async () => ({
              data: currentRow || {},
            })}
            params={{
              id: currentRow?.name,
            }}
            columns={columns as ProDescriptionsItemProps<TableListItem>[]}
          />
        )}
      </Drawer>
    </div>
  );
};

export default Filelist;