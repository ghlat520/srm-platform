import request from './request'

export const getOrders = (params) => request.get('/v1/purchase-orders', { params })

export const getOrder = (id) => request.get(`/v1/purchase-orders/${id}`)

export const createOrder = (data) => request.post('/v1/purchase-orders', data)

export const updateOrder = (id, data) => request.put(`/v1/purchase-orders/${id}`, data)

export const deleteOrder = (id) => request.delete(`/v1/purchase-orders/${id}`)

export const submitOrder = (id) => request.post(`/v1/purchase-orders/${id}/submit`)

export const approveOrder = (id, data) => request.post(`/v1/purchase-orders/${id}/approve`, null, { params: { approverId: 1 } })

export const rejectOrder = (id, data) => request.post(`/v1/purchase-orders/${id}/reject`, null, { params: { approverId: 1, reason: data?.reason || '' } })

export const cancelOrder = (id, data) => request.post(`/v1/purchase-orders/${id}/cancel`, null, { params: { reason: data?.reason || '' } })

export const closeOrder = (id) => request.post(`/v1/purchase-orders/${id}/close`)

export const getRequisitions = (params) => request.get('/v1/purchase-requisitions', { params })

export const createRequisition = (data) => request.post('/v1/purchase-requisitions', data)

export const exportOrders = (params) =>
  request.get('/v1/purchase-orders/export', { params, responseType: 'blob' })

// Dashboard summary - returns static data as fallback
export const getDashboardSummary = () => Promise.resolve({ data: null })
