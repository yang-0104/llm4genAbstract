// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** getInputArticleTextVOById GET /api/inputArticleText/get */
export async function getInputArticleTextVoByIdUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getInputArticleTextVOByIdUsingGETParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseInputArticleText_>('/api/inputArticleText/get', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}
