import request from '@/utils/request'

// 用户分页
export function pageUser(params) {
  return request({
    url: '/admin/user/page',
    method: 'get',
    params
  })
}

// 新增用户
export function addUser(data) {
  return request({
    url: '/admin/user',
    method: 'post',
    data
  })
}

// 更新用户（含角色）
export function updateUser(data) {
  return request({
    url: '/admin/user/update',
    method: 'put',
    data
  })
}

// 删除
export function deleteUser(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'delete'
  })
}

// 批量删除
export function deleteUserBatch(ids) {
  return request({
    url: '/admin/user/batch',
    method: 'delete',
    data: ids
  })
}

// ⭐ 查询角色列表（重点）
export function getRoleList() {
  return request({
    url: '/admin/user/roles',
    method: 'get'
  })
}

// ⭐ 查询所有主人用户
export function getUserList() {
  return request({
    url: '/admin/user/page',
    method: 'get',
    params: {
      pageNum: 1,
      pageSize: 1000,
      role: 'OWNER'
    }
  })
}

// 查询医生列表（管理员模块下）
export function getDoctorList() {
  return request({
    url: '/admin/user/doctor/list',   // ⭐ 注意这里
    method: 'get'
  })
}