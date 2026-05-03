<template>
  <div class="rooms-container">
    <el-header class="rooms-header">
      <div class="header-title">房间设置</div>
      <div class="header-actions">
        <el-button type="primary" @click="goToDashboard">返回房态</el-button>
        <el-button type="success" @click="handleAddRoom">添加房间</el-button>
        <el-button type="danger" @click="logout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="rooms-main">
      <el-table :data="rooms" border stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roomNumber" label="房间号" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'EMPTY' ? 'success' : 'primary'" effect="dark">
              {{ scope.row.status === 'EMPTY' ? '空房' : '住房' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="basePrice" label="基础房价" width="120">
          <template #default="scope">
            ¥{{ scope.row.basePrice }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              @click="handleEditRoom(scope.row)"
            >
              修改房价
            </el-button>
            <el-button
              type="danger"
              size="small"
              :disabled="scope.row.status === 'OCCUPIED'"
              @click="handleDeleteRoom(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>

    <el-dialog v-model="roomDialogVisible" :title="isEdit ? '修改房间' : '添加房间'" width="500px">
      <el-form :model="roomForm" :rules="roomRules" ref="roomFormRef" label-width="80px">
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="roomForm.roomNumber" placeholder="请输入房间号" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="基础房价" prop="basePrice">
          <el-input-number v-model="roomForm.basePrice" :min="0" :step="10" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roomDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoom" :loading="submitting">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const rooms = ref([])
const roomDialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const roomFormRef = ref()

const roomForm = ref({
  id: null,
  roomNumber: '',
  basePrice: 0
})

const roomRules = {
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  basePrice: [{ required: true, message: '请输入基础房价', trigger: 'blur' }]
}

const fetchRooms = async () => {
  try {
    const response = await axios.get('/api/rooms')
    rooms.value = response.data.data
  } catch (error) {
    ElMessage.error('获取房间列表失败')
  }
}

const handleAddRoom = () => {
  isEdit.value = false
  roomForm.value = {
    id: null,
    roomNumber: '',
    basePrice: 0
  }
  roomDialogVisible.value = true
}

const handleEditRoom = (row) => {
  isEdit.value = true
  roomForm.value = {
    id: row.id,
    roomNumber: row.roomNumber,
    basePrice: row.basePrice
  }
  roomDialogVisible.value = true
}

const handleDeleteRoom = (row) => {
  ElMessageBox.confirm(`确定要删除房间 ${row.roomNumber} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/api/rooms/${row.id}`)
      ElMessage.success('删除成功')
      fetchRooms()
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }).catch(() => {})
}

const submitRoom = async () => {
  const valid = await roomFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await axios.put(`/api/rooms/${roomForm.value.id}`, {
        basePrice: roomForm.value.basePrice
      })
      ElMessage.success('修改成功')
    } else {
      await axios.post('/api/rooms', {
        roomNumber: roomForm.value.roomNumber,
        basePrice: roomForm.value.basePrice
      })
      ElMessage.success('添加成功')
    }
    roomDialogVisible.value = false
    fetchRooms()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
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
  fetchRooms()
})
</script>

<style scoped>
.rooms-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.rooms-header {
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

.rooms-main {
  padding: 30px 40px;
}
</style>
