import {
    Attachments,
    Bubble,
    Conversations,
    Prompts,
    Sender,
    Welcome,
    useXAgent,
    useXChat,
} from '@ant-design/x';
import React, { useEffect, useRef, useState } from 'react';
import useStyle from './style.style';
import {
    CloudUploadOutlined,
    CommentOutlined,
    CopyOutlined,
    EllipsisOutlined,
    FireOutlined,
    HeartOutlined,
    PaperClipOutlined,
    PlusOutlined,
    ReadOutlined,
    ShareAltOutlined,
    SmileOutlined,
    SyncOutlined,
    UserOutlined,
} from '@ant-design/icons';
import { Badge, Button, Col, Flex, type GetProp, message, Modal, Row, Space } from 'antd';
import { Page, Text, View, Document, StyleSheet, PDFViewer } from '@react-pdf/renderer';
import PdfViewer from './PDFViewer';
import { useLocation } from 'react-router-dom';
import { sendMessageUsingPost } from '@/services/AbstractGPT/chatController';
import ReactMarkdown from 'react-markdown';
import { getAiReadRecordBySessionIdUsingPost } from '@/services/AbstractGPT/chatController';
import { Helmet } from 'react-helmet';

const renderTitle = (icon: React.ReactElement, title: string) => (
    <Space align="start">
        {icon}
        <span>{title}</span>
    </Space>
);

const defaultConversationsItems = [
    {
        key: '0',
        label: 'What is Ant Design X?',
    },
];

const placeholderPromptsItems: GetProp<typeof Prompts, 'items'> = [
    {
        key: '1',
        label: renderTitle(<FireOutlined style={{ color: '#FF4D4F' }} />, '热门问题'),
        description: 'What are you interested in?',
        children: [
            {
                key: '1-1',
                description: `给出文献核心观点`,
            },
            {
                key: '1-2',
                description: `与[输入领域]的经典方法进行对比`,
            },
            {
                key: '1-3',
                description: `技术难点解析`,
            },
        ],
    },
    {
        key: '2',
        label: renderTitle(<ReadOutlined style={{ color: '#1890FF' }} />, '深入阅读'),
        description: 'How to design a good product?',
        children: [
            {
                key: '2-1',
                icon: <HeartOutlined />,
                description: `给出文章复现评估`,
            },
            {
                key: '2-2',
                icon: <SmileOutlined />,
                description: `给出文章的延伸思考`,
            },
            {
                key: '2-3',
                icon: <CommentOutlined />,
                description: `给出一些关联领域`,
            },
        ],
    },
];

const senderPromptsItems: GetProp<typeof Prompts, 'items'> = [
    {
        key: '1',
        description: 'Hot Topics',
        icon: <FireOutlined style={{ color: '#FF4D4F' }} />,
    },
    {
        key: '2',
        description: 'Design Guide',
        icon: <ReadOutlined style={{ color: '#1890FF' }} />,
    },
];

const roles: GetProp<typeof Bubble.List, 'roles'> = {
    ai: {
        placement: 'start',
        typing: { step: 5, interval: 20 },
        styles: {
            content: {
                borderRadius: 16,
            },
        },
        // 新增 AI 头像配置
        avatar: {
            icon: <UserOutlined />,
            style: {
                color: '#fff',
                backgroundColor: '#1890ff', // Ant Design 蓝色
            },
        },
    },
    local: {
        placement: 'end',
        variant: 'shadow',
        // 新增用户头像配置
        avatar: {
            icon: <UserOutlined />,
            style: {
                color: '#fff',
                backgroundColor: '#52c41a', // Ant Design 绿色
            },
        },
    },
};

