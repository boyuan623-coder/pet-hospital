import request from '@/utils/request'

/**
 * 系统统计
 * @param {Object} params
 * @param {String} params.startDate yyyy-MM-dd
 * @param {String} params.endDate   yyyy-MM-dd
 */
export function getStatistics(params) {
  return request({
    url: '/admin/statistics',
    method: 'get',
    params
  })
}

/**
 * 分页统计接口
 */
export function getStatisticsPage(params) {
  return request({
    url: '/admin/statistics/page',
    method: 'get',
    params
  })
}
