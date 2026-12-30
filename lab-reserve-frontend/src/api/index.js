import request from './request'

// 认证
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getMe = () => request.get('/auth/me')

// 用户管理
export const getUserPage = (params) => request.get('/users', { params })
export const getUser = (id) => request.get(`/users/${id}`)
export const createUser = (data) => request.post('/users', data)
export const updateUser = (id, data) => request.put(`/users/${id}`, data)
export const deleteUser = (id) => request.delete(`/users/${id}`)
export const toggleUserEnabled = (id, enabled) => request.put(`/users/${id}/enabled`, null, { params: { enabled } })

// 角色管理
export const getRoleList = () => request.get('/roles')
export const getRole = (id) => request.get(`/roles/${id}`)
export const getRolePermissions = (id) => request.get(`/roles/${id}/permissions`)
export const createRole = (data) => request.post('/roles', data)
export const updateRole = (id, data) => request.put(`/roles/${id}`, data)
export const deleteRole = (id) => request.delete(`/roles/${id}`)
export const getAllPermissions = () => request.get('/roles/all-permissions')

// 实验室
export const getLabPage = (params) => request.get('/labs', { params })
export const getAllLabs = () => request.get('/labs/all')
export const getLab = (id) => request.get(`/labs/${id}`)
export const createLab = (data) => request.post('/labs', data)
export const updateLab = (id, data) => request.put(`/labs/${id}`, data)
export const deleteLab = (id) => request.delete(`/labs/${id}`)

// 设备
export const getDevicePage = (params) => request.get('/devices', { params })
export const getDevicesByLab = (labId) => request.get(`/devices/lab/${labId}`)
export const getDevice = (id) => request.get(`/devices/${id}`)
export const createDevice = (data) => request.post('/devices', data)
export const updateDevice = (id, data) => request.put(`/devices/${id}`, data)
export const deleteDevice = (id) => request.delete(`/devices/${id}`)

// 预约
export const getReservationPage = (params) => request.get('/reservations', { params })
export const getReservation = (id) => request.get(`/reservations/${id}`)
export const createReservation = (data) => request.post('/reservations', data)
export const approveReservation = (id, data) => request.post(`/reservations/${id}/approve`, data)
export const deleteReservation = (id) => request.delete(`/reservations/${id}`)
