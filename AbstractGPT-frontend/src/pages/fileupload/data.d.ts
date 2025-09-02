export type Member = {
  avatar: string;
  name: string;
  id: string;
};

export interface Params {
  count: number;
}

const myData = {
  list: [
    {
      id: '1',
      title: '项目1',
      cover: 'https://example.com/image1.jpg',
      subDescription: '这是项目1的描述',
      updatedAt: Date.now() - 3600000, // 1小时前
      members: [
        { avatar: 'https://example.com/avatar1.jpg', name: '成员1' },
        { avatar: 'https://example.com/avatar2.jpg', name: '成员2' }
      ]
    },
    {
      id: '2',
      title: '项目2',
      cover: 'https://example.com/image2.jpg',
      subDescription: '这是项目2的描述',
      updatedAt: Date.now() - 86400000, // 1天前
      members: [
        { avatar: 'https://example.com/avatar3.jpg', name: '成员3' }
      ]
    }
    // 添加更多项目...
  ]
};

/**
 * 列表项数据类型接口
 * 用于定义列表中每个项目的数据结构
 */
export interface ListItemDataType {
  id: string; // 唯一标识符
  owner: string; // 所有者名称
  title: string; // 标题
  avatar: string; // 头像URL
  cover: string; // 封面图片URL
  status: 'normal' | 'exception' | 'active' | 'success'; // 状态，可以是正常、异常、激活或成功
  percent: number; // 百分比，表示完成度或进度
  logo: string; // Logo图片URL
  href: string; // 链接地址
  body?: any; // 可选字段，用于存储任意类型的数据
  updatedAt: number; // 上次更新时间戳
  createdAt: number; // 创建时间戳
  subDescription: string; // 副描述文本
  description: string; // 描述文本
  activeUser: number; // 活跃用户数量
  newUser: number; // 新增用户数量
  star: number; // 星星数量，表示收藏或关注数
  like: number; // 点赞数量
  message: number; // 消息数量
  content: string; // 内容文本
  members: Member[]; // 成员列表，包含多个成员对象
}
