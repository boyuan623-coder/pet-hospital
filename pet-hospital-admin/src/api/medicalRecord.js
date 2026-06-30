import request from '@/utils/request'

/**
 * 根据预约获取或创建病例
 */
export function getOrCreateByAppointment(appointmentId) {
  return request({
    url: `/medical-record/appointment/${appointmentId}`,
    method: 'get'
  })
}

/**
 * 根据病例ID查询
 */
export function getMedicalRecordById(id) {
  return request({
    url: `/medical-record/${id}`,
    method: 'get'
  })
}

/**
 * 更新病例
 */
export function updateMedicalRecord(data) {
  return request({
    url: '/medical-record',
    method: 'put',
    data
  })
}

/**
 * 按宠物查询历史病例
 */
export function getMedicalRecordHistory(petId) {
  return request({
    url: '/medical-record/history',
    method: 'get',
    params: { petId }
  })
}

export function getOwnerMedicalRecordPage(params) {
  return request({
    url: '/medical-record/owner/page',
    method: 'get',
    params
  })
}

export function finishMedicalRecord(appointmentId) {
  return request({
    url: `/medical-record/finish/${appointmentId}`,
    method: 'post'
  })
}