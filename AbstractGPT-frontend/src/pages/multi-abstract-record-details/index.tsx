import { useLocation } from '@umijs/max';
import { Button, Card, Col, Collapse, Descriptions, Divider, Drawer, List, message, Row } from 'antd';
import type { FC } from 'react';
import { useEffect, useRef, useState } from 'react';
import dayjs from 'dayjs';
import { CopyOutlined } from '@ant-design/icons';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import Mobi from '@mobi-aliyun/runtime-embed-react';

const Basic: FC = () => {
  const location = useLocation();
  const { data } = location.state || {};
  const [result, setResult] = useState<API.GenabstractForMultiFileVO>();

  const [selectedText, setSelectedText] = useState('');
  const [isDrawerVisible, setIsDrawerVisible] = useState(false);
  const [buttonPosition, setButtonPosition] = useState({ x: 0, y: 0, visible: false });
  const markdownRef = useRef<HTMLDivElement>(null); // 新增 ref

  useEffect(() => {
    setResult(data);
  }, [data]);

  useEffect(() => {
    const handleTextSelection = () => {
      const selection = window.getSelection();
      if (selection && selection.toString().trim() !== '') {
        const range = selection.getRangeAt(0);
        const rect = range.getBoundingClientRect();
        setSelectedText(selection.toString());
        setButtonPosition({
          x: rect.left - 10,
          y: rect.top + window.scrollY - 40,
          visible: true,
        });
      } else {
        setSelectedText('');
        setButtonPosition((prev) => ({ ...prev, visible: false }));
      }
    };
    // 在 markdownRef.current 上监听 mouseup 事件
    const markdownElement = markdownRef.current;
    if (markdownElement) {
      markdownElement.addEventListener('mouseup', handleTextSelection);
    }
    return () => {
      if (markdownElement) {
        markdownElement.removeEventListener('mouseup', handleTextSelection);
      }
    };
  }, []);

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
    message.success('已复制到剪贴板');
  };

  const collapseItems = result?.items?.map((item) => ({
    key: item.id?.toString(),
    label: (
      <span style={{
        fontSize: '15px',       // 字体大小
        fontWeight: 400,        // 字体粗细
        fontFamily: 'Arial'     // 字体类型
      }}>
        {item.title || '无标题'}
      </span>
    ),
    children: <span style={{
      fontSize: '14px',       // 字体大小
      fontWeight: 300,        // 字体粗细
      fontFamily: 'Arial'     // 字体类型
    }}>{item.description}</span>
  })) || [];

  // const handleTextSelection = () => {
  //   const selection = window.getSelection();
  //   if (selection && selection.toString().trim() !== '') {
  //     const range = selection.getRangeAt(0);
  //     const rect = range.getBoundingClientRect();
  //     setSelectedText(selection.toString());
  //     setButtonPosition({
  //       x: rect.left - 10,  // 
  //       y: rect.top + window.scrollY - 40,   // 向上偏移
  //       visible: true
  //     });
  //   } else {
  //     setSelectedText('');
  //     setButtonPosition(prev => ({ ...prev, visible: false }));
  //   }
  // };

  return (
    <div>
      {buttonPosition.visible && (
        <Button
          type="primary"
          size="small"
          style={{
            position: 'absolute',
            left: `${buttonPosition.x}px`,
            top: `${buttonPosition.y}px`,
            zIndex: 1000
          }}
          onClick={() => {
            setIsDrawerVisible(true)
          }}
        >
          解释
        </Button>
      )}
      <Drawer
        title="AI助手"
        placement="right"
        onClose={() => setIsDrawerVisible(false)}
        open={isDrawerVisible}
        bodyStyle={{ padding: 0, margin: 0 }}
      >
        <Mobi
          src="https://runtime.mobiapp.cloud/174861027212666/apps/174866134069168/"
          data={{ Prompt: selectedText }}
        />
      </Drawer>
      <Card bordered={false}>
        <Row gutter={16}>
          {/* 左侧信息列 */}
          <Col span={12} style={{
            height: '100%',
            maxHeight: '400px', // 设置最大高度
            overflowY: 'auto',  // 垂直滚动
            paddingRight: '8px' // 防止滚动条遮挡内容
          }}>
            <Descriptions
              title="基本信息"
              column={1}
            >
              <Descriptions.Item
                label="文件列表"
                labelStyle={{ marginTop: '60px' }}
              >
                <List
                  style={{ width: '90%', marginTop: '10px' }}
                  itemLayout="horizontal"
                  dataSource={result?.fileNames}
                  renderItem={(item, index) =>
                    <List.Item>
                      <a
                        href={result?.fileUrls?.[index] + '?ci-process=doc-preview&dstType=html'}
                        target="_blank"
                        style={{
                          fontSize: '14px',
                          fontWeight: '400',
                          color: '#1677ff',
                          fontFamily: 'Arial, sans-serif',
                          textDecoration: 'none'
                        }}
                      >
                        {item}
                      </a>
                    </List.Item>}
                />
              </Descriptions.Item>
            </Descriptions>
          </Col>
          <Col span={12} style={{
            height: '100%',
            maxHeight: '400px', // 设置最大高度
            overflowY: 'auto',  // 垂直滚动
            paddingRight: '8px' // 防止滚动条遮挡内容
          }}>
            <Descriptions>
              <Descriptions.Item label="分析项目" labelStyle={{ marginTop: '100px' }}>
                <Collapse
                  ghost
                  items={collapseItems}
                  bordered={false}
                  style={{
                    marginTop: '50px',
                    width: '90%',
                    height: '100%',
                    border: 'none', // 确保无边框
                  }}
                  defaultActiveKey={['0']}
                />
              </Descriptions.Item>
            </Descriptions>
          </Col>
        </Row>
        <Divider style={{ marginBottom: 32 }} />
        <Descriptions title="生成结果" style={{ marginBottom: 32 }}>
          <Descriptions.Item label="创建时间">
            {result?.createTime ? dayjs(result.createTime).format('YYYY-MM-DD HH:mm:ss') : '暂无'}
          </Descriptions.Item>
        </Descriptions>
        <Card
          title="生成结果"
          style={{
            display: "flex",
            flexDirection: "column",
          }}
          styles={{
            body: {
              flex: 1,
              overflowY: "auto",
              padding: "16px",
            }
          }}
          tabBarExtraContent={
            <Button
              type="text"
              icon={<CopyOutlined />}
              onClick={() => copyToClipboard(result?.result || '')}
            />
          }
          tabProps={{
            size: 'large',
          }}
        >
          <div ref={markdownRef}>
            <ReactMarkdown
              key={Date.now()}
              remarkPlugins={[remarkGfm]}
              components={{
                table: ({ node, ...props }) => (
                  <div className="table-container">
                    <table
                      style={{
                        borderCollapse: 'collapse',
                        width: '100%',
                        margin: '16px 0',
                        border: '1px solid #e0e0e0',
                        borderRadius: '4px',
                        overflow: 'hidden',
                      }}
                      {...props}
                    />
                  </div>
                ),
                tr: ({ node, ...props }) => (
                  <tr
                    style={{
                      backgroundColor: 'var(--color-canvas-default, #ffffff)',
                      borderBottom: '1px solid #e0e0e0', // 改为底部边框（关键修改）
                    }}
                    {...props}
                  />
                ),
                th: ({ node, ...props }) => (
                  <th
                    style={{
                      padding: '8px 12px',
                      border: '1px solid #e0e0e0',
                      fontWeight: 600,
                      backgroundColor: 'var(--color-canvas-subtle, #f8f8f8)',
                      textAlign: 'left',
                    }}
                    {...props}
                  />
                ),
                td: ({ node, ...props }) => (
                  <td
                    style={{
                      padding: '8px 12px',
                      border: '1px solid #e0e0e0',
                    }}
                    {...props}
                  />
                ),
              }}
            >
              {result?.result || 'No content generated yet'}
            </ReactMarkdown>
          </div>
        </Card>
      </Card>
    </div>
  );
};

export default Basic;