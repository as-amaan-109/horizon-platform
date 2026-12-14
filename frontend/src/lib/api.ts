import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios'
import { getSession, signOut } from 'next-auth/react'

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080'

export const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000,
})

api.interceptors.request.use(
  async (config: InternalAxiosRequestConfig) => {
    const session = await getSession()
    if (session?.accessToken) {
      config.headers.Authorization = `Bearer ${session.accessToken}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    if (error.response?.status === 401) {
      if (typeof window !== 'undefined') {
        await signOut({ callbackUrl: '/auth/signin' })
      }
    }
    return Promise.reject(error)
  }
)

export interface ApiResponse<T> {
  data: T
  message?: string
}

export interface PaginatedResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
  hasNext: boolean
  hasPrevious: boolean
}

export interface ErrorResponse {
  timestamp: string
  status: number
  error: string
  code: string
  message: string
  details?: Record<string, string> | string
  path: string
}

export const handleApiError = (error: unknown): string => {
  if (axios.isAxiosError(error)) {
    const response = error.response?.data as ErrorResponse | undefined
    if (response?.message) return response.message
    if (response?.details && typeof response.details === 'object') {
      return Object.values(response.details).join(', ')
    }
    return error.message
  }
  return 'An unexpected error occurred'
}

export default api