import { request } from './request'
export const getTodayLunar = () => request({ url: '/api/lunar/today' })
export const getLunarDate = (date) => request({ url: `/api/lunar/date?date=${date}` })
export const getLunarMonth = (year, month) => request({ url: `/api/lunar/month?year=${year}&month=${month}` })
export const getJiri = (params) => request({ url: `/api/lunar/jiri?type=${params.type}&startDate=${params.startDate}&endDate=${params.endDate}` })
