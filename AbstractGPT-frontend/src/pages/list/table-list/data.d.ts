/**
 * 表格列表项的类型定义
 * 用于描述表格中每一行数据的结构和属性
 */
export type TableListItem = {
  key: number; // 唯一标识符
  disabled?: boolean; // 是否禁用
  href: string; // 链接地址
  avatar: string; // 头像地址
  name: string; // 名称
  owner: string; // 所有者
  desc: string; // 描述
  callNo: number; // 调用次数
  status: string; // 状态
  updatedAt: Date; // 更新时间
  createdAt: Date; // 创建时间
  progress: number; // 进度
};

/**
 * 定义表格列表分页的类型
 * 
 * @property {number} total - 总数据条数
 * @property {number} pageSize - 每页数据条数
 * @property {number} current - 当前页码
 */
export type TableListPagination = {
  total: number;
  pageSize: number;
  current: number;
};

/**
 * 定义TableListData类型，用于描述表格列表的数据结构
 * 它包含了一个表格项数组和部分分页信息
 */
export type TableListData = {
  list: TableListItem[]; // 表格项数组
  pagination: Partial<TableListPagination>; // 部分分页信息
};

/**
 * 定义表格列表的查询参数类型
 * 这个类型用于描述表格列表接口可以接受的查询参数
 */
export type TableListParams = {
  // 可选的字符串类型，表示状态
  status?: string;
  // 可选的字符串类型，表示名称
  name?: string;
  // 可选的字符串类型，表示描述
  desc?: string;
  // 可选的数字类型，表示关键字
  key?: number;
  // 可选的数字类型，表示每页记录数
  pageSize?: number;
  // 可选的数字类型，表示当前页码
  currentPage?: number;
  // 可选的记录类型，表示过滤条件，键是字段名，值是该字段的多个可能值
  filter?: Record<string, any[]>;
  // 可选的记录类型，表示排序条件，键是字段名，值是该字段的排序方式
  sorter?: Record<string, any>;
};
