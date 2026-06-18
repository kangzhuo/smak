import { request } from './request'
export const register = (data) => request({ url: '/api/auth/register', method: 'POST', data })
export const login = (data) => request({ url: '/api/auth/login', method: 'POST', data })
export const me = () => request({ url: '/api/auth/me' })
export const logout = () => request({ url: '/api/auth/logout', method: 'POST' })
