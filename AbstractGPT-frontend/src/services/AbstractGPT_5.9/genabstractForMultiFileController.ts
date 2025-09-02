// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** listMyGenabstractForMultiFileVO POST /api/GenabstractForMultiFile/my/list/page/vo */
export async function listMyGenabstractForMultiFileVoUsingPost(
  body: API.GenabstractForMultiFileQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageGenabstractForMultiFileVO_>(
    '/api/GenabstractForMultiFile/my/list/page/vo',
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
