import request from './request'

export const getUsers = (params) => request.get('/v1/sys/users', { params })

export const getUser = (id) => request.get(`/v1/sys/users/${id}`)

export const createUser = (data) => request.post('/v1/sys/users', data)

export const updateUser = (id, data) => request.put(`/v1/sys/users/${id}`, data)

export const deleteUser = (id) => request.delete(`/v1/sys/users/${id}`)

export const resetPassword = (id, data) => request.put(`/v1/sys/users/${id}/password`, data)

export const toggleUserStatus = (id, status) => request.post(`/v1/sys/users/${id}/status`, { status })

export const importUsers = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/v1/sys/users/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const exportUsers = (params) => request.get('/v1/sys/users/export', { params, responseType: 'blob' })
