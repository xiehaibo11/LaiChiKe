import request from './request'

export const categoryApi = {
  // 获取分类列表
  getList: (params?: any) => {
    return request({
      url: '/api/v1/admin/categories',
      method: 'get',
      params
    })
  },

  // 获取分类详情
  getDetail: (id: string) => {
    return request({
      url: `/api/v1/admin/categories/${id}`,
      method: 'get'
    })
  },

  // 创建分类
  create: (data: any) => {
    return request({
      url: '/api/v1/admin/categories',
      method: 'post',
      data
    })
  },

  // 更新分类
  update: (id: string, data: any) => {
    return request({
      url: `/api/v1/admin/categories/${id}`,
      method: 'put',
      data
    })
  },

  // 删除分类
  delete: (id: string) => {
    return request({
      url: `/api/v1/admin/categories/${id}`,
      method: 'delete'
    })
  }
}