import http from './http'

export const fetchCategories = () => http.get('/api/categories')
