import request from '@/utils/request'

export const getProductList = () => {
  return request({
    url: '/product/list',
    method: 'get'
  })
}

export const searchProducts = (data) => {
  return request({
    url: '/product/search',
    method: 'post',
    data
  })
}

export const saveProduct = (data) => {
  return request({
    url: '/product',
    method: 'post',
    data
  })
}

export const updateProduct = (data) => {
  return request({
    url: '/product',
    method: 'put',
    data
  })
}

export const deleteProduct = (id) => {
  return request({
    url: `/product/${id}`,
    method: 'delete'
  })
}

export const batchDeleteProducts = (ids) => {
  return request({
    url: '/product/batch',
    method: 'delete',
    data: ids
  })
}

export const recommendProducts = (id) => {
  return request({
    url: `/product/recommend/${id}`,
    method: 'get'
  })
}

export const collaborativeRecommend = (userId) => {
  return request({
    url: `/product/collaborative-recommend`,
    method: 'get',
    params: { userId }
  })
}

export const recordBehavior = (userId, materialId, behaviorType) => {
  return request({
    url: `/product/record-behavior`,
    method: 'post',
    params: { userId, materialId, behaviorType }
  })
}

export const searchByText = (text, limit = 10, threshold = 0.0) => {
  return request({
    url: `/product/search-by-text`,
    method: 'post',
    data: { text, limit, threshold }
  })
}

export const searchByImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/product/search-by-image`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const recommendByText = (text) => {
  return request({
    url: `/product/recommend-by-text`,
    method: 'post',
    params: { text }
  })
}

export const recommendByImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/product/recommend-by-image`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}




