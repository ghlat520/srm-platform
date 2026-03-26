import request from './request'

export const getSuppliers = (params) => request.get('/v1/suppliers', { params })

export const getSupplier = (id) => request.get(`/v1/suppliers/${id}`)

export const createSupplier = (data) => request.post('/v1/suppliers', data)

export const updateSupplier = (id, data) => request.put(`/v1/suppliers/${id}`, data)

export const deleteSupplier = (id) => request.delete(`/v1/suppliers/${id}`)

export const submitSupplierReview = (id) => request.post(`/v1/suppliers/${id}/status`, null, { params: { targetStatus: 'under_review' } })

export const approveSupplier = (id, data) => request.post(`/v1/suppliers/${id}/approve`, null, { params: { approved: true, reason: data?.comment || '' } })

export const rejectSupplier = (id, data) => request.post(`/v1/suppliers/${id}/approve`, null, { params: { approved: false, reason: data?.comment || '' } })

export const suspendSupplier = (id, data) => request.post(`/v1/suppliers/${id}/status`, { action: 'suspend', ...data })

export const blacklistSupplier = (id, data) => request.post('/v1/supplier-blacklist/blacklist', null, { params: { supplierId: id, reason: data?.reason || '', operator: 'admin' } })

export const removeFromBlacklist = (id) => request.post('/v1/supplier-blacklist/release', null, { params: { supplierId: id, operator: 'admin' } })

export const getBlacklist = (params) => request.get('/v1/supplier-blacklist', { params })

export const getSupplierCategories = () => request.get('/v1/supplier-categories')

export const createCategory = (data) => request.post('/v1/supplier-categories', data)

export const updateCategory = (id, data) => request.put(`/v1/supplier-categories/${id}`, data)

export const deleteCategory = (id) => request.delete(`/v1/supplier-categories/${id}`)

export const exportSuppliers = (params) =>
  request.get('/v1/suppliers/export', { params, responseType: 'blob' })
