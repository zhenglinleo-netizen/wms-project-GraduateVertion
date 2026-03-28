import request from '@/utils/request'

export function getPurchaseOrderList(params) {
  return request({
    url: '/purchase-order/list',
    method: 'get',
    params
  })
}

export function getPurchaseOrderDetail(id) {
  return request({
    url: `/purchase-order/detail/${id}`,
    method: 'get'
  })
}

export function createPurchaseOrderFromRequirement(requirementId) {
  return request({
    url: `/purchase-order/create-from-requirement/${requirementId}`,
    method: 'post'
  })
}

export function updatePurchaseOrderStatus(id, status) {
  return request({
    url: `/purchase-order/status/${id}`,
    method: 'put',
    data: { status }
  })
}

export function updateOrderItemStatus(itemId, status) {
  return request({
    url: `/purchase-order/item/status/${itemId}`,
    method: 'put',
    data: { status }
  })
}

export function updateOrderItemSupplier(itemId, supplierId, supplierName) {
  return request({
    url: `/purchase-order/item/supplier/${itemId}`,
    method: 'put',
    data: { supplierId, supplierName }
  })
}

export function deletePurchaseOrder(id) {
  return request({
    url: `/purchase-order/delete/${id}`,
    method: 'delete'
  })
}

// 回收站相关API
export function getRecycledPurchaseOrders(params) {
  return request({
    url: '/purchase-order/recycle/list',
    method: 'get',
    params
  })
}

export function restorePurchaseOrder(id) {
  return request({
    url: `/purchase-order/recycle/restore/${id}`,
    method: 'put'
  })
}

export function extendDeleteTime(id) {
  return request({
    url: `/purchase-order/recycle/extend/${id}`,
    method: 'put'
  })
}

export function permanentDeletePurchaseOrder(id) {
  return request({
    url: `/purchase-order/recycle/delete/${id}`,
    method: 'delete'
  })
}



// 支付相关API
export function processPayment(orderId, paymentMethod, remark) {
  return request({
    url: `/purchase-order/payment/${orderId}`,
    method: 'post',
    data: { paymentMethod, remark }
  })
}

export function getPaymentRecords(orderId) {
  return request({
    url: `/purchase-order/payment/records/${orderId}`,
    method: 'get'
  })
}

// 物流相关API
export function updateLogisticsStatus(orderId, logisticsStatus, logisticsCompany, trackingNumber, description) {
  return request({
    url: `/purchase-order/logistics/${orderId}`,
    method: 'put',
    data: { logisticsStatus, logisticsCompany, trackingNumber, description }
  })
}

export function getLogisticsRecords(orderId) {
  return request({
    url: `/purchase-order/logistics/records/${orderId}`,
    method: 'get'
  })
}

// 辅料成交数量统计API
export function getMaterialPurchaseQuantity(materialId) {
  return request({
    url: `/purchase-order/statistics/material/${materialId}`,
    method: 'get'
  })
}

export function getAllMaterialsPurchaseQuantity() {
  return request({
    url: '/purchase-order/statistics/materials',
    method: 'get'
  })
}

// 确认收货API
export function confirmReceipt(orderId) {
  return request({
    url: `/purchase-order/receipt/${orderId}`,
    method: 'put'
  })
}
