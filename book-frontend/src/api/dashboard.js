import request from '@/utils/request'
import { listOrder } from '@/api/credit'

export async function getOrderStatusDistribution() {
  try {
    const res = await listOrder({ page: 1, limit: 100 })
    const orders = res.data && res.data.data ? res.data.data : []

    const statusCount = {}
    orders.forEach(order => {
      const status = order.orderStatus || order.status || '未知'
      statusCount[status] = (statusCount[status] || 0) + 1
    })

    return Object.keys(statusCount).map(key => ({
      name: key,
      value: statusCount[key]
    }))
  } catch (error) {
    console.error('获取订单状态分布数据失败:', error)
    return []
  }
}

export async function getRiskLevelDistribution() {
  try {
    const res = await listOrder({ page: 1, limit: 100 })
    const orders = res.data && res.data.data ? res.data.data : []

    const levelCount = {}
    orders.forEach(order => {
      const level = order.riskLevel || '未评估'
      levelCount[level] = (levelCount[level] || 0) + 1
    })

    return {
      categories: Object.keys(levelCount),
      values: Object.values(levelCount)
    }
  } catch (error) {
    console.error('获取风控等级分布数据失败:', error)
    return { categories: [], values: [] }
  }
}

export async function getHighAmountOrders() {
  try {
    const res = await listOrder({ page: 1, limit: 100 })
    const orders = res.data && res.data.data ? res.data.data : []

    const amountData = orders
      .filter(order => order.loanAmount)
      .map(order => ({
        name: order.orderNo || '订单' + order.orderId,
        value: parseFloat(order.loanAmount) || 0
      }))
      .sort((a, b) => b.value - a.value)
      .slice(0, 6)

    return {
      orders: amountData.map(item => item.name),
      values: amountData.map(item => item.value)
    }
  } catch (error) {
    console.error('获取贷款金额排行数据失败:', error)
    return { orders: [], values: [] }
  }
}
