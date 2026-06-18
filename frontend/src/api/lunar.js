import { request } from './request'

const encode = (value) => encodeURIComponent(String(value))

export const getTodayLunar = () => request({ url: '/api/lunar/today' })
export const getLunarDate = (date) => request({ url: `/api/lunar/date?date=${encode(date)}` })
export const getLunarMonth = (year, month) => request({ url: `/api/lunar/month?year=${encode(year)}&month=${encode(month)}` })
export const getJiri = (params) => request({ url: `/api/lunar/jiri?type=${encode(params.type)}&startDate=${encode(params.startDate)}&endDate=${encode(params.endDate)}` })
