// 库存操作记录API
import request from '@/utils/request'

/**
 * 获取库存操作记录列表
 */
export function getInventoryLogList(params) {
  return request({
    url: '/api/inventory-log/list',
    method: 'get',
    params
  })
}

/**
 * 根据辅料ID获取库存操作记录
 */
export function getInventoryLogByProductId(productId) {
  return request({
    url: '/api/inventory-log/by-product-id',
    method: 'get',
    params: { productId }
  })
}

/**
 * 根据辅料编码获取库存操作记录
 */
export function getInventoryLogByProductCode(productCode) {
  return request({
    url: '/api/inventory-log/by-product-code',
    method: 'get',
    params: { productCode }
  })
}
