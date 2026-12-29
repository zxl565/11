import request from './request'

/**
 * 个人中心接口封装（M1）
 */

// 查询个人资料：GET /api/user/profile
export async function fetchProfileApi() {
  const res = await request.get('/user/profile')
  return res.data
}

// 修改个人资料：PUT /api/user/profile  { email }
export async function updateProfileApi({ email }) {
  return request.put('/user/profile', { email })
}

// 上传头像：POST /api/user/avatar（multipart/form-data，字段名 file）
export async function uploadAvatarApi(file) {
  const formData = new FormData()
  formData.append('file', file)
  const res = await request.post('/user/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
  return res.data
}

// 修改密码：PUT /api/user/password  { oldPassword, newPassword }
export async function updatePasswordApi({ oldPassword, newPassword }) {
  return request.put('/user/password', { oldPassword, newPassword })
}
