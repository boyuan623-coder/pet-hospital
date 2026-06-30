import request from '@/utils/request'

/** 主人：我的宠物列表 */
export function getMyPets() {
  return request({
    url: '/pet/my',
    method: 'get'
  })
}

/** 新增宠物 */
export function addPet(data) {
  return request({
    url: '/pet/add',
    method: 'post',
    data
  })
}

/** 修改宠物 */
export function updatePet(data) {
  return request({
    url: '/pet/update',
    method: 'post',
    data
  })
}

/** 删除宠物 */
export function deletePet(id) {
  return request({
    url: `/pet/${id}`,
    method: 'delete'
  })
}

/** 管理员 / 医生 - 分页查询宠物 */
export function getPetPage(params) {
  return request({
    url: '/pet/page',
    method: 'get',
    params
  })
}

/** 按宠物名称搜索 */
export function searchPetByName(name) {
  return request({
    url: '/pet/search',
    method: 'get',
    params: { name }
  })
}

/** 查询全部宠物选项（住院/预约可复用） */
export function getPetOptions() {
  return request({
    url: '/pet/options',
    method: 'get'
  })
}

/** 查询用户列表 */
export function getUserList(params) {
  return request({
    url: '/user/list',
    method: 'get',
    params
  })
}