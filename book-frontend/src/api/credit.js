import request from '@/utils/request'

export function createOrder(data) {
  return request({
    url: '/credit/order/create',
    method: 'post',
    data
  })
}

export function updateOrder(data) {
  return request({
    url: '/credit/order/update',
    method: 'post',
    data
  })
}

export function listOrder(params) {
  return request({
    url: '/credit/order/list',
    method: 'get',
    params
  })
}

export function getOrderDetail(orderId) {
  return request({
    url: `/credit/order/${orderId}`,
    method: 'get'
  })
}

export function applyWriteoff(data) {
  return request({
    url: '/credit/order/writeoff/apply',
    method: 'post',
    data
  })
}

export function disburseOrder(data) {
  return request({
    url: '/credit/order/disburse',
    method: 'post',
    data
  })
}

export function settleOrder(data) {
  return request({
    url: '/credit/order/settle',
    method: 'post',
    data
  })
}

export function deleteOrder(orderId, userId) {
  return request({
    url: `/credit/order/${orderId}`,
    method: 'delete',
    params: { userId }
  })
}

export function uploadMaterial(data) {
  return request({
    url: '/credit/material/upload',
    method: 'post',
    data
  })
}

export function getOrderMaterials(orderId) {
  return request({
    url: '/credit/material/list',
    method: 'get',
    params: { orderId }
  })
}

export function deleteMaterial(fileId) {
  return request({
    url: `/credit/material/${fileId}`,
    method: 'delete'
  })
}

export function getRepaymentPlan(orderId) {
  return request({
    url: `/credit/repayment-plan/${orderId}`,
    method: 'get'
  })
}

export function parseMaterial(fileId) {
  return request({
    url: `/credit/material/parse/${fileId}`,
    method: 'post'
  })
}