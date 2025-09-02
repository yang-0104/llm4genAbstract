// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** getAnalysisItems POST /api/chat/get/analysisItems */
export async function getAnalysisItemsUsingPost(body: number[], options?: { [key: string]: any }) {
  return request<API.BaseResponseGenAbstractForMultiFileItemResponseVO_>(
    '/api/chat/get/analysisItems',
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

/** sendMessage POST /api/chat/send */
export async function sendMessageUsingPost1(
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

/** sendMessageForAdjust POST /api/chat/sendForAdjust */
export async function sendMessageForAdjustUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.sendMessageForAdjustUsingPOSTParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseChatResponseVO_>('/api/chat/sendForAdjust', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** SseSubscribe GET /api/chat/SSE */
export async function sseSubscribeUsingGet(options?: { [key: string]: any }) {
  return request<API.SseEmitter>('/api/chat/SSE', {
    method: 'GET',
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

/** startFileAnalysisFromAnalysisItems POST /api/chat/start/fromAnalysisItems */
export async function startFileAnalysisFromAnalysisItemsUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.startFileAnalysisFromAnalysisItemsUsingPOSTParams,
  body: API.FileAnalysisRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponse>('/api/chat/start/fromAnalysisItems', {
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

/** startFileAnalysisFromFile POST /api/chat/start/fromFile */
export async function startFileAnalysisFromFileUsingPost1(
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

/** startFileAnalysisFromMultiFile POST /api/chat/start/fromMultiFile */
export async function startFileAnalysisFromMultiFileUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.startFileAnalysisFromMultiFileUsingPOSTParams,
  body: {
    /** files */
    files: any[];
  },
  options?: { [key: string]: any },
) {
  return request<API.BaseResponse>('/api/chat/start/fromMultiFile', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    params: {
      ...params,
    },
    data: body,
    ...(options || {}),
  });
}

/** startFileAnalysisFromText POST /api/chat/start/fromText */
export async function startFileAnalysisFromTextUsingPost1(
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
