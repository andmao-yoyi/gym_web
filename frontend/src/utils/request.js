import axios from 'axios'
import { Message } from 'element-ui'
import router from '../router'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use(cfg => {
  const token = localStorage.getItem('token')
  if (token) cfg.headers['token'] = token
  return cfg
})

service.interceptors.response.use(
  resp => {
    const data = resp.data
    if (data && data.code !== 200) {
      Message.error(data.msg || '请求失败')
      return Promise.reject(data)
    }
    return data
  },
  err => {
    if (err.response && err.response.status === 401) {
      Message.error('登录已失效，请重新登录')
      localStorage.clear()
      router.push('/login')
    } else {
      Message.error(err.message || '网络异常')
    }
    return Promise.reject(err)
  }
)

export default service
