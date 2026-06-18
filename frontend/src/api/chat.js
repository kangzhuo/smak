import { request } from './request'
export const askChat = (data) => request({ url: '/api/chat/ask', method: 'POST', data })
export const getChatHistory = (params) => request({ url: '/api/chat/history', data: params })
