import React, { useState } from 'react';
import { Button, Card, Cascader, CascaderProps, Col, Divider, Form, Input, InputNumber, InputNumberProps, message, Row, Select, Slider, Space, Spin, Switch, Tabs, Upload } from 'antd';
import TextArea from 'antd/es/input/TextArea';
import { InboxOutlined, SearchOutlined } from '@ant-design/icons';
import { DefaultOptionType } from 'antd/es/select';
import { genChartByAiUsingPost_text, genChartByAiUsingPost_file } from '@/services/AbstractGPT/chartController';
import { getNodeSide, MindMap } from '@ant-design/charts';
import ReactMarkdown from 'react-markdown';//引入
import { Sender } from '@ant-design/x';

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
  direction: 'H',
  getNodeSide: 'right',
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
  const [genResult, setGenResult] = useState<API.AIResponseVO>();// AI返回的结果
  const [chartData, setChartData] = useState<any>();// 图表数据
  const [submitting, setSubmitting] = useState<boolean>(false);// 提交状态，默认为false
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

  const onFinish = async (values: any) => {
    if (submitting)
      return;
    setSubmitting(true);
    console.log('用户表单内容：', values);
    // 定义一个类型为 API.AIResponseVO 的变量 res
    let res: API.BaseResponseAIResponseVO_ | null = null;
    // 对接后端，上传数据。
    if (uploadType === 'text') {
      const requestData = {
        ...values,
        model: values.model[values.model.length - 1]
      }
      console.log('用户请求内容：', requestData);
      try {
        res = await genChartByAiUsingPost_text({}, { data: requestData })
        console.log(res)
        setGenResult(res.data);
        message.success("分析成功")
      } catch (error) {
        message.error("分析失败")
      }
    }
    else {
      const { dragger, ...rest } = values; // 解构并排除 dragger
      const params = {
        ...rest, // 展开剩余属性
        model: values.model[values.model.length - 1], // 覆盖 model
      };
      console.log('用户请求内容：', params);
      try {
        res = await genChartByAiUsingPost_file(params, {}, values.dragger[0].originFileObj);
        console.log(res)
        message.success("分析成功")
      } catch (error) {
        message.error("分析失败")
      }
    }
    if (!res) {
      throw new Error("后端返回数据为空");
    }
    const chartData = JSON.parse(res.data.genCode ?? ""); //解析代码
    if (!chartData) {
      throw new Error("解析失败");
    } else {
      setGenResult(res.data);
      setChartData(chartData);
    }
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
  };

  return (
    <div>
      <Row gutter={24}>
        <Col span={12}>
          <Card>
            <Form
              // {...layout}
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
                  // labelCol={{ span: 2}}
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
                </Space>
              </Form.Item>
            </Form>
          </Card>
        </Col>
        <Col span={12}>
          <Card title="摘要"
            style={{ height: 500}}>
            <ReactMarkdown>{genResult?.genReasonContent +'\n' +genResult?.genReasonContent + '\n' + genResult?.genText}</ReactMarkdown>
            {/* {genResult?.genReasonContent}
            {genResult?.genText} */}
            <Spin spinning={submitting} />
          </Card>
          <Divider />
          {/* <Card title="思维导图">
            <MindMap {...chartOptions} data={chartData} />
            <Spin spinning={submitting} />
          </Card> */}
          <Sender
            // loading={loading}
            // value={value}
            // onChange={(v) => {
            //   setValue(v);
            // }}
            // onSubmit={() => {
            //   setValue('');
            //   setLoading(true);
            //   message.info('Send message!');
            // }}
            // onCancel={() => {
            //   setLoading(false);
            //   message.error('Cancel sending!');
            // }}
          />
        </Col>
      </Row>
    </div>
  );
};

export default App;