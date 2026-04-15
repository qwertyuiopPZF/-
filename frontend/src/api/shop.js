import http from './http'

export const fetchShops = (params) => http.get('/api/shops', { params })
export const fetchShop = (id) => http.get(`/api/shops/${id}`)
export const addFavorite = (id) => http.post(`/api/shops/${id}/favorite`)
export const removeFavorite = (id) => http.delete(`/api/shops/${id}/favorite`)
