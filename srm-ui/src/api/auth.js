import axios from 'axios'
import request from './request'

// Auth endpoints use a separate axios instance without /api prefix
const authRequest = axios.create({
  baseURL: '',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

export const login = (data) => authRequest.post('/auth/login', data).then(res => res.data)

export const logout = () => request.post('/auth/logout')

// Profile endpoint not implemented; user info comes from login response
export const getProfile = () => Promise.resolve({ data: null })

export const refreshToken = () => authRequest.post('/auth/refresh').then(res => res.data)

export const changePassword = (data) => request.put('/auth/password', data)
