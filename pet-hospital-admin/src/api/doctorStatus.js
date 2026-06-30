import request from '@/utils/request'

export function getDoctorStatus() {
  return request({
    url: '/doctor/status',
    method: 'get'
  })
}

export function setBusy() {
  return request({
    url: '/doctor/status/busy',
    method: 'post'
  })
}

export function setFree() {
  return request({
    url: '/doctor/status/free',
    method: 'post'
  })
}
