import { layout } from "@/app";
import component from "@/locales/bn-BD/component";

/**
 * @name umi 的路由配置
 * @description 只支持 path,component,routes,redirect,wrappers,name,icon 的配置
 * @param path  path 只支持两种占位符配置，第一种是动态参数 :id 的形式，第二种是 * 通配符，通配符只能出现路由字符串的最后。
 * @param component 配置 location 和 path 匹配后用于渲染的 React 组件路径。可以是绝对路径，也可以是相对路径，如果是相对路径，会从 src/pages 开始找起。
 * @param routes 配置子路由，通常在需要为多个路径增加 layout 组件时使用。
 * @param redirect 配置路由跳转
 * @param wrappers 配置路由组件的包装组件，通过包装组件可以为当前的路由组件组合进更多的功能。 比如，可以用于路由级别的权限校验
 * @param name 配置路由的标题，默认读取国际化文件 menu.ts 中 menu.xxxx 的值，如配置 name 为 login，则读取 menu.ts 中 menu.login 的取值作为标题
 * @param icon 配置路由的图标，取值参考 https://ant.design/components/icon-cn， 注意去除风格后缀和大小写，如想要配置图标为 <StepBackwardOutlined /> 则取值应为 stepBackward 或 StepBackward，如想要配置图标为 <UserOutlined /> 则取值应为 user 或者 User
 * @doc https://umijs.org/docs/guides/routes
 */
