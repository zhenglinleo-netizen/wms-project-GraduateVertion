import request from '@/utils/request'

// 获取系统概览统计数据
export function getOverviewStatistics() {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

// 获取采购金额趋势数据
export function getPurchaseTrendData() {
  return request({
    url: '/statistics/purchase/trend',
    method: 'get'
  })
}

// 获取采购类别占比数据
export function getPurchaseCategoryData() {
  return request({
    url: '/statistics/purchase/category',
    method: 'get'
  })
}

// 获取采购数量分布数据
export function getPurchaseQuantityData() {
  return request({
    url: '/statistics/purchase/quantity',
    method: 'get'
  })
}

// 获取库存水平趋势数据
export function getInventoryLevelData(materialId) {
  return request({
    url: '/statistics/inventory/level',
    method: 'get',
    params: materialId ? { productId: materialId } : {}
  })
}

// 获取库存价值分布数据
export function getInventoryValueData() {
  return request({
    url: '/statistics/inventory/value',
    method: 'get'
  })
}

// 获取库存周转率数据
export function getInventoryTurnoverData() {
  return request({
    url: '/statistics/inventory/turnover',
    method: 'get'
  })
}

// 获取本月采购额
export function getMonthlyPurchaseAmount() {
  return request({
    url: '/statistics/purchase/monthly',
    method: 'get'
  })
}

// 获取销售业绩数据
export function getSalesPerformance(salesmanId) {
  return request({
    url: '/statistics/sales/performance',
    method: 'get',
    params: salesmanId ? { salesmanId } : {}
  })
}
