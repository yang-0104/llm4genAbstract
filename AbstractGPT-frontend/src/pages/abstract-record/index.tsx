import { PageContainer } from '@ant-design/pro-components';
import { history, Outlet, useLocation, useMatch } from '@umijs/max';
import { Input } from 'antd';
import type { FC } from 'react';

type SearchProps = {
  children?: React.ReactNode;
};

const tabList = [
  {
    key: 'single',
    tab: '单文档摘要',
  },
  {
    key: 'multi',
    tab: '多文档摘要',
  },
];

const AbstractRecord: FC<SearchProps> = () => {
  const location = useLocation();
  let match = useMatch(location.pathname);
  const handleTabChange = (key: string) => {
    const url =
      match?.pathname === '/' ? '' : match?.pathname.substring(0, match.pathname.lastIndexOf('/'));
    switch (key) {
      case 'single':
        history.push(`${url}/single`);
        break;
      case 'multi':
        history.push(`${url}/multi`);
        break;
      // case 'projects':
      //   history.push(`${url}/projects`);
      //   break;
      default:
        break;
    }
  };

  const handleFormSubmit = (value: string) => {
    // eslint-disable-next-line no-console
    console.log(value);
  };

  /**
   * 获取当前页面的tab键
   * 
   * 该函数用于从当前页面的URL路径中提取出最后一个 '/' 后面的部分作为tab键，
   * 如果URL路径为空或根路径，则默认返回 'articles' 作为tab键
   * 
   * @returns {string} 当前页面的tab键
   */
  const getTabKey = () => {
    // 从URL路径中提取tab键
    const tabKey = location.pathname.substring(location.pathname.lastIndexOf('/') + 1);
    // 检查提取的tab键是否为空或根路径
    if (tabKey && tabKey !== '/') {
      // 如果tab键有效，返回该tab键
      return tabKey;
    }
    // 如果tab键为空或根路径，返回默认的tab键 'articles'
    return 'articles';
  };

  return (
    <PageContainer
      header={{
        title: '',
        breadcrumb: {},
      }}
      content={null}
      // content={
      //   <div style={{ textAlign: 'center' }}>
      //     {/* <Input.Search
      //       placeholder="请输入"
      //       enterButton="搜索"
      //       size="large"
      //       onSearch={handleFormSubmit}
      //       style={{ maxWidth: 522, width: '100%' }}
      //     /> */}
      //   </div>
      // }
      tabList={tabList}
      tabActiveKey={getTabKey()}
      onTabChange={handleTabChange}
    >
      <Outlet />
    </PageContainer>
  );
};

export default AbstractRecord;
