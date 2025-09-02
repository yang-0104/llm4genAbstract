// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** sendMessage POST /api/agent/send */
export async function sendMessageUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.sendMessageUsingPOSTParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseChatResponseVO_>('/api/agent/send', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** startFileAnalysisFromFile POST /api/agent/start/fromFile */
export async function startFileAnalysisFromFileUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.startFileAnalysisFromFileUsingPOSTParams,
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

  return request<API.BaseResponseChatResponseVO_>('/api/agent/start/fromFile', {
    method: 'POST',
    params: {
      ...params,
    },
    data: formData,
    requestType: 'form',
    ...(options || {}),
  });
}

/** startFileAnalysisFromMultiFiles POST /api/agent/start/fromMultiFiles */
export async function startFileAnalysisFromMultiFilesUsingPost(
  body: {
    /** file */
    file: any[];
  },
  options?: { [key: string]: any },
) {

  const formData = new FormData(); // 关键：必须用 FormData
  body.file.forEach(file => formData.append('file', file)); // 字段名需与后端 @RequestPart("file") 一致

  return request<API.BaseResponseChatResponseVO_>('/api/agent/start/fromMultiFiles', {
    method: 'POST',
    data: formData,
    ...(options || {}),
  });
}

/** startFileAnalysisFromText POST /api/agent/start/fromText */
export async function startFileAnalysisFromTextUsingPost(
  body: API.GenChartByAiFromTextRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseChatResponseVO_>('/api/agent/start/fromText', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
