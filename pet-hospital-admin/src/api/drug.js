import request from '@/utils/request'

// 药品列表（管理员 / 护士）
export function getDrugList() {
  return request({
    url: '/drugs',
    method: 'get'
  })
}


// 新增药品
export function addDrug(data) {
  return request({
    url: '/drugs',
    method: 'post',
    data
  })
}

// 查询库存
export function getDrugStock(drugId) {
  return request({
    url: `/drugs/${drugId}/stock`,
    method: 'get'
  })
}

// 入库
export function increaseStock(drugId, amount) {
  return request({
    url: `/drugs/${drugId}/stock/increase`,
    method: 'put',
    params: { amount }
  })
}

// 出库（医生开药）
export function decreaseStock(drugId, amount) {
  return request({
    url: `/drugs/${drugId}/stock/decrease`,
    method: 'put',
    params: { amount }
  })
}

// 库存日志
export function getStockLogs(drugId) {
  return request({
    url: `/drugs/${drugId}/stock-logs`,
    method: 'get'
  })
}
