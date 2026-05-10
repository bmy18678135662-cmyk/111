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