import { EditOutlined, EllipsisOutlined, EyeOutlined, InfoCircleOutlined, PlusOutlined, SettingOutlined } from '@ant-design/icons';
import { PageContainer, ProList } from '@ant-design/pro-components';
import { request, useRequest } from '@umijs/max';
import { Card, Descriptions, Drawer, Flex, Form, Input, List, Modal, Slider, Typography } from 'antd';
import useStyles from './style.style';
import { useState } from 'react';
import TextArea from 'antd/es/input/TextArea';
const { Paragraph } = Typography;

async function listMyModelUsingPost(options?: { [key: string]: any }) {
  return request<API.BaseResponseListModel_>('/api/model/my/list', {
    method: 'POST',
    ...(options || {}),
  });
}

const CardList = () => {
  const { styles } = useStyles();
  const { data } = useRequest(() => {
    return listMyModelUsingPost();
  });
  const list = data || [];
  const content = (
    <div className={styles.pageHeaderContent}>
      <p>
        本系统大模型服务基于阿里云百炼和KimiAPI。
      </p>
      <p>
        阿里云的大模型服务平台百炼是一站式的大模型开发及应用构建平台。
      </p>
      <p>
        Moonshot AI 提供基于 HTTP 的 Chat API 服务接入，可以使用 OpenAI SDK 或 Curl 与 API 进行交互。API 支持多种模型和对话模式，可以实现单轮或多轮的中文和英文对话。
      </p>
      <div className={styles.contentLink} style={{ marginTop: "10px" }} >
        <a href='https://platform.moonshot.cn/docs/api/chat#vision' target='_blank'>
          <img alt="" src="https://gw.alipayobjects.com/zos/rmsportal/ohOEPSYdDTNnyMbGuyLb.svg" />{' '}
          Kimi产品文档
        </a>
        <a href='https://help.aliyun.com/zh/model-studio/model-user-guide/?spm=a2c4g.11186623.help-menu-2400256.d_0.2eb7b0a86A9uQI&scm=20140722.H_2400262._.OR_help-T_cn~zh-V_1' target='_blank'>
          <img alt="" src="https://gw.alipayobjects.com/zos/rmsportal/ohOEPSYdDTNnyMbGuyLb.svg" />{' '}
          阿里产品文档
        </a>
      </div>
    </div>
  );
  const extraContent = (
    <div className={styles.extraImg}>
      <img
        alt="这是一个标题"
        style={{ marginTop: 20 }}
        src="https://platform.moonshot.cn/logo.png"
      />      
      <img
        alt="这是一个标题"
        style={{ marginTop: 50 }}
        src="https://g.alicdn.com/isipfe/efm-fe/3.2.107/assets/product_name-9188a1f6.png"
      />
    </div>
  );


  const [isModalOpen, setIsModalOpen] = useState(false);
  const [showDetail, setShowDetail] = useState(false);
  const [currentModel, setCurrentModel] = useState<API.Model | null>(null); // 新增状态跟踪当前编辑的模型

  const showModal = (model: API.Model) => {
    setCurrentModel(model);
    setIsModalOpen(true);
  };

  const handleOk = () => {
    setIsModalOpen(false);
    setCurrentModel(null);
  };

  const handleCancel = () => {
    setIsModalOpen(false);
    setCurrentModel(null);
  };

  const [inputValue_temperature, setInputValue_temperature] = useState<number>();
  const [inputValue_topP, setInputValue_topP] = useState<number>();
  const [inputValue_topK, setInputValue_topK] = useState<number>();
  const [inputValue_maxTokens, setInputValue_maxTokens] = useState<number>();
  const [inputValue_presencePenalty, setInputValue_presencePenalty] = useState<number>();



  return (
    <PageContainer content={content} extraContent={extraContent}>
      <div className={styles.cardList}>
        <div style={{ marginTop: '5px', marginBottom: '20px' }}>
          共有模型：{list.length}个
        </div>
        <ProList<API.Model>
          rowKey="id"
          grid={{
            gutter: 16,
            xs: 1,
            sm: 2,
            md: 3,
            lg: 3,
            xl: 3,
            xxl: 3,
          }}
          dataSource={list}
          renderItem={(item, index) => {
            return (
              <List.Item key={item.id} onClick={() => {setCurrentModel(item) ,setShowDetail(true)}}>
                <Card
                  hoverable
                  className={styles.card}
                  actions={
                    [
                      <EyeOutlined key="setting"
                        onClick={() => {
                          setCurrentModel(item);
                          setShowDetail(true);
                        }
                        } />,
                      <EditOutlined key="edit"
                        onClick={() => showModal(item)} />,
                      <InfoCircleOutlined
                        key="ellipsis"
                        onClick={() => {
                          // 假设你有一个名为list的数组和当前index
                          const url = list[index].url;
                          window.open(url, '_blank'); // 在新标签页打开
                        }}
                      />,
                    ]
                  }
                // actions={[<a key="option1">操作一</a>, <a key="option2">操作二</a>]}
                >
                  <Card.Meta
                    avatar={<img alt="" className={styles.cardAvatar} src={item.icon_url} />}
                    title={<a>{item.name}</a>}
                    description={
                      <Paragraph
                        className={styles.item}
                        ellipsis={{
                          rows: 3,
                        }}
                      >
                        {item.description}
                      </Paragraph>
                    }
                  />
                </Card>
              </List.Item>
            );
          }}
        />
        <Drawer
          width={600}
          open={showDetail}
          onClose={() => {
            setShowDetail(false);
          }}
          closable={false}
        >
          {currentModel && (
            <div>
              <Descriptions
                title="模型详情"
                column={2}
                items={[
                  {
                    label: '模型名称',
                    children: <div>{currentModel?.name}</div>,
                  },
                  {
                    label: '模型描述',
                    children: <div>{currentModel?.description}</div>,
                  },
                  {
                    label: 'total_tokens',
                    children:<div>{currentModel?.total_tokens}</div>
                  },
                  {
                    label: 'input_tokens',
                    children: <div>{currentModel?.input_tokens}</div>
                  },
                  {
                    label: 'output_tokens',
                    children: <div>{currentModel?.output_tokens}</div>
                  },
                ]}
              />
              <Descriptions
                style={{marginTop: 32}}
                title="参数详情"
                column={2}
                items={[
                  {
                    label: 'temperature',
                    children: <div>{currentModel?.temperature}</div>
                  },
                  {
                    label: 'top_p',
                    children: <div>{currentModel?.top_p}</div>
                  },
                  {
                    label: 'top_k',
                    children: <div>{currentModel?.top_k}</div>
                  },
                  {
                    label: 'max_tokens',
                    children: <div>{currentModel?.max_tokens}</div>
                  },
                  {
                    label: 'seed',
                    children: <div>{currentModel?.seed}</div>
                  },
                  {
                    label: 'presence_penalty',
                    children: <div>{currentModel?.presence_penalty}</div>
                  },
                  {
                    label: '敏感词',
                    children: <div>{currentModel?.stop}</div>
                  },
                ]}
              />
            </div>

          )}
        </Drawer>
        <Modal
          title="参数配置"
          closable={{ 'aria-label': 'Custom Close Button' }}
          open={isModalOpen}
          onOk={handleOk}
          onCancel={handleCancel}
        >
          {currentModel && (
            <Form
              labelCol={{ span: 6 }}
              wrapperCol={{ span: 14 }}
              initialValues={{
                name: currentModel.name,
                description: currentModel.description,
              }}
            >
              <Form.Item
                label="模型名称"
                name="name"
              >
                <Input />
              </Form.Item>
              <Form.Item
                label="temperature"
                name="temperature"
              >
                <Slider
                  min={0.01}
                  max={1.99}
                  step={0.01}
                  defaultValue={currentModel.temperature}
                  marks={{
                    0.01: '0.01',
                    1.99: '1.99',
                  }}
                  onChange={(newValue) => {
                    setInputValue_temperature(newValue as number);
                  }}
                  value={typeof inputValue_temperature === 'number' ? inputValue_temperature : 0}
                />
              </Form.Item>
              <Form.Item
                label="最长回复长度"
                name="max_tokens"
              >
                <Slider
                  min={1}
                  max={8192}
                  defaultValue={currentModel.max_tokens}
                  marks={{
                    1: '1',
                    8192: '8192',
                  }}
                  onChange={(newValue) => {
                    setInputValue_maxTokens(newValue as number);
                  }}
                  value={typeof inputValue_maxTokens === 'number' ? inputValue_maxTokens : 0}
                />
              </Form.Item>
              <Form.Item
                label="top_p"
                name="top_p"
              >
                <Slider
                  min={0.1}
                  max={1.0}
                  step={0.1}
                  defaultValue={currentModel.top_p}
                  marks={{
                    0.1: '0.1',
                    1.0: '1.0',
                  }}
                  onChange={(newValue) => {
                    setInputValue_topP(newValue as number);
                  }}
                  value={typeof inputValue_topP === 'number' ? inputValue_topP : 0}
                />
              </Form.Item>
              <Form.Item
                label="top_k"
                name="top_k"
              >
                <Slider
                  min={0}
                  max={100}
                  step={1}
                  defaultValue={currentModel.top_k}
                  marks={{
                    0: '0',
                    100: '100',
                  }}
                  onChange={(newValue) => {
                    setInputValue_topK(newValue as number);
                  }}
                  value={typeof inputValue_topK === 'number' ? inputValue_topK : 0}
                />
              </Form.Item>
              <Form.Item
                label="presence_penalty "
                name="presence_penalty "
              >
                <Slider
                  min={-2.0}
                  max={2.0}
                  step={0.01}
                  defaultValue={currentModel.presence_penalty}
                  marks={{
                    "-2.0": '-2.0',
                    2.0: '2.0',
                  }}
                  onChange={(newValue) => {
                    setInputValue_presencePenalty(newValue as number);
                  }}
                  value={typeof inputValue_presencePenalty === 'number' ? inputValue_presencePenalty : 0}
                />
              </Form.Item>
              <Form.Item
                label="seed"
                name="seed"
              >
                <Input placeholder="取值范围：0到231−1。" />
              </Form.Item>
              <Form.Item
                label="stop"
                name="stop"
              >
                <TextArea rows={4} placeholder='您可以在stop参数中传入敏感词来控制模型的输出。' />
              </Form.Item>
            </Form>
          )}
        </Modal>
      </div>
    </PageContainer >
  );
};
export default CardList;
