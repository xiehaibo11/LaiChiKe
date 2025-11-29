import request from './request'

export const dashboardApi = {
  // 获取仪表板数据
  getDashboard: () => {
    return request({
      url: '/api/v1/admin/dashboard',
      method: 'get'
    })
  },

  // 获取销售统计
  getSalesStatistics: (params: { startDate?: string; endDate?: string }) => {
    return request({
      url: '/api/v1/admin/statistics/sales',
      method: 'get',
      params
    })
  },

  // 获取用户统计
  getUserStatistics: (params: { startDate?: string; endDate?: string }) => {
    return request({
      url: '/api/v1/admin/statistics/users',
      method: 'get',
      params
    })
  },

  // 获取最新订单
  getRecentOrders: (params: { page?: number; pageSize?: number }) => {
    return request({
      url: '/api/v1/admin/orders',
      method: 'get',
      params
    })
  }
}