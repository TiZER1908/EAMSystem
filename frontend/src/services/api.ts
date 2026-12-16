import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

let isRedirecting = false

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('eam_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status

    if (status === 401 || status === 403) {
      const currentPath = window.location.pathname
      const isLoginPage = currentPath.endsWith('/login') || currentPath.includes('/login')
      if (isLoginPage) {
        return Promise.reject(error)
      }
    }

    if (status === 401) {
      localStorage.removeItem('eam_token')
      localStorage.removeItem('eam_user')
      window.location.href = '/login'
      return Promise.reject(error)
    }

    const isBackendDown = !error.response || status === 502 || status === 503

    if (isBackendDown && !isRedirecting) {
      isRedirecting = true

      const userStr = localStorage.getItem('eam_user')
      let isAdmin = false

      if (userStr) {
        try {
          const user = JSON.parse(userStr)
          isAdmin = user.role === 'ADMIN'
        } catch (e) {
          console.error('Ошибка парсинга пользователя', e)
        }
      }

      if (isAdmin) {
        const monitoringUrl = import.meta.env.VITE_MONITORING_URL || 'http://localhost:5174'
        window.location.href = monitoringUrl
      } else {
        localStorage.removeItem('eam_token')
        localStorage.removeItem('eam_user')
        alert('Система временно недоступна. Пожалуйста, попробуйте позже.')
        window.location.href = '/login'
      }
    }

    return Promise.reject(error)
  },
)

export default api
