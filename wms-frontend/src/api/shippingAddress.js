import request from '../utils/request'

// 收货地址API
export const shippingAddressApi = {
  // 根据ID查询收货地址
  getById: (id) => {
    return request({
      url: `/shipping-address/getById/${id}`,
      method: 'get'
    })
  },

  // 根据用户ID查询收货地址列表
  getByUserId: (userId) => {
    return request({
      url: `/shipping-address/getByUserId/${userId}`,
      method: 'get'
    })
  },

  // 查询用户的默认收货地址
  getDefault: (userId) => {
    return request({
      url: `/shipping-address/getDefault/${userId}`,
      method: 'get'
    })
  },

  // 添加收货地址
  add: (data) => {
    return request({
      url: '/shipping-address/add',
      method: 'post',
      data
    })
  },

  // 更新收货地址
  update: (data) => {
    return request({
      url: '/shipping-address/update',
      method: 'put',
      data
    })
  },

  // 删除收货地址
  delete: (id) => {
    return request({
      url: `/shipping-address/delete/${id}`,
      method: 'delete'
    })
  },

  // 设置默认收货地址
  setDefault: (id, userId) => {
    return request({
      url: `/shipping-address/setDefault/${id}/${userId}`,
      method: 'put'
    })
  }
}