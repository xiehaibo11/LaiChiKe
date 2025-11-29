<template>
  <div class="common-layout">
    <el-container class="layout-container">
      <el-aside width="200px" class="aside">
        <div class="logo">来吃客 Admin</div>
        <el-menu
          active-text-color="#ffd04b"
          background-color="#545c64"
          class="el-menu-vertical-demo"
          default-active="1"
          text-color="#fff"
        >
          <el-menu-item index="1">
            <el-icon><DataLine /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="2">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="3" @click="router.push('/merchants')">
            <el-icon><Shop /></el-icon>
            <span>商家管理</span>
          </el-menu-item>
          <el-menu-item index="4" @click="router.push('/products')">
            <el-icon><List /></el-icon>
            <span>服务/商品</span>
          </el-menu-item>
          <el-menu-item index="5" @click="router.push('/orders')">
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="6" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="header">
          <div class="header-content">
            <span>管理员: admin</span>
          </div>
        </el-header>
        <el-main class="main">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card shadow="hover">
                <template #header>总销售额</template>
                <div class="stat-value">¥ 120,000</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover">
                <template #header>新增用户</template>
                <div class="stat-value">1,203</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover">
                <template #header>待审核商家</template>
                <div class="stat-value" style="color: #e6a23c">15</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover">
                <template #header>今日订单</template>
                <div class="stat-value">340</div>
              </el-card>
            </el-col>
          </el-row>

          <div class="chart-placeholder" style="margin-top: 20px; height: 400px; background: white; border-radius: 4px; padding: 20px;">
            <h3>销售趋势 (Placeholder)</h3>
            <div style="height: 100%; display: flex; align-items: center; justify-content: center; color: #999;">
              [Chart Component Would Go Here]
            </div>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { DataLine, User, Shop, List, SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.aside {
  background-color: #545c64;
  color: white;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  background-color: #434a50;
}
.header {
  background-color: #fff;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 20px;
}
.main {
  background-color: #f0f2f5;
  padding: 20px;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
</style>
