<template>
  <div class="dashboard-container">
    <el-header class="dashboard-header">
      <div class="header-title">房态看板</div>
      <div class="header-stats">
        <el-tag type="success" effect="dark" size="large">空房: {{ emptyCount }}</el-tag>
        <el-tag type="primary" effect="dark" size="large" style="margin-left: 20px">住房: {{ occupiedCount }}</el-tag>
      </div>
      <div class="header-actions">
        <el-button type="info" @click="goToOrders">历史订单</el-button>
        <el-button v-if="isAdmin" type="primary" @click="goToRooms">房间设置</el-button>
        <el-button type="danger" @click="logout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="dashboard-main">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="room in rooms" :key="room.id">
          <div
            class="room-card"
            :class="{ 'room-empty': room.status === 'EMPTY', 'room-occupied': room.status === 'OCCUPIED' }"
            @click="handleRoomClick(room)"
          >
            <div class="room-number">房间 {{ room.roomNumber }}</div>
            <div v-if="room.status === 'OCCUPIED'" class="room-info">
              <div class="guest-name">{{ room.guestName }}</div>
              <div class="checkout-date">离店: {{ formatDate(room.checkoutDate) }}</div>
            </div>
            <div v-else class="room-empty-text">空房</div>
          </div>
        </el-col>
      </el-row>
    </el-main>

    <el-dialog v-model="checkInVisible" title="办理入住" width="500px">
      <el-form :model="checkInForm" :rules="checkInRules" ref="checkInFormRef" label-width="80px">
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="checkInForm.roomNumber" disabled />
        </el-form-item>
        <el-form-item label="姓名" prop="guestName">
          <el-input v-model="checkInForm.guestName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="checkInForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="入住天数" prop="nights">
          <el-input-number v-model="checkInForm.nights" :min="1" :max="30" />
        </el-form-item>
        <el-form-item label="房间价格">
          <el-input :value="checkInForm.basePrice" disabled>
            <template #prepend>¥</template>
          </el-input>
        </el-form-item>
        <el-form-item label="总价">
          <el-input :value="checkInForm.basePrice * checkInForm.nights" disabled>
            <template #prepend>¥</template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkInVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCheckIn" :loading="submitting">确认入住</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="checkOutVisible" title="办理退房" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="房间号">{{ currentRoom.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="住客姓名">{{ currentRoom.guestName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentRoom.phone }}</el-descriptions-item>
        <el-descriptions-item label="离店日期">{{ formatDate(currentRoom.checkoutDate) }}</el-descriptions-item>
        <el-descriptions-item label="入住天数">{{ currentRoom.nights }} 晚</el-descriptions-item>
        <el-descriptions-item label="总费用">
          <span style="color: #f56c6c; font-size: 20px; font-weight: bold">
            ¥{{ currentRoom.basePrice * currentRoom.nights }}
          </span>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="checkOutVisible = false">取消</el-button>
        <el-button type="danger" @click="submitCheckOut" :loading="submitting">确认退房</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const rooms = ref([])
const checkInVisible = ref(false)
const checkOutVisible = ref(false)
const submitting = ref(false)
const checkInFormRef = ref()
const currentRoom = ref({})

const checkInForm = ref({
  roomId: null,
  roomNumber: '',
  guestName: '',
  phone: '',
  nights: 1,
  basePrice: 0
})

const checkInRules = {
  guestName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const isAdmin = computed(() => localStorage.getItem('userRole') === 'ADMIN')

const emptyCount = computed(() => rooms.value.filter(r => r.status === 'EMPTY').length)
const occupiedCount = computed(() => rooms.value.filter(r => r.status === 'OCCUPIED').length)

const fetchRooms = async () => {
  try {
    const response = await request.get('/rooms')
    rooms.value = response.data.data
  } catch (error) {
    console.error('获取房间列表失败:', error)
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const handleRoomClick = (room) => {
  if (room.status === 'EMPTY') {
    checkInForm.value = {
      roomId: room.id,
      roomNumber: room.roomNumber,
      guestName: '',
      phone: '',
      nights: 1,
      basePrice: room.basePrice
    }
    checkInVisible.value = true
  } else {
    currentRoom.value = room
    checkOutVisible.value = true
  }
}

const submitCheckIn = async () => {
  const valid = await checkInFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await request.post(`/rooms/${checkInForm.value.roomId}/check-in`, {
      guestName: checkInForm.value.guestName,
      phone: checkInForm.value.phone,
      nights: checkInForm.value.nights
    })
    ElMessage.success('入住办理成功')
    checkInVisible.value = false
    fetchRooms()
  } catch (error) {
    console.error('入住办理失败:', error)
  } finally {
    submitting.value = false
  }
}

const submitCheckOut = async () => {
  submitting.value = true
  try {
    await request.post(`/rooms/${currentRoom.value.id}/check-out`)
    ElMessage.success('退房办理成功')
    checkOutVisible.value = false
    fetchRooms()
  } catch (error) {
    console.error('退房办理失败:', error)
  } finally {
    submitting.value = false
  }
}

const goToRooms = () => {
  router.push('/rooms')
}

const goToOrders = () => {
  router.push('/orders')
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
  fetchRooms()
})
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.dashboard-header {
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

.header-stats {
  display: flex;
  align-items: center;
}

.dashboard-main {
  padding: 30px 40px;
}

.room-card {
  border-radius: 10px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  margin-bottom: 20px;
  min-height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.room-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.room-empty {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: white;
}

.room-occupied {
  background: linear-gradient(135deg, #409eff 0%, #79bbff 100%);
  color: white;
}

.room-number {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 10px;
}

.room-info {
  font-size: 14px;
}

.guest-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.checkout-date {
  font-size: 12px;
  opacity: 0.9;
}

.room-empty-text {
  font-size: 16px;
  opacity: 0.9;
}
</style>
