import http from './http'

export const fetchMe = () => http.get('/api/user/me')
export const fetchMyReviews = () => http.get('/api/user/reviews')
