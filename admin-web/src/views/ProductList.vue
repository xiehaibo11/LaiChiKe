<template>
  <div class="product-management">
    <div class="header-actions">
      <h2>服务/商品管理</h2>
      <div class="actions">
        <el-select v-model="selectedCategory" placeholder="选择行业模版" style="margin-right: 10px; width: 150px">
          <el-option label="餐饮美食" value="food" />
          <el-option label="酒店客房" value="hotel" />
          <el-option label="KTV包厢" value="ktv" />
        </el-select>
        <el-button type="primary" @click="handleAdd">新增{{ getCategoryLabel(selectedCategory) }}</el-button>
      </div>
    </div>

    <!-- Food Table -->
    <el-table v-if="selectedCategory === 'food'" :data="foodData" border>
      <el-table-column prop="name" label="菜品名称" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column prop="spicy" label="辣度" width="100" />
      <el-table-column label="操作" width="150">
        <template #default>
          <el-button link type="primary">编辑</el-button>
          <el-button link type="danger">下架</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Hotel Table -->
    <el-table v-if="selectedCategory === 'hotel'" :data="hotelData" border>
      <el-table-column prop="name" label="房型名称" />
      <el-table-column prop="area" label="面积" width="100" />
      <el-table-column prop="bed" label="床型" width="120" />
      <el-table-column prop="price" label="平日价" width="100" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column label="操作" width="150">
        <template #default>
          <el-button link type="primary">日历房态</el-button>
          <el-button link type="primary">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="'新增' + getCategoryLabel(selectedCategory)" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input v-model="form.price" type="number" />
        </el-form-item>
        
        <!-- Dynamic Fields -->
        <template v-if="selectedCategory === 'food'">
          <el-form-item label="所属分类">
            <el-select v-model="form.foodCategory">
              <el-option label="热菜" value="hot" />
              <el-option label="凉菜" value="cold" />
            </el-select>
          </el-form-item>
          <el-form-item label="辣度">
            <el-rate v-model="form.spicy" :max="3" />
          </el-form-item>
        </template>

        <template v-if="selectedCategory === 'hotel'">
          <el-form-item label="面积(m²)">
            <el-input v-model="form.area" />
          </el-form-item>
          <el-form-item label="床型">
            <el-select v-model="form.bed">
              <el-option label="大床(1.8m)" value="king" />
              <el-option label="双床(1.2m*2)" value="twin" />
            </el-select>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="dialogVisible = false">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'

const selectedCategory = ref('food')
const dialogVisible = ref(false)

const foodData = ref([
  { name: '宫保鸡丁', price: 38, category: '热菜', spicy: '微辣' },
  { name: '水煮鱼', price: 88, category: '热菜', spicy: '特辣' }
])

const hotelData = ref([
  { name: '高级大床房', area: '30', bed: '大床', price: 399, stock: 10 },
  { name: '行政套房', area: '55', bed: '特大床', price: 899, stock: 2 }
])

const form = reactive({
  name: '',
  price: '',
  foodCategory: '',
  spicy: 0,
  area: '',
  bed: ''
})

const getCategoryLabel = (val: string) => {
  const map: any = { food: '菜品', hotel: '房型', ktv: '包厢' }
  return map[val] || '商品'
}

const handleAdd = () => {
  dialogVisible.value = true
}
</script>

<style scoped>
.product-management {
  padding: 20px;
  background: white;
  border-radius: 8px;
}
.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>
