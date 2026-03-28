import request from '@/utils/request'

// 采购需求相关API

// 获取采购需求列表
export const getRequirementList = (params) => {
  return request({
    url: '/requirement/list',
    method: 'get',
    params
  })
}

// 获取采购需求详情
export const getRequirementDetail = (id) => {
  return request({
    url: `/requirement/${id}`,
    method: 'get'
  })
}

// 创建采购需求
export const createRequirement = (data) => {
  return request({
    url: '/requirement',
    method: 'post',
    data
  })
}

// 更新采购需求
export const updateRequirement = (data) => {
  return request({
    url: '/requirement',
    method: 'put',
    data
  })
}

// 删除采购需求
export const deleteRequirement = (id) => {
  return request({
    url: `/requirement/${id}`,
    method: 'delete'
  })
}

// 锁单操作
export const lockRequirement = (id, addressId) => {
  return request({
    url: `/requirement/lock/${id}`,
    method: 'post',
    data: { addressId }
  })
}

// 从方案创建采购需求
export const createRequirementFromScheme = (schemeId) => {
  // 确保schemeId是数字类型
  const numericSchemeId = parseInt(schemeId, 10)
  return request({
    url: `/requirement/from-scheme/${numericSchemeId}`,
    method: 'post'
  })
}


