// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** listMyAiReadRecordVO GET /api/AiReadRecord/my/list/vo */
export async function listMyAiReadRecordVoUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listMyAiReadRecordVOUsingGETParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseListAiReadRecordVO_>('/api/AiReadRecord/my/list/vo', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}
