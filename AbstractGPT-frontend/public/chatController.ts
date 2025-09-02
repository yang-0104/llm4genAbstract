// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** sendMessage POST /api/chat/send */
export async function sendMessageUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.sendMessageUsingPOST1Params,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseChatResponseVO_>('/api/chat/send', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** startAdvancedAnalysis POST /api/chat/start/AdvancedAnalysis */
export async function startAdvancedAnalysisUsingPost(
  body: {},
  file?: File,
  options?: { [key: string]: any },
) {
  const formData = new FormData();

  if (file) {
    formData.append('file', file);
  }

  Object.keys(body).forEach((ele) => {
    const item = (body as any)[ele];

    if (item !== undefined && item !== null) {
      if (typeof item === 'object' && !(item instanceof File)) {
        if (item instanceof Array) {
          item.forEach((f) => formData.append(ele, f || ''));
        } else {
          formData.append(ele, JSON.stringify(item));
        }
      } else {
        formData.append(ele, item);
      }
    }
  });

  return request<API.BaseResponseAiReadRecordVO_>('/api/chat/start/AdvancedAnalysis', {
    method: 'POST',
    data: formData,
    requestType: 'form',
    ...(options || {}),
  });
}

/** startFileAnalysisFromFile POST /api/chat/start/fromFile */
export async function startFileAnalysisFromFileUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.startFileAnalysisFromFileUsingPOST1Params,
  body: {},
  file?: File,
  options?: { [key: string]: any },
) {
  const formData = new FormData();

  if (file) {
    formData.append('file', file);
  }

  Object.keys(body).forEach((ele) => {
    const item = (body as any)[ele];

    if (item !== undefined && item !== null) {
      if (typeof item === 'object' && !(item instanceof File)) {
        if (item instanceof Array) {
          item.forEach((f) => formData.append(ele, f || ''));
        } else {
          formData.append(ele, JSON.stringify(item));
        }
      } else {
        formData.append(ele, item);
      }
    }
  });

  return request<API.BaseResponseChatResponseVO_>('/api/chat/start/fromFile', {
    method: 'POST',
    params: {
      ...params,
    },
    data: formData,
    requestType: 'form',
    ...(options || {}),
  });
}

/** startFileAnalysisFromText POST /api/chat/start/fromText */
export async function startFileAnalysisFromTextUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.startFileAnalysisFromTextUsingPOST1Params,
  body: API.GenChartByAiFromTextRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseChatResponseVO_>('/api/chat/start/fromText', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    params: {
      ...params,
    },
    data: body,
    ...(options || {}),
  });
}
