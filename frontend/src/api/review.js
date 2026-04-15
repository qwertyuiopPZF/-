import http from './http'

export const fetchReviews = (shopId) => http.get(`/api/shops/${shopId}/reviews`)
export const postReview = (shopId, data) => http.post(`/api/shops/${shopId}/reviews`, data)
