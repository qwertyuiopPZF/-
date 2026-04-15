import axios from 'axios'
import { useUserStore } from '../stores/user'

const http = axios.create({ baseURL: '/', timeout: 20000 })

http.interceptors.request.use((config) => {
  const t = useUserStore().token
  if (t) config.headers.Authorization = `Bearer ${t}`
  return config
})

http.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err.response?.status === 401) useUserStore().logout()
    return Promise.reject(err)
  }
)

export default http
