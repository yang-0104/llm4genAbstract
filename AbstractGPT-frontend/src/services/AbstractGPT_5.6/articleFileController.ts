// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** addArticleFile POST /api/article/add */
export async function addArticleFileUsingPost(
  body: API.ArticleFileAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong_>('/api/article/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** deleteArticleFile POST /api/article/delete */
export async function deleteArticleFileUsingPost(
  body: API.DeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/article/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** editArticleFile POST /api/article/edit */
export async function editArticleFileUsingPost(
  body: API.ArticleFileEditRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/article/edit', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** enterAiRead POST /api/article/enterAiRead */
export async function enterAiReadUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.enterAiReadUsingPOSTParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseAiReadRecordVO_>('/api/article/enterAiRead', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** getArticleFileById GET /api/article/get/vo */
export async function getArticleFileByIdUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getArticleFileByIdUsingGETParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseArticleFileVO_>('/api/article/get/vo', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** listArticleFileByPage POST /api/article/list/page */
export async function listArticleFileByPageUsingPost(
  body: API.ArticleFileQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageArticleFile_>('/api/article/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** listArticleFileVOByPage POST /api/article/list/page/vo */
export async function listArticleFileVoByPageUsingPost(
  body: API.ArticleFileQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageArticleFileVO_>('/api/article/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** listMyArticleFileVOByPage POST /api/article/my/list/page/vo */
export async function listMyArticleFileVoByPageUsingPost(
  body: API.ArticleFileQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageArticleFileVO_>('/api/article/my/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** updateArticleFile POST /api/article/update */
export async function updateArticleFileUsingPost(
  body: API.ArticleFileUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/article/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
