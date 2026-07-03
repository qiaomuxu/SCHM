import request from './request'

// 仪表盘概览
export function getDashboard() {
  return request.get('/statistics/dashboard')
}

// 管理员统计
export function getAdminStatistics() {
  return request.get('/statistics/admin')
}

// 科室预约统计
export function getDepartmentStats() {
  return request.get('/statistics/department')
}

// 周统计
export function getWeeklyStatistics() {
  return request.get('/statistics/weekly')
}

// 预约趋势
export function getAppointmentTrend(startDate, endDate) {
  return request.get('/statistics/trend', { params: { startDate, endDate } })
}
