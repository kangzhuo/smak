import { request } from './request'
export const listFavorites = (params) => request({ url: '/api/favorites', data: params })
export const addFavorite = (data) => request({ url: '/api/favorites', method: 'POST', data })
export const removeFavorite = (id) => request({ url: `/api/favorites/${id}`, method: 'DELETE' })
export const removeFavoriteByRecord = (recordId) => request({ url: `/api/favorites/by-record/${recordId}`, method: 'DELETE' })
