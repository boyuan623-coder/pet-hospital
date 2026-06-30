import request from '@/utils/request'

// 创建预约（后台通用）
export function createAppointment(data) {
  return request({
    url: '/appointment',
    method: 'post',
    data
  })
}

// 分页查询预约（医生 / 管理员）
export function getAppointmentPage(params) {
  return request({
    url: '/appointment/page',
    method: 'get',
    params
  })
}

// 完成就诊
export function completeAppointment(id) {
  return request({
    url: `/appointment/complete/${id}`,
    method: 'post'
  })
}

export function finishAppointment(id) {
  return completeAppointment(id)
}

// 取消预约
export function cancelAppointment(id) {
  return request({
    url: `/appointment/cancel/${id}`,
    method: 'post'
  })
}

// 确认预约
export function confirmAppointment(id) {
  return request({
    url: `/appointment/confirm/${id}`,
    method: 'post'
  })
}

// 主人查询排班
export function getOwnerScheduleList(params) {
  return request({
    url: '/appointment/owner/schedule',
    method: 'get',
    params
  })
}

// 主人预约
export function reserveAppointment(data) {
  return request({
    url: '/appointment/reserve',
    method: 'post',
    data
  })
}

// 支付
export function payAppointment(id) {
  return request({
    url: `/appointment/pay/${id}`,
    method: 'post'
  })
}

// 主人查看自己的预约记录
export function getMyAppointmentPage(params) {
  return request({
    url: '/appointment/owner/page',
    method: 'get',
    params
  })
}