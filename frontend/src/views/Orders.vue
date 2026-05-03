<template>
  <div class="orders-container">
    <el-header class="orders-header">
      <div class="header-title">历史订单</div>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索房间号或住客姓名"
          style="width: 250px; margin-right: 15px"
          clearable
          @clear="searchOrders"
          @keyup.enter="searchOrders"
        >
          <template #append>
            <el-button icon="Search" @click="searchOrders" />
          </template>
        </el-input>
        <el-button type="primary" @click="goToDashboard">返回房态</el-button>
        <el-button type="danger" @click="logout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="orders-main">
      <el-table :data="orders" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="订单号" width="100" />
        <el-table-column prop="roomNumber" label="房间号" width="100" />
        <el-table-column prop="guestName" label="住客姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="入住日期" width="120">
          <template #default="scope">
            {{ formatDate(scope.row.checkinDate) }}
          </template>
        </el-table-column>
        <el-table-column label="离店日期" width="120">
          <template #default="scope">
            {{ formatDate(scope.row.checkoutDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="nights" label="天数" width="80">
          <template #default="scope">
            {{ scope.row.nights }} 晚
          </template>
        </el-table-column>
        <el-table-column label="房价">
          <template #default="scope">
            ¥{{ scope.row.basePrice }}
          </template>
        </el-table-column>
        <el-table-column label="总费用" width="120">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.totalPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'CHECKED_OUT' ? 'success' : 'warning'" effect="dark">
              {{ scope.row.status === 'CHECKED_OUT' ? '已退房' : '在住' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="orders.length === 0 && !loading" description="暂无订单记录" />
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const orders = ref([])
const loading = ref(false)
const searchKeyword = ref('')

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    const response = await request.get('/orders', { params })
    orders.value = response.data.data
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const searchOrders = () => {
  fetchOrders()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return ''
  const date = new Date(dateTimeStr)
  return date.toLocaleString('zh-CN')
}

const goToDashboard = () => {
  router.push('/')
}

const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('userRole')
    localStorage.removeItem('username')
    router.push('/login')
  }).catch(() => {})
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.orders-header {
  background: white;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  height: 70px;
}

.header-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.orders-main {
  padding: 30px 40px;
}
</style>
