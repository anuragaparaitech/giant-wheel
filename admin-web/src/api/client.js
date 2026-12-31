import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
})

// Send the login token with every request except login and register
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('adminToken')

  if (token && !config.url.startsWith('/api/auth/')) {
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
})

export default api