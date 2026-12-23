// @ts-ignore
/* eslint-disable */

/**
 * 意图识别API
 * 用于识别用户输入的意图并返回对应的操作指令
 * */

import { request, type RequestOptions } from '@/utils/request';

/** 意图识别结果类型 */
export interface IntentResult {
  intent: string;
  action: string;
  params: Record<string, any>;
  response: string;
}

/** 意图识别响应类型 */
export interface IntentResponse {
  code: number;
  message: string;
  data: IntentResult;
}

/**
 * 意图识别接口
 * @param message 用户输入的消息
 * @param options 请求选项
 * @returns 意图识别结果
 */
export async function recognizeIntent(
  message: string,
  options?: RequestOptions,
): Promise<IntentResponse> {
  return request<IntentResponse>('/api/intent/recognize', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: { message },
    ...(options || {}),
  });
}

/**
 * 意图识别服务测试接口
 * @param options 请求选项
 */
export async function testIntentService(options?: RequestOptions) {
  return request<{
    code: number;
    message: string;
    data: {
      service: string;
      version: string;
    };
  }>('/api/intent/test', {
    method: 'GET',
    ...(options || {}),
  });
}
