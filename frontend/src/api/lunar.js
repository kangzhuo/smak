import { request } from './request'
export const getTodayLunar = () => request({ url: '/api/lunar/today' })
export const getLunarDate = (date) => request({ url: '/api/lunar/date', data: { date } })
export const getLunarMonth = (year, month) => request({ url: '/api/lunar/month', data: { year, month } })
export const getJiri = (params) => request({ url: '/api/lunar/jiri', data: params })
