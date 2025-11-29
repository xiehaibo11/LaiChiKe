<template>
  <div class="merchant-manage">
    <div class="header-actions">
      <h2>商家管理</h2>
      <el-button type="primary" @click="dialogVisible = true">新增商家</el-button>
    </div>

    <!-- Filters -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters" class="demo-form-inline">
        <el-form-item label="商家名称">
          <el-input v-model="filters.name" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="所属行业">
          <el-select v-model="filters.category" placeholder="全部" clearable>
            <el-option label="美食" value="food" />
            <el-option label="酒店" value="hotel" />
            <el-option label="美发" value="hair" />
            <el-option label="洗浴" value="bath" />
            <el-option label="旅游" value="tour" />
            <el-option label="KTV" value="ktv" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Table -->
    <el-table :data="tableData" style="width: 100%; margin-top: 20px" border v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="商家名称" min-width="150" />
      <el-table-column prop="category.name" label="行业" width="100">
        <template #default="scope">
          <el-tag :type="getCategoryType(scope.row.category?.name)">{{ scope.row.category?.name || '未分类' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="contact" label="联系人" width="120" />
      <el-table-column prop="phone" label="手机号" width="120" />
      <el-table-column prop="address" label="地址" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">{{ scope.row.status === 'ACTIVE' ? '营业中' : '休息中' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default>
          <el-button link type="primary" size="small">编辑</el-button>
          <el-button link type="primary" size="small">服务管理</el-button>
          <el-button link type="danger" size="small">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Pagination -->
    <div class="pagination-container">
      <el-pagination 
        background 
        layout="prev, pager, next" 
        :total="total" 
        v-model:current-page="currentPage"
        @current-change="handleSearch"
      />
    </div>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" title="新增商家" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="商家名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属行业">
           <el-select v-model="form.category" style="width: 100%">
            <el-option label="美食" value="food" />
            <el-option label="酒店" value="hotel" />
            <el-option label="美发" value="hair" />
            <el-option label="洗浴" value="bath" />
            <el-option label="旅游" value="tour" />
            <el-option label="KTV" value="ktv" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="dialogVisible = false">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { getMerchants } from '../api'

const loading = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)

const filters = reactive({
  name: '',
  category: ''
})

const form = reactive({
  name: '',
  category: '',
  address: '',
  contact: '',
  phone: ''
})

const handleSearch = async () => {
  loading.value = true
  try {
    const res: any = await getMerchants({
      page: currentPage.value,
      pageSize: 10,
      keyword: filters.name
      // categoryId: filters.category (map value to ID if needed)
    })
    tableData.value = res.items
    total.value = res.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getCategoryType = (val: string) => {
  // Simple mapping based on name content
  if (!val) return ''
  if (val.includes('食')) return 'success'
  if (val.includes('酒')) return 'warning'
  if (val.includes('KTV')) return 'primary'
  return 'info'
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped>
.merchant-manage {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
}
.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.filter-card {
  margin-bottom: 20px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
