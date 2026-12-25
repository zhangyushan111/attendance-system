import request from './request'

// ---- 认证 ----
export const login = (data) => request.post('/auth/login', data)

// ---- 人脸 ----
export const registerFace = (image) => request.post('/face/register', { image })
export const checkinByFace = (image) => request.post('/face/checkin', { image })

// ---- 考勤 ----
export const getMyRecords = (month) => request.get('/attendance/my', { params: { month } })
export const getReport = (month, deptId) => request.get('/attendance/report', { params: { month, deptId } })
export const fixRecord = (data) => request.post('/attendance/fix', data)

// ---- 申请审批 ----
export const submitApply = (data) => request.post('/leave', data)
export const getMyApplies = () => request.get('/leave/my')
export const getPendingApplies = () => request.get('/leave/pending')
export const approveApply = (id, data) => request.post(`/leave/${id}/approve`, data)

// ---- 管理 ----
export const listUsers = (deptId) => request.get('/admin/user/list', { params: { deptId } })
export const addUser = (data) => request.post('/admin/user', data)
export const updateUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, null, { params: { status } })
export const listDepts = () => request.get('/admin/dept/list')
export const addDept = (data) => request.post('/admin/dept', data)
export const listPendingFaces = () => request.get('/admin/face/pending')
export const auditFace = (id, pass, remark) => request.post(`/admin/face/${id}/audit`, null, { params: { pass, remark } })
