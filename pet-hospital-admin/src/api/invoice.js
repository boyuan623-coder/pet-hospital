import request from '@/utils/request'

export function createInvoiceFromPrescription(prescriptionId) {
  return request({
    url: `/invoices/from-prescription/${prescriptionId}`,
    method: 'post'
  })
}

export function payInvoice(id, data) {
  return request({
    url: `/invoices/${id}/pay`,
    method: 'post',
    data
  })
}

export function getInvoicePage(params) {
  return request({
    url: '/invoices/page',
    method: 'get',
    params
  })
}

export function getInvoiceDetail(id) {
  return request({
    url: `/invoices/${id}/detail`,
    method: 'get'
  })
}