export default [
  {
    path: '/user',
    layout: false,
    routes: [
      {
        path: '/user/login',
        layout: false,
        name: 'login',
        component: './user/login',
      },
      {
        path: '/user',
        redirect: '/user/login',
      },
      {
        name: 'register-result',
        icon: 'smile',
        path: '/user/register-result',
        component: './user/register-result',
      },
      {
        name: 'register',
        icon: 'smile',
        path: '/user/register',
        component: './user/register',
      },
      // {
      //   component: '404',
      //   path: '/*',
      // },
    ],
  },
  {
    path: '/dashboard',
    name: 'dashboard',
    icon: 'dashboard',
    hideInMenu: true,
    routes: [
      {
        path: '/dashboard',
        redirect: '/dashboard/analysis',
      },
      {
        name: 'analysis',
        icon: 'smile',
        path: '/dashboard/analysis',
        component: './dashboard/analysis',
      },
      {
        name: 'monitor',
        icon: 'smile',
        path: '/dashboard/monitor',
        component: './dashboard/monitor',
      },
      {
        name: 'workplace',
        icon: 'smile',
        path: '/dashboard/workplace',
        component: './dashboard/workplace',
      },
    ],
  },
  // {
  //   path: '/genAI',
  //   icon: 'smile',
  //   name: 'AI摘要',
  //   routes: [
  //     {
  //       path: '/genAI',
  //       redirect: '/genAI/test',
  //     },
  //     {
  //       name: 'basic',
  //       icon: 'smile',
  //       path: '/genAI/basic',
  //       component: './GenAI/basic',
  //     },
  //     {
  //       name: 'yupi',
  //       icon: 'smile',
  //       path: '/genAI/yupi',
  //       component: './GenAI/yupi',
  //     },
  //     {
  //       name: '基本分析',
  //       icon: 'smile',
  //       path: '/genAI/test',
  //       component: './GenAI/test',
  //     },
  //   ],
  // },
  {
    path: '/test',
    icon: 'smile',
    name: '单文档摘要',
    component: './test'
  },
  {
    path: '/multi-analysis',
    icon: 'fileAddOutlined',
    name: '多文档摘要',
    component: './multi-analysis',
  },
  {
    path: '/multi-analysis-result',
    icon: 'fileAddOutlined',
    name: '多文档摘要结果',
    hideInMenu: true,
    component: './multi-analysis-result',
  },
  {
    path: '/abstract-record',
    icon: 'historyOutlined',
    name: '摘要记录',
    component: './abstract-record',
    routes: [
      {
        path: '/abstract-record',
        redirect: '/abstract-record/single',
      },
      {
        name: 'single',
        path: '/abstract-record/single',
        hideInMenu: true,
        component: './abstract-record/single',
      },
      {
        name: 'multi',
        path: '/abstract-record/multi',
        hideInMenu: true,
        component: './abstract-record/multi',
      }
    ]
  },
  {
    path: '/abstract-record-details',
    name: '摘要记录详情',
    hideInMenu: true,
    component: './abstract-record-details',
  },
  {
    path: '/multi-abstract-record-details',
    name: '多文档摘要记录详情',
    hideInMenu: true,
    component: './multi-abstract-record-details',
  },
  {
    path: '/fileupload',
    icon: 'readOutlined',
    name: '高级分析',
    component: './fileupload'
  },
  {
    path: '/advanced-analysis',
    icon: 'smile',
    name: '高级分析',
    hideInMenu: true,
    component: './advanced-analysis'
  },
  {
    path: '/filelist',
    icon: 'fileSearchOutlined',
    name: '文档空间',
    component: './filelist'
  },
  {
    path: '/model',
    icon: 'productOutlined',
    name: '模型管理',
    component: './model'
  },
  {
    path: '/mobi',
    icon: 'productOutlined',
    name: '魔笔测试',
    hideInMenu: true,
    component: './mobi'
  },
  // {
  //   path: '/list',
  //   icon: 'table',
  //   name: 'list',
  //   routes: [
  //     {
  //       path: '/list/search',
  //       name: 'search-list',
  //       component: './list/search',
  //       routes: [
  //         {
  //           path: '/list/search',
  //           redirect: '/list/search/articles',
  //         },
  //         {
  //           name: 'articles',
  //           icon: 'smile',
  //           path: '/list/search/articles',
  //           component: './list/search/articles',
  //         },
  //         {
  //           name: 'projects',
  //           icon: 'smile',
  //           path: '/list/search/projects',
  //           component: './list/search/projects',
  //         },
  //         {
  //           name: 'applications',
  //           icon: 'smile',
  //           path: '/list/search/applications',
  //           component: './list/search/applications',
  //         },
  //       ],
  //     },
  //     {
  //       path: '/list',
  //       redirect: '/list/table-list',
  //     },
  //     {
  //       name: 'table-list',
  //       icon: 'smile',
  //       path: '/list/table-list',
  //       component: './table-list',
  //     },
  //     {
  //       name: 'basic-list',
  //       icon: 'smile',
  //       path: '/list/basic-list',
  //       component: './list/basic-list',
  //     },
  //     {
  //       name: 'card-list',
  //       icon: 'smile',
  //       path: '/list/card-list',
  //       component: './list/card-list',
  //     },
  //   ],
  // },
  // {
  //   path: '/profile',
  //   name: 'profile',
  //   icon: 'profile',
  //   routes: [
  //     {
  //       path: '/profile',
  //       redirect: '/profile/basic',
  //     },
  //     {
  //       name: 'basic',
  //       icon: 'smile',
  //       path: '/profile/basic',
  //       component: './profile/basic',
  //     },
  //     {
  //       name: 'advanced',
  //       icon: 'smile',
  //       path: '/profile/advanced',
  //       component: './profile/advanced',
  //     },
  //   ],
  // },
  // {
  //   name: 'result',
  //   icon: 'CheckCircleOutlined',
  //   path: '/result',
  //   routes: [
  //     {
  //       path: '/result',
  //       redirect: '/result/success',
  //     },
  //     {
  //       name: 'success',
  //       icon: 'smile',
  //       path: '/result/success',
  //       component: './result/success',
  //     },
  //     {
  //       name: 'fail',
  //       icon: 'smile',
  //       path: '/result/fail',
  //       component: './result/fail',
  //     },
  //   ],
  // },
  // {
  //   name: 'exception',
  //   icon: 'warning',
  //   path: '/exception',
  //   routes: [
  //     {
  //       path: '/exception',
  //       redirect: '/exception/403',
  //     },
  //     {
  //       name: '403',
  //       icon: 'smile',
  //       path: '/exception/403',
  //       component: './exception/403',
  //     },
  //     {
  //       name: '404',
  //       icon: 'smile',
  //       path: '/exception/404',
  //       component: './exception/404',
  //     },
  //     {
  //       name: '500',
  //       icon: 'smile',
  //       path: '/exception/500',
  //       component: './exception/500',
  //     },
  //   ],
  // },
  {
    name: '个人信息',
    icon: 'user',
    path: '/account',
    component: './account/settings',
  },
  {
    path: '/',
    redirect: '/test',
  },
  {
    component: '404',
    path: '/*',
  },
];
