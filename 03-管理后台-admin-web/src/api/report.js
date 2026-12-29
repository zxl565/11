import request from './request'

/**
 * 接口封装：路径与 Spring Boot 后端（report-system-backend）一一对应
 * 后端统一返回 Result{code,msg,data}，axios 响应拦截器已解包
 */

// 登录：POST /api/auth/login  { username, password } -> { token, username, role }
export async function loginApi({ username, password }) {
  const res = await request.post('/auth/login', { username, password })
  return res.data
}

// 分页查询填报数据：GET /api/report/page?pageNum=&pageSize=&status=
export async function fetchReportPage({ pageNum = 1, pageSize = 10, status } = {}) {
  const params = { pageNum, pageSize }
  if (status !== undefined && status !== null && status !== '') {
    params.status = status
  }
  const res = await request.get('/report/page', { params })
  return res.data // { total, list }
}

// 我的填报：GET /api/report/mine?pageNum=&pageSize=&status=
export async function fetchMyReportPage({ pageNum = 1, pageSize = 10, status } = {}) {
  const params = { pageNum, pageSize }
  if (status !== undefined && status !== null && status !== '') {
    params.status = status
  }
  const res = await request.get('/report/mine', { params })
  return res.data
}

// 填报提交（含图片上传）：POST /api/report/submit（multipart/form-data）
export async function submitReport({ title, content, file }) {
  const formData = new FormData()
  formData.append('title', title)
  if (content) formData.append('content', content)
  if (file) formData.append('file', file)
  const res = await request.post('/report/submit', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
  return res
}

// 审核（仅管理员）：PUT /api/report/audit/{id}  { status: 1通过 / 2驳回 }
export async function auditReport(id, status) {
  const res = await request.put(`/report/audit/${id}`, { status })
  return res
}

// 统计：GET /api/report/stats -> { statusList: [{status,cnt}], monthList: [{month,cnt}] }
export async function fetchReportStats() {
  const res = await request.get('/report/stats')
  return res.data
}
