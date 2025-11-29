<template>
  <div class="order-list">
    <h2>订单管理</h2>
    
    <el-tabs v-model="activeTab" class="demo-tabs">
      <el-tab-pane label="全部订单" name="all"></el-tab-pane>
      <el-tab-pane label="待付款" name="pending"></el-tab-pane>
      <el-tab-pane label="待使用" name="paid"></el-tab-pane>
      <el-tab-pane label="已完成" name="completed"></el-tab-pane>
      <el-tab-pane label="退款/售后" name="refund"></el-tab-pane>
    </el-tabs>

    <el-table :data="tableData" style="width: 100%" border>
      <el-table-column prop="orderId" label="订单号" width="180" />
      <el-table-column prop="merchantName" label="商家名称" width="180" />
      <el-table-column prop="product" label="商品/服务" show-overflow-tooltip />
      <el-table-column prop="amount" label="金额" width="100" />
      <el-table-column prop="user" label="下单用户" width="120" />
      <el-table-column prop="time" label="下单时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default>
          <el-button link type="primary" size="small">详情</el-button>
          <el-button link type="danger" size="small">退款</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const activeTab = ref('all')

const tableData = ref([
  { orderId: '202511290001', merchantName: '川渝老火锅', product: '双人超值套餐', amount: '¥188', user: '张三', time: '2025-11-29 12:30:00', status: 'paid' },
  { orderId: '202511290002', merchantName: '希尔顿酒店', product: '豪华大床房 1晚', amount: '¥899', user: '李四', time: '2025-11-29 14:00:00', status: 'completed' },
  { orderId: '202511290003', merchantName: '木北造型', product: '洗剪吹套餐', amount: '¥58', user: '王五', time: '2025-11-29 15:15:00', status: 'pending' },
])

const getStatusLabel = (status: string) => {
  const map: any = { pending: '待付款', paid: '待使用', completed: '已完成', refund: '退款中' }
  return map[status] || status
}

const getStatusType = (status: string) => {
  const map: any = { pending: 'warning', paid: 'success', completed: 'info', refund: 'danger' }
  return map[status] || ''
}
</script>

<style scoped>
.order-list {
  padding: 20px;
  background-color: white;
  border-radius: 8px;
}
</style>
