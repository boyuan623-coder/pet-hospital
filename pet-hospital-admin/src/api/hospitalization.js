import request from '@/utils/request'

export function listHospitalization(params) {
  return request({
    url: '/hospitalization/list',
    method: 'get',
    params
  })
}

export function addHospitalization(data) {
  return request({
    url: '/hospitalization',
    method: 'post',
    data
  })
}

export function updateHospitalization(data) {
  return request({
    url: '/hospitalization',
    method: 'put',
    data
  })
}

export function dischargeHospitalization(id) {
  return request({
    url: `/hospitalization/${id}/discharge`,
    method: 'put'
  })
}
