import axios, {type AxiosResponse, type InternalAxiosRequestConfig} from 'axios'
import router from '@/router'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 50000,
  headers: {'Content-Type': 'application/json;charset=utf-8'}
})

service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    return config
  },
  (error: any) => {
    console.error('Request interceptor error:', error)
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response: AxiosResponse<R>) => {
    // 如果响应是二进制数据，则直接返回response对象（用于文件下载、Excel导出、图片显示等）
    if (response.config.responseType === 'blob' || response.config.responseType === 'arraybuffer') {
      return response
    }
    const {code, msg, data} = response.data
    if (code === 0) {
      return data
    }
    ElMessage.error(msg || '系统出错')
    return Promise.reject(new Error(msg || 'Error'))
  },
  async (error: any) => {
    console.error('Response interceptor error:', error)
    const {config, response} = error
    // 网络错误或服务器无响应
    if (!response) {
      ElMessage.error('网络连接失败，请检查网络设置')
      return Promise.reject(error)
    }
    if (response.status === 401) {
      await redirectToLogin('会话过期，请重新登录')
      return Promise.reject(new Error('Access Token Invalid'))
    }
    return Promise.reject(error.message)
  }
)

async function redirectToLogin(message: string = '请重新登录'): Promise<void> {
  try {
    ElNotification({
      title: '提示',
      message,
      type: 'warning',
      duration: 3000
    })

    // 跳转到登录页，保留当前路由用于登录后跳转
    const currentPath = router.currentRoute.value.fullPath
    await router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
  } catch (error) {
    console.error('Redirect to login error:', error)
  }
}

export default service
