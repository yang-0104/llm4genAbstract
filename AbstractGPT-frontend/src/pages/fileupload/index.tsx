import { Card, Divider, Form, List, Typography, Upload, UploadProps, message } from 'antd';
import { InboxOutlined } from '@ant-design/icons';
import { useNavigate, useRequest } from '@umijs/max';
import useStyles from './style.style';
import AvatarList from './components/AvatarList';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import { listMyAiReadRecordVoUsingGet } from '@/services/AbstractGPT/aiReadRecordController';

// dayjs.extend(relativeTime);

const { Paragraph } = Typography;

const getKey = (id: string, index: number) => `${id}-${index}`;
const PdfUploadViewer = () => {
  const navigate = useNavigate();
  // 从Upload组件中解构出Dragger组件
  const { Dragger } = Upload;

  /**
   * 定义一个上传组件的属性对象
   * 该对象配置了文件上传的相关参数和行为
   */
  const props: UploadProps = {
    name: 'file',
    multiple: false,
    accept: '.pdf',
    showUploadList: true,
    // 指定文件上传的服务器地址
    action: 'http://localhost:8101/api/chat/start/AdvancedAnalysis',
    withCredentials: true, // 携带 cookie
    beforeUpload: (file: File) => {
      // 验证文件类型
      if (file.type !== 'application/pdf') {
        message.error('只能上传PDF文件');
        return Upload.LIST_IGNORE;
      }
      return true;
    },

    /**
     * 文件上传状态改变时的回调函数
     * @param info 包含当前文件及文件列表的信息
     */
    onChange(info) {
      const { status } = info.file;
      // 当文件状态不是正在上传时，打印文件和文件列表的信息
      if (status !== 'uploading') {
        console.log(info.file, info.fileList);
      }
      // 当文件上传成功时，显示成功消息
      if (status === 'done') {
        message.success(`${info.file.name} file uploaded successfully.`);

        // 获取sessionId
        const sessionId = info.file.response.data.sessionId;

        //获取腾讯云fileurl
        const fileUrl = info.file.response.data.fileUrl;

        //获取会话记录
        const aiReadMessage = info.file.response.data.aiReadMessageVOList;

        // // 创建临时URL用于预览
        // let fileUrl = '';
        // if (info.file.originFileObj) {
        //   fileUrl = URL.createObjectURL(info.file.originFileObj);
        // }

        //带着sessionId和url到下一个页面
        // 导航到下一个页面并传递参数
        navigate('/advanced-analysis', {
          state: {
            sessionId,
            fileUrl,
            aiReadMessage
          }
        });
      } else if (status === 'error') {
        // 当文件上传失败时，显示错误消息
        message.error(`${info.file.name} file upload failed.`);
      }
    },

    /**
     * 文件拖拽到上传区域时的回调函数
     * @param e 拖拽事件对象
     */
    onDrop(e) {
      // 打印拖拽到上传区域的文件信息
      console.log('Dropped files', e.dataTransfer.files);
    },
  };

  // const myData = {
  //   list: [
  //     {
  //       imageUrl: "https://yeh-1325762149.cos.ap-beijing.myqcloud.com/uploads/80cd171e720b4b97b35302bc0f81f492.pdf?ci-process=doc-preview&dstType=jpg&page=1",
  //       fileTitle: "2501.12948v1.pdf",
  //       messageNum: 0,
  //       createTime: "2025-05-03T09:49:56.000+00:00",
  //       sessionId: "7eda71d4-e096-4764-a9a2-cc648bc7e17d",
  //       fileUrl: "https://yeh-1325762149.cos.ap-beijing.myqcloud.com/uploads/80cd171e720b4b97b35302bc0f81f492.pdf?ci-process=doc-preview&dstType=html",
  //       aiReadMessageVOList: []
  //     },
  //     {
  //       imageUrl: "https://yeh-1325762149.cos.ap-beijing.myqcloud.com/uploads/7ae9795e4ca44d4b81254078ce2d5601.pdf?ci-process=doc-preview&dstType=jpg&page=1",
  //       fileTitle: "2501.12948v1.pdf",
  //       messageNum: 2,
  //       createTime: "2025-05-03T05:27:48.000+00:00",
  //       sessionId: "a4236e16-8653-4392-9fce-de0a8e9e3c25",
  //       fileUrl: "https://yeh-1325762149.cos.ap-beijing.myqcloud.com/uploads/7ae9795e4ca44d4b81254078ce2d5601.pdf?ci-process=doc-preview&dstType=html",
  //       aiReadMessageVOList: [
  //         {
  //           id: "1918537957788848129",
  //           message: "技术难点解析",
  //           status: "local"
  //         },
  //         {
  //           id: "1918537957830791170",
  //           message: "根据文章内容，DeepSeek-R1 和 DeepSeek-R1-Zero 的开发过程中遇到了多个技术难点。以下是主要的技术难点解析：\n\n### 1. ​**语言混合问题**\n   - ​**问题描述**：DeepSeek-R1-Zero 在生成推理过程时容易出现语言混合现象（例如中英文混用），导致输出的可读性较差。\n   - ​**解决方法**：\n     - 在 DeepSeek-R1 中引入了冷启动数据（cold-start data），通过人工标注和后处理确保生成的内容更加符合人类阅读习惯。\n     - 在强化学习过程中增加了语言一致性奖励（language consistency reward），以减少多语言混合的现象。\n\n### 2. ​**推理过程的复杂性和深度**\n   - ​**问题描述**：模型需要在推理过程中生成更长、更复杂的链式思维（Chain-of-Thought, CoT），但过长的推理可能导致混乱或偏离主题。\n   - ​**解决方法**：\n     - 使用 Group Relative Policy Optimization (GRPO) 算法优化模型的推理能力，避免过早收敛到次优解。\n     - 设计特定的训练模板，要求模型先生成详细的推理过程，再给出最终答案，从而引导模型逐步完善其推理能力。\n\n### 3. ​**奖励模型的设计**\n   - ​**问题描述**：传统的基于过程的奖励模型（Process Reward Model, PRM）难以明确定义中间步骤的正确性，且容易引发奖励劫持（reward hacking）问题。\n   - ​**解决方法**：\n     - 放弃使用神经网络奖励模型，转而采用基于规则的奖励系统（rule-based reward system），包括准确性奖励和格式奖励。\n     - 准确性奖励通过预定义的测试用例或格式化答案进行验证，格式奖励则确保模型生成的内容符合特定结构。\n\n### 4. ​**大规模强化学习的计算成本**\n   - ​**问题描述**：大规模强化学习需要大量的计算资源，尤其是在训练大参数量模型时。\n   - ​**解决方法**：\n     - 利用 GRPO 算法减少对 critic 模型的依赖，通过群体评分估计基线，降低训练成本。\n     - 对于较小的模型，直接通过蒸馏（distillation）从 DeepSeek-R1 提取推理能力，而非重新进行大规模强化学习。\n\n### 5. ​**蒙特卡洛树搜索（MCTS）的挑战**\n   - ​**问题描述**：尝试使用 MCTS 增强测试时计算的可扩展性，但由于搜索空间过大，模型容易陷入局部最优。\n   - ​**解决方法**：\n     - 设置节点的最大扩展限制，但这种方法可能限制模型探索全局最优解的能力。\n     - 训练精细的价值模型（value model）指导每一步搜索，但这一过程本身非常困难。\n\n### 6. ​**冷启动数据的选择与设计**\n   - ​**问题描述**：冷启动数据的质量直接影响模型的初始性能，但收集高质量的冷启动数据需要大量人力和时间。\n   - ​**解决方法**：\n     - 结合多种方法生成冷启动数据，包括少样本提示、模型自动生成详细答案、以及人工后处理优化。\n     - 设计可读性强的输出格式，确保冷启动数据既包含丰富的推理信息，又易于理解。\n\n### 7. ​**蒸馏模型的性能提升**\n   - ​**问题描述**：如何在小模型上有效复现大模型的推理能力，同时保持高效性。\n   - ​**解决方法**：\n     - 使用 DeepSeek-R1 作为教师模型生成 800K 训练样本，通过监督微调（SFT）训练小模型。\n     - 虽然进一步应用强化学习可以显著提升蒸馏模型的性能，但本文仅展示了简单的 SFT 结果，为未来研究留下空间。\n\n### 总结\nDeepSeek-R1 和 DeepSeek-R1-Zero 的开发过程中，团队通过创新的算法设计（如 GRPO）、合理的奖励机制、以及冷启动数据的应用，成功克服了上述技术难点。然而，仍存在一些未完全解决的问题，例如语言混合、推理深度的控制等，这些将是未来研究的重点方向。",
  //           status: "ai"
  //         }
  //       ]
  //     }
  //   ]
  // };

  type AiReadMessageVO = {
    id?: number;
    message?: string;
    status?: string;
  };

  interface ListItemDataType {
    createTime?: string;
    fileTitle?: string;
    imageUrl?: string;
    messageNum?: number;
    sessionId?: string;
    fileUrl?: string;
    aiReadMessageVOList?: AiReadMessageVO[];
  }

  const { styles } = useStyles();
  // const { data, loading, run } = useRequest((values: any) => {
  //   console.log('form data', values);
  //   return queryFakeList({
  //     count: 8,
  //   });
  // });
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<{ list: ListItemDataType[] }>();

  // 实际API请求
  const fetchData = async () => {
    setLoading(true);
    try {
      const params = { number: 4 };
      const response = await listMyAiReadRecordVoUsingGet(params);
      const result = {
        list: response.data.map((record: any) => ({
          createTime: record.createTime,
          fileTitle: record.fileTitle,
          imageUrl: record.imageUrl,
          messageNum: record.messageNum,
          sessionId: record.sessionId,
          fileUrl: record.fileUrl,
          aiReadMessageVOList: record.aiReadMessageVOList
        })),
      };
      setData(result);
    } catch (error) {
      console.error('Error fetching data:', error);
    } finally {
      setLoading(false);
    }
  };

  // 数据加载
  useEffect(() => {
    fetchData();
  }, []);


  const list = data?.list || [];
  const cardList = list && (
    <List<ListItemDataType>
      rowKey="sessionId"
      loading={loading}
      grid={{ //响应式网格布局配置（在不同屏幕尺寸下显示不同列数）
        gutter: 16,
        column: 4,   // 固定每行4列
      }}
      dataSource={list}
      // 自定义每个列表项的渲染方式
      renderItem={(item) => (
        <List.Item>
          <Card
            className={styles.card}
            hoverable
            cover={<img alt={item.fileTitle} src={item.imageUrl} />}
            onClick={() => {
              console.log('item:', item);
              console.log('item_messages:', item.aiReadMessageVOList);
              const aiReadMessage = item.aiReadMessageVOList || [];
              //带着sessionId和url到下一个页面
              // 导航到下一个页面并传递参数
              console.log('state_sessionId:', item.sessionId);
              console.log('state_fileUrl:', item.fileUrl);
              console.log('state_aiReadMessage:', aiReadMessage);
              navigate('/advanced-analysis', {
                state: {
                  sessionId:item.sessionId,
                  fileUrl:item.fileUrl,
                  aiReadMessage: aiReadMessage
                }
              });
            }}
          >
            <Card.Meta
              title={<a>{item.fileTitle}</a>}
            />
            <div className={styles.cardItemContent}>
              <span>{dayjs(item.createTime).fromNow()}</span>
              <span style={{ color: 'purple' }}>{item.messageNum}条对话</span>
            </div>
          </Card>
        </List.Item>
      )}
    />
  );

  return (
    <div style={{
      padding: '20px',
      display: 'flex',          // 启用 Flex 布局
      flexDirection: 'column',  // 垂直排列子元素
      height: '100vh',          // 撑满整个视口高度
    }}>
      <div style={{ flex: 0.3 ,marginBottom: '60px' }}>
        <h1 style={{ textAlign: 'center' }}>太多、太长、读不懂，上传轻松读</h1>
        <Dragger {...props}>
          <p className="ant-upload-drag-icon">
            <InboxOutlined />
          </p>
          <p className="ant-upload-text">Click or drag file to this area to upload</p>
          <p className="ant-upload-hint">
            Support for a single or bulk upload. Strictly prohibited from uploading company data or other
            banned files.
          </p>
        </Dragger>
      </div>
      {/* 下半部分：标题 + 卡片列表 */}
      <div style={{ flex: 0.7, overflow: 'hidden' }}> {/* 占据 50% 高度 */}
        {/* 使用Flex布局将标题和链接放在一行 */}
        <div style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          padding: '0 20px' // 添加左右内边距
        }}>
          <h1 style={{ margin: 0 }}>最近上传</h1>
          <a
            href="#"
            onClick={(e) => {
              // 这里可以添加跳转逻辑
              navigate('/filelist');
            }}
            style={{
              color: '#1890ff', // 蓝色
              fontSize: '16px',
            }}
          >
            查看全部
          </a>
        </div>
        <div className={styles.cardList} style={{ height: '100%', overflowY: 'auto' }}>
          {cardList}
        </div>
      </div>
    </div >
  );
};

export default PdfUploadViewer;