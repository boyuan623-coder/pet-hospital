import request from '@/utils/request'

/**
 * 医生查看自己一周排班
 */
export function getMyWeekSchedule() {
  return request({
    url: '/schedules/my/week',
    method: 'get'
  })
}

/**
 * 查看某医生某天排班
 */
export function getDoctorDaySlots(doctorId, date) {
  return request({
    url: `/schedules/doctor/${doctorId}/day`,
    method: 'get',
    params: { date }
  })
}

/**
 * 管理员新增排班
 */
export function saveSchedule(data) {
  return request({
    url: '/schedules',
    method: 'post',
    data
  })
}

/**
 * 管理员删除排班
 */
export function deleteSchedule(id) {
  return request({
    url: `/schedules/${id}`,
    method: 'delete'
  })
}

export function getScheduleByDoctor(doctorId) {
  return request({
    url: `/schedules/doctor/${doctorId}`,
    method: 'get'
  })
}