const Independent: React.FC = () => {
    // const [fileUrl, setFileUrl] = useState<string | null>(null);
    // const [sessionId, setSessionId] = useState<any>('');
    const location = useLocation();
    const { sessionId, fileUrl, aiReadMessage } = location.state || {};
    const [loading, setLoading] = useState<boolean>(true);

    const [selectedText, setSelectedText] = useState<string>('');
    const [isModalVisible, setIsModalVisible] = useState<boolean>(false);
    const iframeRef = useRef<HTMLIFrameElement>(null);

    // 使用前面传回来的sessionId和fileUrl和aiReadMessage
    useEffect(() => {
        console.log('Location state:', location.state);
        if (sessionId) {
            console.log('Received sessionId:', sessionId);
        }
        if (fileUrl) {
            console.log('Received fileUrl:', fileUrl);
        }
        console.log('Received aiReadMessage:', aiReadMessage);
        const messages = aiReadMessage || []; //转换undefined为空数组
        setMessages(messages);
    }, [sessionId, fileUrl]);

    // useEffect(() => {
    //     var demo = COSDocPreviewSDK.config({
    //         url: fileUrl,
    //     })
    // }, []);

    // ==================== Style ====================
    const { styles } = useStyle();

    // ==================== State ====================
    const [headerOpen, setHeaderOpen] = React.useState(false);

    const [content, setContent] = React.useState('');

    const [activeKey, setActiveKey] = React.useState(defaultConversationsItems[0].key);

    const [attachedFiles, setAttachedFiles] = React.useState<GetProp<typeof Attachments, 'items'>>(
        [],
    );

    // ==================== Runtime ====================
    const [agent] = useXAgent({
        request: async ({ message }, { onSuccess, onError }) => {
            try {
                if (!message)
                    return;
                console.log("message", message);
                console.log("sessionId", sessionId);
                const params = {
                    message: message,
                    sessionId: sessionId
                };
                const response = await sendMessageUsingPost(params);
                if (response.code === 0) {
                    onSuccess(response.data?.genText);
                    console.log(response.message);
                } else {
                    onError(response.message || '请求失败');
                }
            } catch (error) {
                onError(error.message || '网络请求异常');
            }
        }
    });

    // 使用 useXChat 钩子初始化聊天功能
    // 该钩子提供了处理请求、消息历史和更新消息状态的功能
    const { onRequest, messages, setMessages } = useXChat({
        agent,
    });

    // useEffect(() => {
    //     if (activeKey !== undefined) {
    //         const fetchData = async () => {
    //             try {
    //                 const res = await getAiReadRecordBySessionIdUsingPost({ sessionId: sessionId });
    //                 setMessages(res.data);
    //             } catch (error) {
    //                 message.error('请求会话历史失败');
    //             }
    //         };
    //         fetchData(); // 调用异步函数
    //     }
    // }, [activeKey, sessionId]); // 确保依赖项正确

    // ==================== Event ====================
    const onSubmit = (nextContent: string) => {
        if (!nextContent) return;
        onRequest(nextContent);
        setContent('');
    };

    const onPromptsItemClick: GetProp<typeof Prompts, 'onItemClick'> = (info) => {
        onRequest(info.data.description as string);
    };

    const handleFileChange: GetProp<typeof Attachments, 'onChange'> = (info) =>
        setAttachedFiles(info.fileList);

    // 复制文本到剪贴板
    const copyToClipboard = (text: string) => {
        navigator.clipboard.writeText(text);
        message.success('Copied!');
    };

    // ==================== Nodes ====================
    const placeholderNode = (
        <Space direction="vertical" size={16} className={styles.placeholder}>
            <Welcome
                variant="borderless"
                icon="https://mdn.alipayobjects.com/huamei_iwk9zp/afts/img/A*s5sNRo5LjfQAAAAAAAAAAAAADgCCAQ/fmt.webp"
                title="你好同学,我是Deepseek!"
                description="欢迎体验Deepseek智能助手！✨ 我是您的AI伙伴，请随时输入您的需求，让我们开始探索知识的无限可能吧！"
                extra={
                    <Space>
                        <Button icon={<ShareAltOutlined />} />
                        <Button icon={<EllipsisOutlined />} />
                    </Space>
                }
            />
            <Prompts
                title="您可能想要？"
                items={placeholderPromptsItems}
                styles={{
                    list: {
                        width: '100%',
                    },
                    item: {
                        flex: 1,
                    },
                }}
                onItemClick={onPromptsItemClick}
            />
        </Space>
    );

    const items: GetProp<typeof Bubble.List, 'items'> = messages.map(({ id, message, status }) => ({
        key: id,
        loading: status === 'loading',
        role: status === 'local' ? 'local' : 'ai',
        content: (
            <div className="markdown-body" style={{ padding: 8 }}>
                <ReactMarkdown>{message || ''}</ReactMarkdown>
            </div>
        ),
        // 添加头部（显示消息来源）
        header: status === 'local' ? 'You' : 'Deepseek',
        // 添加底部操作按钮
        footer: (
            <Space size={4}>
                <Button
                    type="text"
                    size="small"
                    icon={<SyncOutlined />}
                />
                <Button
                    type="text"
                    size="small"
                    icon={<CopyOutlined />}
                    onClick={() => copyToClipboard(message)}
                />
            </Space>
        ),
    }));

    const attachmentsNode = (
        <Badge dot={attachedFiles.length > 0 && !headerOpen}>
            <Button type="text" icon={<PaperClipOutlined />} onClick={() => setHeaderOpen(!headerOpen)} />
        </Badge>
    );

    const senderHeader = (
        <Sender.Header
            title="Attachments"
            open={headerOpen}
            onOpenChange={setHeaderOpen}
            styles={{
                content: {
                    padding: 0,
                },
            }}
        >
            <Attachments
                beforeUpload={() => false}
                items={attachedFiles}
                onChange={handleFileChange}
                placeholder={(type) =>
                    type === 'drop'
                        ? { title: 'Drop file here' }
                        : {
                            icon: <CloudUploadOutlined />,
                            title: 'Upload files',
                            description: 'Click or drag files to this area to upload',
                        }
                }
            />
        </Sender.Header>
    );

    // ==================== Render =================
    return (

        <div style={{
            position: 'absolute',
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            height: '100vh',
            overflow: 'hidden'
        }}>
            {/* 设置行的高度为视口高度的100%。 */}
            <Row style={{ height: '100%', margin: 0 }}>
                {/* PDF查看器（左侧） */}
                <Col
                    span={15}
                    style={{
                        height: '100%',
                        padding: 0,
                        overflow: 'auto',
                        borderRight: '1px solid #f0f0f0'
                    }}
                >
                    {/* <PdfViewer
                    file=""
                    /> */}
                    {/* 不在使用pdfviewer组件，因为不能加载腾讯云cos */}
                    <iframe
                        src={fileUrl}
                        style={{ width: '100%', height: '100vh', border: 'none' }}
                        allowFullScreen
                    />
                </Col>
                {/* 聊天区域（右侧） */}
                <Col
                    span={9}
                    style={{
                        height: '100%',
                        display: 'flex',
                        flexDirection: 'column',
                        padding: 0
                    }}
                >
                    <div className={styles.chat} style={{
                        flex: 1,
                        // display: 'flex',
                        // flexDirection: 'column',
                        overflow: 'hidden'
                    }}>
                        {/* 消息列表（自动伸缩） */}
                        <div style={{ flex: 1, overflow: 'auto' }}>
                            <Bubble.List
                                items={items.length > 0 ? items : [{ content: placeholderNode, variant: 'borderless' }]}
                                roles={roles}
                            />
                        </div>
                        {/* 提示词（固定高度） */}
                        <Prompts
                            items={senderPromptsItems}
                            onItemClick={onPromptsItemClick}
                        />
                        {/* 输入框（固定底部） */}
                        <Sender
                            value={content}
                            header={senderHeader}
                            onSubmit={onSubmit}
                            onChange={setContent}
                            prefix={attachmentsNode}
                            loading={agent.isRequesting()}
                            className={styles.sender}
                        />
                    </div>
                </Col>
            </Row>
        </div>

    );

};
export default Independent;