export type Member = {
  avatar: string;
  name: string;
  id: string;
};

export interface Params {
  count: number;
}

export type ListPagination = {
  total: number;
  pageSize: number;
  current: number;
};

// export interface ListItemDataType {
//   id: string;
//   owner: string;
//   title: string;
//   avatar: string;
//   cover: string;
//   status: 'normal' | 'exception' | 'active' | 'success';
//   percent: number;
//   logo: string;
//   href: string;
//   body?: any;
//   updatedAt: number;
//   createdAt: number;
//   subDescription: string;
//   description: string;
//   activeUser: number;
//   newUser: number;
//   star: number;
//   like: number;
//   message: number;
//   content: string;
//   members: Member[];
// }

export type ListItemDataType = {
  abstractAdjustVOList?: AbstractAdjustVO[];
  abstractContent?: string; // 
  createTime?: string; // search 时间
  fileId?: number;
  fileName?: string; // search 搜索
  fileType?: string; //search 选择
  fileUrl?: string; //
  id?: number; //      
  mindMap?: string;
  mode?: string;// search 选择
  modelName?: string;//
  outline?: string;
  session_id?: string;
  textContent?: string; 
  textTitle?: string; // search 搜索
  wordCount?: number; //
};