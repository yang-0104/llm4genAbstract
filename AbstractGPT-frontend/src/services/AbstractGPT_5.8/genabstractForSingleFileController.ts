// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** listMyGenabstractForSingleFileVO POST /api/GenabstractForSingleFile/my/list/page/vo */
export async function listMyGenabstractForSingleFileVoUsingPost(
  body: API.GenabstractForSingleFileQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageGenabstractForSingleFileVO_>(
    '/api/GenabstractForSingleFile/my/list/page/vo',
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      data: body,
      ...(options || {}),
    },
  );
}
