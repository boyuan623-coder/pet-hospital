import request from '@/utils/request'

export function getFollowUpPage(params) {
  return request({
    url: '/followUp/page',
    method: 'get',
    params
  })
}

export function getFollowUpDetail(id) {
  return request({
    url: `/followUp/${id}`,
    method: 'get'
  })
}

export function addFollowUp(data) {
  return request({
    url: '/followUp',
    method: 'post',
    data
  })
}

export function updateFollowUp(data) {
  return request({
    url: '/followUp',
    method: 'put',
    data
  })
}

export function deleteFollowUp(id) {
  return request({
    url: `/followUp/${id}`,
    method: 'delete'
  })
}

export function finishFollowUp(data) {
  return request({
    url: '/followUp/finish',
    method: 'put',
    data
  })
}

export function failFollowUp(data) {
  return request({
    url: '/followUp/fail',
    method: 'put',
    data
  })
}

export function recheckFollowUp(data) {
  return request({
    url: '/followUp/recheck',
    method: 'put',
    data
  })
}

export function getFollowUpRelationOptions() {
  return request({
    url: '/followUp/relation-options',
    method: 'get'
  })
}
