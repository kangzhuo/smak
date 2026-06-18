import { request } from './request'
export const getProfile = () => request({ url: '/api/user/profile' })
export const updateProfile = (data) => request({ url: '/api/user/profile', method: 'PUT', data })
export const getSettings = () => request({ url: '/api/user/settings' })
export const updateSettings = (data) => request({ url: '/api/user/settings', method: 'PUT', data })
