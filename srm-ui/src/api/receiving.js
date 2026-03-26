import request from './request'

// ASN - Advance Shipping Notice
export const getASNList = (params) => request.get('/v1/asns', { params })
export const getASN = (id) => request.get(`/v1/asns/${id}`)
export const createASN = (data) => request.post('/v1/asns', data)
export const confirmASN = (id, data) => request.post(`/v1/asns/${id}/confirm-receipt`, data)

// Goods Receiving
export const getReceipts = (params) => request.get('/v1/goods-receiving', { params })
export const getReceipt = (id) => request.get(`/v1/goods-receiving/${id}`)
export const createReceipt = (data) => request.post('/v1/goods-receiving', data)
export const confirmReceipt = (id, data) => request.post(`/v1/goods-receiving/${id}/confirm`, data)

// Quality Inspections
export const getInspections = (params) => request.get('/v1/quality-inspections', { params })
export const getInspection = (id) => request.get(`/v1/quality-inspections/${id}`)
export const createInspection = (data) => request.post('/v1/quality-inspections', data)
export const submitInspection = (id, data) => request.post(`/v1/quality-inspections/${id}/submit`, data)

// Inspection Templates
export const getTemplates = (params) => request.get('/v1/inspection-templates', { params })
export const getTemplate = (id) => request.get(`/v1/inspection-templates/${id}`)
export const createTemplate = (data) => request.post('/v1/inspection-templates', data)
export const updateTemplate = (id, data) => request.put(`/v1/inspection-templates/${id}`, data)
export const deleteTemplate = (id) => request.delete(`/v1/inspection-templates/${id}`)

// Return Orders
export const getReturns = (params) => request.get('/v1/return-orders', { params })
export const getReturn = (id) => request.get(`/v1/return-orders/${id}`)
export const createReturn = (data) => request.post('/v1/return-orders', data)
export const confirmReturn = (id, data) => request.post(`/v1/return-orders/${id}/approve`, data)
