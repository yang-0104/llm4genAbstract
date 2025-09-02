import React, { useState } from 'react';
import { Button, Card, Cascader, CascaderProps, Col, ConfigProvider, Divider, Form, Input, InputNumber, InputNumberProps, message, Row, Select, Slider, Space, Spin, Switch, Tabs, Upload } from 'antd';
import TextArea from 'antd/es/input/TextArea';
import { AntDesignOutlined, CoffeeOutlined, CopyOutlined, FireOutlined, InboxOutlined, SmileOutlined, } from '@ant-design/icons';
import { DefaultOptionType } from 'antd/es/select';
import ReactMarkdown from 'react-markdown';//引入
import { Prompts, PromptsProps, Sender } from '@ant-design/x';
import { sendMessageUsingPost, startFileAnalysisFromFileUsingPost, startFileAnalysisFromTextUsingPost, sendMessageForAdjustUsingPost } from '@/services/AbstractGPT/chatController';
import { Navigate, useNavigate } from '@umijs/max';
import useStyle from './style.style';
import { MindMap } from '@ant-design/charts';
import AbstractGPT from '@/services/AbstractGPT';


/**
 * 定义选项对象，用于定义下拉选项的属性
 * @const
 * @property {string} value - 选项的值
 * @property {string} label - 选项的标签
 * @property {Option[]} children - 子选项数组
 */
const { Option } = Select;
interface Option {
  value: string;
  label: string;
  children?: Option[];
}

/*
 * 定义MindMap组件的属性对象，用于定义MindMap组件的属性
*/
const data = "";
const chartOptions = {
  type: 'boxed',
  autoFit: true,
  data,
  transforms: (prev: any[]) => [
    ...prev.filter((transform) => transform.type !== 'collapse-expand-react-node'),
    {
      ...prev.find((transform) => transform.type === 'collapse-expand-react-node'),
      enable: true,
    },
  ],
};

// 模型列表 todo：不要写死
const options: Option[] = [
  {
    value: 'Deepseek',
    label: 'Deepseek',
  },
  {
    value: 'Qwen',
    label: '通义千问',
    children: [
      {
        value: 'qwen-long',
        label: 'qwen-long(适合长文本)',
      },
      {
        value: 'qwen-plus',
        label: 'qwen-plus(可联网)',
      },
      {
        value: 'qwen-turbo',
        label: 'qwen-turbo(可联网)',
      },
      {
        value: 'qwen2.5-14b-instruct-1m',
        label: 'qwen2.5(开源模型)',
      },
      {
        value: 'qwen2.5-14b-instruct-1m',
        label: 'qwq-32b(只支持流式输出的深度思考、可联网)',
      },
    ],
  },
  {
    value: 'Kimi',
    label: 'Kimi',
  },
  {
    value: 'abab6.5s-chat',
    label: 'minimax(暂不可用，需要申请)',
  }
];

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


const items: PromptsProps['items'] = [
  {
    key: '1',
    icon: <CoffeeOutlined style={{ color: '#964B00' }} />,
    description: '摘要更加精简',
    disabled: false,
  },
  {
    key: '2',
    icon: <SmileOutlined style={{ color: '#FAAD14' }} />,
    description: '摘要更加具体',
    disabled: false,
  },
  {
    key: '3',
    icon: <FireOutlined style={{ color: '#FF4D4F' }} />,
    description: '请再增加关键词',
    disabled: false,
  },
];

const filter = (inputValue: string, path: DefaultOptionType[]) =>
  path.some(
    (option) => (option.label as string).toLowerCase().indexOf(inputValue.toLowerCase()) > -1,
  );

