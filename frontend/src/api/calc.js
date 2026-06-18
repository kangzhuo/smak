import { request } from './request'
export const calculateBazi = (data) => request({ url: '/api/calc/bazi', method: 'POST', data })
export const calculateConstellation = (data) => request({ url: '/api/calc/constellation', method: 'POST', data })
export const calculateTarot = (data) => request({ url: '/api/calc/tarot', method: 'POST', data })
export const calculateName = (data) => request({ url: '/api/calc/name', method: 'POST', data })
export const calculateZodiac = (data) => request({ url: '/api/calc/zodiac', method: 'POST', data })
export const calculateCharacter = (data) => request({ url: '/api/calc/character', method: 'POST', data })
export const getHistory = (params) => request({ url: '/api/calc/history', data: params })
export const getRecord = (id) => request({ url: `/api/calc/records/${id}` })
