import request from './request'

/**
 * M8 操作日志接口封装（仅管理员可访问）
 */

// 分页查询日志：GET /api/operlog/page?pageNum=&pageSize=&username=&operation=
export async function fetchOperLogPage({ pageNum = 1, pageSize = 10, username = '', operation = '' } = {}) {
  const params = { pageNum, pageSize }
  if (username) params.username = username
  if (operation) params.operation = operation
  const res = await request.get('/operlog/page', { params })
  return res.data // { total, list }
}