const normFile = (e: any) => {
  console.log('Upload event:', e);
  if (Array.isArray(e)) {
    return e;
  }
  return e?.fileList;
};
const App: React.FC = () => {
  type UploadType = 'text' | 'file';

  const [form] = Form.useForm();// 初始化一个Form表单实例，该实例用于管理表单的状态
  const [inputValue, setInputValue] = useState(200);//// 输入框的默认值
  const [uploadType, setUploadType] = useState<UploadType>('text');// 上传类型，默认为文本
  const [deepSearchDisabled, setdeepSearchDisabled] = useState(true);// 深度思考的禁用状态
  const [internetDisabled, setinternetDisabled] = useState(true);// 联网搜索的禁用状态
  const [genResult, setGenResult] = useState<API.ChatResponseVO>();// AI返回的结果
  const [chartData, setChartData] = useState<any>();// 图表数据
  const [submitting, setSubmitting] = useState<boolean>(false);// 左侧提交状态，默认为false
  const [sessionId, setSessionId] = useState<any>('');
  const [loading, setLoading] = useState<boolean>(false);// 右侧提交状态，默认为false
  const [value, setValue] = useState<any>('');
  const [file, setFile] = useState<any>('');
  const [activeTabKey, setActiveTabKey] = useState<string>('abstract');
  const navigate = useNavigate();
  /**
   * 当字数变化时触发的回调函数
   * 该函数是一个输入数字变化时的事件处理函数，它接受一个新的数值作为参数，并将其设置为新的输入值
   * 主要用途是响应用户输入，实时更新状态，以确保用户界面与状态保持一致

   * @param newValue 新输入的数值，作为 number 类型传入
   */
  const onWordChange: InputNumberProps['onChange'] = (newValue) => {
    setInputValue(newValue as number);
    form.setFieldsValue({ wordCount: newValue });
  };

  const onModelChange: CascaderProps<Option>['onChange'] = (value) => {
    console.log(value);
    // 只有Deepseek模型显示深度思考
    if (value[0] === 'Deepseek') {
      setdeepSearchDisabled(false);
    } else {
      setdeepSearchDisabled(true);
      form.setFieldsValue({
        deepSearch: false
      });
    }
    // 只有Qwen的3个模型显示联网搜索
    if (value[1] === 'qwen-plus' || value[1] === 'qwen-turbo' || value[1] === 'qwen2.5-14b-instruct-1m') {
      setinternetDisabled(false);
    } else {
      setinternetDisabled(true);
      form.setFieldsValue({
        internet: false
      });
    }
  };

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
    message.success('已复制到剪贴板');
  };

  const onFinish = async (values: any) => {
    if (submitting)
      return;
    setSubmitting(true);
    console.log('用户表单内容：', values);
    // 定义一个类型为 API.AIResponseVO 的变量 res
    let res: API.BaseResponseChatResponseVO_ | null = null;
    // 对接后端，上传数据。
    if (uploadType === 'text') {
      const requestData = {
        ...values,
        model: values.model[values.model.length - 1],
      }
      console.log('用户请求内容：', requestData);
      try {
        res = await startFileAnalysisFromTextUsingPost({ sessionId: "" }, requestData)
        console.log(res)
      } catch (error) {
        message.error("请求分析失败")
      }
    }
    else {
      const { dragger, ...rest } = values; // 解构并排除 dragger
      const params = {
        ...rest, // 展开剩余属性
        model: values.model[values.model.length - 1], // 覆盖 model
        sessionId: null
      };
      console.log('用户请求内容：', params);
      try {
        res = await startFileAnalysisFromFileUsingPost(params, {}, values.dragger[0].originFileObj);
      } catch (error) {
        message.error("请求分析失败")
      }
    }
    if (!res) {
      throw new Error("后端返回数据为空");
    } else {
      console.log(res)
      message.success("分析成功")
      if (uploadType == 'file') {
        console.log(values.dragger[0].originFileObj)
        setFile(values.dragger[0].originFileObj);
      }
    }
    const chartData = JSON.parse(res.data.genCode ?? ""); //解析代码
    if (!chartData) {
      message.error("解析失败");
    } else {
      setGenResult(res.data);
      setChartData(chartData);
    }
    setSessionId(res.data?.sessionId);
    setGenResult(res.data);
    setSubmitting(false);
  };

  const onReset = () => {
    form.resetFields();
    setInputValue(200); // 手动重置 inputValue(字数)
    form.setFieldsValue({
      deepSearch: false,
      internet: false
    });
    setGenResult(undefined); // 清空 AI 返回结果
    setChartData(undefined); // 清空图表数据
    setSessionId(undefined);// 清空会话
  };

  const NavigateToAdvancedAnalysis = () => {
    if (file.type !== "application/pdf") {
      message.error("非PDF文件无法进入高级分析")
      return;
    }
    let fileUrl;
    if (file) {
      fileUrl = URL.createObjectURL(file);
    } else {
      message.error('fileUrl为空')
    }
    if (!sessionId) {
      message.error('sessionId为空')
    }
    // 设置aiReadMessage为一个空数组
    const aiReadMessage: API.AiReadMessageVO[] = [];

    //带着sessionId和url到下一个页面
    // 导航到下一个页面并传递参数
    navigate('/advanced-analysis', {
      state: {
        sessionId,
        fileUrl,
        aiReadMessage
      }
    });
  }

  const contentListNoTitle: Record<string, React.ReactNode> = {
    abstract:
      <p>
        <ReactMarkdown>
          {`${genResult?.genReasonContent ? `> ${genResult.genReasonContent}` : ''}\n\n${genResult?.genText || ''}`}
        </ReactMarkdown>
      </p>,
    mindmap:
      <p>
        <MindMap {...chartOptions} data={chartData} />
      </p>,
    headline:
      <p>
        <ReactMarkdown>
          {`${genResult?.genOutline || ''}`}
        </ReactMarkdown>
      </p>,
  };

  const { styles } = useStyle();

  return (
    <div>
      <Row gutter={24}>
        <Col span={12}>
          <Card>
            <Form
              form={form}
              name="control-hooks"
              onFinish={onFinish}
              style={{ width: '100%' }}
              initialValues={{
                mode: "Abstract",
                wordCount: 200,
                title: "",       // 文本标题
                content: "",     // 文本内容
                dragger: null,
                model: ["Kimi"],  // 默认模型
                deepSearch: false,
                internet: false
              }}
            >
              <Form.Item labelCol={{ span: 3 }}
                name="mode"
                label="模式"
              >
                <Select placeholder="选择模式" defaultValue="Deepseek">
                  <Option value="Abstract">文章摘要</Option>
                  <Option value="report">商业报告</Option>
                  <Option value="Thesis">学术文献</Option>
                </Select>
              </Form.Item>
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
              <Tabs
                centered
                tabPosition='top'
                activeKey={uploadType}
                style={{ alignItems: 'center' }}
                onChange={(activeKey) => setUploadType(activeKey as UploadType)}
              >
                <Tabs.TabPane key={'text'} tab={'文本上传'} />
                <Tabs.TabPane key={'file'} tab={'文件上传'} />
              </Tabs>
              {uploadType === 'text' && (
                <div>
                  <Form.Item name="title" label="标题" labelCol={{ span: 3 }}>
                    <Input showCount maxLength={20}
                      placeholder='请输入标题(可选)：' allowClear />
                  </Form.Item>
                  <Form.Item name="content" label="文本" labelCol={{ span: 3 }} rules={[{ required: true, message: '请输入文本内容！' }]}>
                    <TextArea
                      showCount
                      maxLength={200000}
                      placeholder="输入或粘贴您的内容"
                      allowClear
                      style={{ height: 200, resize: 'none' }}
                    />
                  </Form.Item>
                </div>
              )}
              {uploadType === 'file' && (
                <div>
                  <Form.Item name="dragger" valuePropName="fileList" getValueFromEvent={normFile} rules={[{ required: true, message: '请选择文件！' }]}>
                    <Upload.Dragger name="files" action="/upload.do" listType="picture">
                      <p className="ant-upload-drag-icon">
                        <InboxOutlined />
                      </p>
                      <p className="ant-upload-text" style={{ height: 100 }}>单击或拖动文件到此区域上传</p>
                      <p className="ant-upload-hint">支持单次或批量上传</p>
                    </Upload.Dragger>
                  </Form.Item>
                </div>
              )}
              <Row>
                <Col offset={2} span={8}>
                  <Form.Item
                    name="model"
                    label="选择模型"
                  >
                    <Cascader defaultValue={['Kimi']} allowClear={false} options={options} showSearch={{ filter }} onChange={onModelChange} />
                  </Form.Item>
                </Col>
                <Col span={14}>
                  <Form.Item
                    noStyle
                  >
                    {
                      <Row>
                        <Col span={12} style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                          <Form.Item name="deepSearch" label="深度思考">
                            <Switch disabled={deepSearchDisabled} defaultChecked />
                          </Form.Item>
                        </Col>
                        <Col span={12} >
                          <Form.Item name="internet" label="联网搜索">
                            <Switch disabled={internetDisabled} defaultChecked />
                          </Form.Item>
                        </Col>
                      </Row>
                    }
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Space>
                  <Button type="primary" htmlType="submit" loading={submitting} disabled={submitting}>
                    提交
                  </Button>
                  <Button htmlType="button" onClick={onReset}>
                    重置
                  </Button>
                  {/* <Button htmlType="button" disabled={submitting}
                    onClick={NavigateToAdvancedAnalysis}>
                    高级分析:设置文件上传才能点
                  </Button> */}
                </Space>
              </Form.Item>
            </Form>
          </Card>
        </Col>
        <Col span={12}>
          {/* <Card title="摘要"
            style={{
              height: 300,
              display: "flex", // 启用 flex 布局
              flexDirection: "column", // 垂直排列
            }}
            styles={{
              body: {
                flex: 1, // 占满剩余空间
                overflowY: "scroll", // 启用垂直滚动条（仅在内容溢出时显示）
                padding: "16px", // 可选：调整内边距}
              }
            }}>
            <ReactMarkdown>
              {`${genResult?.genReasonContent ? `> ${genResult.genReasonContent}` : ''}\n\n${genResult?.genText || ''}`}
            </ReactMarkdown>
            <Button
              type="text"
              icon={<CopyOutlined />}
              style={{
                position: 'absolute',
                right: 16,
                top: 16,
                zIndex: 1
              }}
              onClick={() => copyToClipboard(genResult?.genText || '')}
            />
            <Spin spinning={submitting || loading} />
          </Card> */}
          <Card
            style={{
              height: 320,
              display: "flex", // 启用 flex 布局
              flexDirection: "column", // 垂直排列
            }}
            styles={{
              body: {
                flex: 1, // 占满剩余空间
                overflowY: "scroll", // 启用垂直滚动条（仅在内容溢出时显示）
                padding: "16px", // 可选：调整内边距}
              }
            }}
            tabList={tabListNoTitle}
            activeTabKey={activeTabKey}
            tabBarExtraContent={
              <Button
                type="text"
                icon={<CopyOutlined />}
                onClick={() => copyToClipboard(genResult?.genText || '')}
              />
            }
            onTabChange={(key: string) => {
              setActiveTabKey(key);
            }}
            tabProps={{
              size: 'large',
            }}
          >
            <Spin spinning={submitting || loading} />
            {contentListNoTitle[activeTabKey]}
          </Card>
          <Divider />
          {/* <Card title="思维导图">
            <MindMap {...chartOptions} data={chartData} />
            <Spin spinning={submitting} />
          </Card> */}
          {/* <Card
            style={{ width: '100%' }}
            tabList={tabListNoTitle}
            activeTabKey={activeTabKey}
            tabBarExtraContent={<a href="#">More</a>}
            onTabChange={(key: string) => {
              setActiveTabKey(key);
            }}
            tabProps={{
              size: 'middle',
            }}
          >
            {contentListNoTitle[activeTabKey]}
          </Card> */}
          <Card title="摘要调整">
            <Space direction="vertical" style={{ width: '100%' }}>
              <Prompts
                title="✨ 你可能会建议："
                items={items}
                onItemClick={(info) => {
                  setValue(info.data.description || ''); // 设置输入框值为 description
                }}
              />
              <div style={{
                display: 'flex',
                gap: '16px',       // 控制中间间距（可调整）
                alignItems: 'center', // 垂直居中
                width: '100%'      // 占满整行
              }}>
                <Sender
                  disabled={!sessionId}
                  loading={loading}
                  value={value}
                  autoSize={{ minRows: 1, maxRows: 3 }}
                  onChange={(v) => {
                    setValue(v);
                  }}
                  onSubmit={async (value: string) => {
                    if (loading)
                      return;
                    setLoading(true);
                    const params = {
                      message: value,
                      sessionId: sessionId
                    };
                    let res: API.BaseResponseChatResponseVO_ | null = null;
                    try {
                      res = await sendMessageForAdjustUsingPost(params);
                    } catch (error) {
                      message.error("请求分析失败")
                    }
                    if (!res) {
                      throw new Error("后端返回数据为空");
                    }
                    message.success('分析成功');
                    setGenResult(res.data);
                    setLoading(false);
                  }}
                  onCancel={() => {
                    // 这部分没做
                    setLoading(false);
                    message.error('取消发送');
                  }}
                />
                {/* <ConfigProvider
                  button={{
                    className: styles.linearGradientButton,
                  }}
                >
                  <Button type="primary" disabled={!sessionId && !file} size="large" shape="round" onClick={NavigateToAdvancedAnalysis} icon={<AntDesignOutlined />}>
                    高级
                  </Button>
                </ConfigProvider> */}
              </div>
            </Space>
            <ConfigProvider
              button={{
                className: styles.linearGradientButton,
              }}
            >
              <Button style={{
                position: 'absolute',
                right: 16,
                top: 8,
                zIndex: 1
              }} type="primary" disabled={!sessionId && !file} size="large" shape="round" onClick={NavigateToAdvancedAnalysis} icon={<AntDesignOutlined />}>
                高级分析
              </Button>
            </ConfigProvider>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default App;