import request from './request'

export const merchantApi = {
  // 获取商家列表
  getMerchants: (params: any) => {
    return request({
      url: '/api/v1/admin/merchants',
      method: 'get',
      params
    })
  },

  // 获取商家详情
  getDetail: (id: string) => {
    return request({
      url: `/api/v1/admin/merchants/${id}`,
      method: 'get'
    })
  },

  // 创建商家
  create: (data: any) => {
    return request({
      url: '/api/v1/admin/merchants',
      method: 'post',
      data
    })
  },

  // 更新商家
  update: (id: string, data: any) => {
    return request({
      url: `/api/v1/admin/merchants/${id}`,
      method: 'put',
      data
    })
  },

  // 删除商家
  delete: (id: string) => {
    return request({
      url: `/api/v1/admin/merchants/${id}`,
      method: 'delete'
    })
  },

  // 审核商家
  audit: (id: string, data: any) => {
    return request({
      url: `/api/v1/admin/merchants/${id}/audit`,
      method: 'put',
      data
    })
  },

  // 获取待审核商家
  getPending: (params: any) => {
    return request({
      url: '/api/v1/admin/merchants/pending',
      method: 'get',
      params
    })
  },

  // 批量审核
  batchAudit: (data: any) => {
    return request({
      url: '/api/v1/admin/merchants/batch-audit',
      method: 'post',
      data
    })
  },

  // 导出商家
  export: (params: any) => {
    return request({
      url: '/api/v1/admin/merchants/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
}