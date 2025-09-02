// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** listMyModel POST /api/model/my/list */
export async function listMyModelUsingPost(options?: { [key: string]: any }) {
  return request<API.BaseResponseListModel_>('/api/model/my/list', {
    method: 'POST',
    ...(options || {}),
  });
}
