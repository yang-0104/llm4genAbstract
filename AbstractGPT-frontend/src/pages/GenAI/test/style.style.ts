import { createStyles } from 'antd-style';

/**
 * 定义表单布局对象，用于设置表单标签和输入框的布局比例
 * @const
 * @property {object} labelCol - 标签栏的布局设置，span属性表示占据网格的列数
 * @property {object} wrapperCol - 输入框栏的布局设置，span属性表示占据网格的列数
 */
const layout = {
  labelCol: { span: 6 },
  wrapperCol: { span: 18 },
};

/**
 * 定义表单尾部布局对象，用于设置表单操作按钮的位置
 * @const
 * @property {object} wrapperCol - 按钮栏的布局设置，offset属性表示开始的列数，span属性表示占据的列数
 */
const tailLayout = {
  wrapperCol: { offset: 8, span: 16 },
};
