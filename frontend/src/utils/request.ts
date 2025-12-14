import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { message } from 'ant-design-vue'
import { ApiResponse } from '@/types/meeting'

// 根据环境变量设置 API 基础 URL
const getBaseURL = () => {
  // 生产环境使用配置的服务器地址
  if (process.env.NODE_ENV === 'production') {
    return process.env.VUE_APP_API_BASE_URL || 'http://staging.hilfs.cn/api'
  }
  // 开发环境使用代理
  return '/api'
}

const service = axios.create({
  baseURL: getBaseURL(),
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 添加 token
    const token = localStorage.getItem('meeting_token')
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>): AxiosResponse<ApiResponse> => {
    const res = response.data
    if (res.code !== 200) {
      message.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败')) as any
    }
    // 返回完整的 response 对象，保持 AxiosResponse 结构
    return response
  },
  (error) => {
    console.error('响应错误:', error)
    message.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 封装 request 方法，返回 ApiResponse 类型
const requestWrapper = <T = any>(config: AxiosRequestConfig): Promise<ApiResponse<T>> => {
  return service.request<ApiResponse<T>>(config).then((response) => response.data)
}

export default requestWrapper

