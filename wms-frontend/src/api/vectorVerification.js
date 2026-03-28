import request from '@/utils/request'

// 向量对应关系验证
export const verifyVectorCorrespondence = () => {
  return request({
    url: '/api/vector-verification/correspondence',
    method: 'get'
  })
}

// 向量质量评估
export const assessVectorQuality = () => {
  return request({
    url: '/api/vector-verification/quality',
    method: 'get'
  })
}

// 向量异常检测
export const detectVectorAnomalies = () => {
  return request({
    url: '/api/vector-verification/anomalies',
    method: 'get'
  })
}

// 修复异常向量
export const repairAnomalousVectors = (productIds) => {
  return request({
    url: '/api/vector-verification/repair',
    method: 'post',
    data: productIds
  })
}

// 验证单个辅料向量
export const verifySingleProductVector = (productId) => {
  return request({
    url: `/api/vector-verification/single/${productId}`,
    method: 'get'
  })
}
