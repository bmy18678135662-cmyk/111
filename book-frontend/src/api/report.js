import request from '@/utils/request'

export function getBusinessOverview(params) {
  return request({
    url: '/report/business/overview',
    method: 'get',
    params
  })
}

export function getOrderTrend(params) {
  return request({
    url: '/report/business/order-trend',
    method: 'get',
    params
  })
}

export function getAmountTrend(params) {
  return request({
    url: '/report/business/amount-trend',
    method: 'get',
    params
  })
}

export function getStatusDistribution(params) {
  return request({
    url: '/report/business/status-distribution',
    method: 'get',
    params
  })
}

export function getOverdueRateTrend(params) {
  return request({
    url: '/report/business/overdue-rate',
    method: 'get',
    params
  })
}

export function getRiskOverview(params) {
  return request({
    url: '/report/risk/overview',
    method: 'get',
    params
  })
}

export function getRiskLevelDistribution(params) {
  return request({
    url: '/report/risk/level-distribution',
    method: 'get',
    params
  })
}

export function getScoreTrend(params) {
  return request({
    url: '/report/risk/score-trend',
    method: 'get',
    params
  })
}

export function getAlertStatistics(params) {
  return request({
    url: '/report/risk/alert-statistics',
    method: 'get',
    params
  })
}

export function getDisposalEfficiency(params) {
  return request({
    url: '/report/risk/disposal-efficiency',
    method: 'get',
    params
  })
}

export function getDashboardData(params) {
  return request({
    url: '/report/dashboard/data',
    method: 'get',
    params
  })
}