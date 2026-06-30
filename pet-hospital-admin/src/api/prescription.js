import request from '@/utils/request'

/* 创建处方 */
export function addPrescription(data) {
  return request({
    url: '/prescriptions',
    method: 'post',
    data
  })
}

/* 待发药列表 */
export function getPendingPrescriptions(params) {
  return request({
    url: '/prescriptions/pending',
    method: 'get',
    params
  })
}

/* 处方分页（按状态） */
export function getPrescriptionPage(params) {
  return request({
    url: '/prescriptions/page',
    method: 'get',
    params
  })
}

/* 护士发药 */
export function dispensePrescription(id) {
  return request({
    url: `/prescriptions/${id}/dispense`,
    method: 'post'
  })
}

/* 查询处方详情（主表+明细） */
export function getPrescriptionDetail(id) {
  return request({
    url: `/prescriptions/${id}/detail`,
    method: 'get'
  })
}

export function getPrescriptionByMedicalRecord(medicalRecordId) {
  return request({
    url: `/prescriptions/medicalRecord/${medicalRecordId}`,
    method: 'get'
  })
}
