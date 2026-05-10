import request from '@/utils/request'

export function listRiskReview(params) {
  return request({
    url: '/risk/review/list',
    method: 'get',
    params
  })
}

export function getRiskReviewDetail(recordId) {
  return request({
    url: `/risk/review/${recordId}`,
    method: 'get'
  })
}

export function reviewPass(data) {
  return request({
    url: '/risk/review/pass',
    method: 'post',
    data
  })
}

export function reviewReject(data) {
  return request({
    url: '/risk/review/reject',
    method: 'post',
    data
  })
}

export function listRiskLedger(params) {
  return request({
    url: '/risk/ledger/list',
    method: 'get',
    params
  })
}

export function listRiskAlert(params) {
  return request({
    url: '/risk/alert/list',
    method: 'get',
    params
  })
}

export function getAlertDetail(alertId) {
  return request({
    url: `/risk/alert/${alertId}`,
    method: 'get'
  })
}

export function handleAlert(data) {
  return request({
    url: '/risk/alert/handle',
    method: 'post',
    data
  })
}

export function listWriteoff(params) {
  return request({
    url: '/risk/writeoff/list',
    method: 'get',
    params
  })
}

export function approveWriteoff(data) {
  return request({
    url: '/risk/writeoff/approve',
    method: 'post',
    data
  })
}

export function rejectWriteoff(data) {
  return request({
    url: '/risk/writeoff/reject',
    method: 'post',
    data
  })
}

export function reassessRisk(data) {
  return request({
    url: '/risk/reassess',
    method: 'post',
    data
  })
}

export function getRiskHistory(orderId) {
  return request({
    url: `/risk/risk-history/${orderId}`,
    method: 'get'
  })
}

export function getAllRiskHistory(params) {
  return request({
    url: '/risk/risk-history/list',
    method: 'get',
    params
  })
}