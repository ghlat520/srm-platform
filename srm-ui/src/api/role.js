import request from './request'

export const getRoles = (params) => request.get('/v1/sys/roles', { params })

export const getRole = (id) => request.get(`/v1/sys/roles/${id}`)

export const createRole = (data) => request.post('/v1/sys/roles', data)

export const updateRole = (id, data) => request.put(`/v1/sys/roles/${id}`, data)

export const deleteRole = (id) => request.delete(`/v1/sys/roles/${id}`)

export const getRolePermissions = (id) => request.get(`/v1/sys/roles/${id}/permissions`)

export const updateRolePermissions = (id, permissions) =>
  request.post(`/v1/sys/roles/${id}/menus`, permissions)

export const getMenuTree = () => request.get('/v1/sys/menus/tree')
