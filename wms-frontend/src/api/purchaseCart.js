import request from '@/utils/request'

// 采购车相关API
export const getActiveCart = (userId) => {
  return request({
    url: '/api/purchase-cart/active',
    method: 'get',
    params: { userId }
  })
}

export const addItem = (cartId, productId, quantity, unitPrice) => {
  return request({
    url: '/api/purchase-cart/item',
    method: 'post',
    params: {
      cartId,
      productId,
      quantity,
      unitPrice
    }
  })
}

export const updateItem = (id, quantity) => {
  return request({
    url: `/api/purchase-cart/item/${id}`,
    method: 'put',
    params: { quantity }
  })
}

export const removeItem = (id) => {
  return request({
    url: `/api/purchase-cart/item/${id}`,
    method: 'delete'
  })
}

export const getItems = (cartId) => {
  return request({
    url: '/api/purchase-cart/items',
    method: 'get',
    params: { cartId }
  })
}

export const generateProjectScheme = (cartId, projectName, itemIds) => {
  return request({
    url: '/api/purchase-cart/generate-scheme',
    method: 'post',
    data: {
      cartId,
      projectName,
      itemIds
    }
  })
}

export const getCartsByUserId = (userId) => {
  return request({
    url: '/api/purchase-cart/user',
    method: 'get',
    params: { userId }
  })
}

export const deleteCart = (id) => {
  return request({
    url: `/api/purchase-cart/${id}`,
    method: 'delete'
  })
}
