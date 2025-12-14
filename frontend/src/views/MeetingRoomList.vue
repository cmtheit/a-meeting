<template>
  <div class="meeting-room-list">
    <a-card>
      <template #title>
        <div class="card-header">
          <span>会议室列表</span>
          <a-button v-if="isAdminUser" type="primary" @click="$router.push('/create-room')">
            创建会议室
          </a-button>
        </div>
      </template>

      <a-table
        :dataSource="roomList"
        :columns="columns"
        :loading="loading"
        :pagination="{ pageSize: 10 }"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 0 ? 'success' : 'error'">
              {{ record.status === 0 ? '可用' : '维护中' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'area'">
            <span>{{ record.area ? `${record.area} ㎡` : '-' }}</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button v-if="isAdminUser" type="link" size="small" @click="handleEdit(record)">
                编辑
              </a-button>
              <a-button v-if="isAdminUser" type="link" size="small" danger @click="handleDelete(record)">
                删除
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 编辑对话框 -->
    <a-modal
      v-model:open="dialogVisible"
      title="编辑会议室"
      width="600px"
      @ok="handleSubmit"
      @cancel="handleDialogClose"
    >
      <a-form
        :model="form"
        :rules="rules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
        ref="formRef"
      >
        <a-form-item label="会议室名称" name="name">
          <a-input v-model:value="form.name" placeholder="请输入会议室名称" />
        </a-form-item>

        <a-form-item label="房号" name="location">
          <a-input v-model:value="form.location" placeholder="请输入房号，如：1楼101" />
        </a-form-item>

        <a-form-item label="容纳人数" name="capacity">
          <a-input-number
            v-model:value="form.capacity"
            :min="1"
            :max="1000"
            style="width: 100%"
            placeholder="请输入容纳人数"
          />
        </a-form-item>

        <a-form-item label="面积（㎡）" name="area">
          <a-input-number
            v-model:value="form.area"
            :min="0"
            :max="10000"
            :precision="2"
            style="width: 100%"
            placeholder="请输入面积"
          />
        </a-form-item>

        <a-form-item label="用途" name="purpose">
          <a-input
            v-model:value="form.purpose"
            placeholder="请输入用途，如：会议、培训、活动等"
          />
        </a-form-item>

        <a-form-item label="设备" name="equipment">
          <a-input
            v-model:value="form.equipment"
            placeholder="请输入设备信息，如：投影仪,白板,视频会议"
          />
        </a-form-item>

        <a-form-item label="状态" name="status">
          <a-radio-group v-model:value="form.status">
            <a-radio :value="0">可用</a-radio>
            <a-radio :value="1">维护中</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { getRoomList, updateRoom, deleteRoom } from '@/api/meetingRoom'
import { isAdmin } from '@/utils/auth'
import type { MeetingRoom } from '@/types/meetingRoom'
import type { ColumnType } from 'ant-design-vue/es/table'
import type { FormInstance } from 'ant-design-vue'

const roomList = ref<MeetingRoom[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

const isAdminUser = computed(() => isAdmin())

const form = reactive<MeetingRoom>({
  id: undefined,
  name: '',
  location: '',
  capacity: 1,
  area: undefined,
  purpose: '',
  equipment: '',
  status: 0
})

const rules = {
  name: [{ required: true, message: '请输入会议室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入会议室位置', trigger: 'blur' }],
  capacity: [
    { required: true, message: '请输入容纳人数', trigger: 'blur' },
    { type: 'number', min: 1, message: '容纳人数至少为1人', trigger: 'blur' }
  ]
}

const columns = computed<ColumnType[]>(() => {
  const baseColumns: ColumnType[] = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 80
    },
    {
      title: '会议室名称',
      dataIndex: 'name',
      key: 'name'
    },
    {
      title: '房号',
      dataIndex: 'location',
      key: 'location',
      width: 120
    },
    {
      title: '容纳人数',
      dataIndex: 'capacity',
      key: 'capacity',
      width: 100
    },
    {
      title: '面积（㎡）',
      dataIndex: 'area',
      key: 'area',
      width: 100
    },
    {
      title: '用途',
      dataIndex: 'purpose',
      key: 'purpose',
      width: 150
    },
    {
      title: '设备',
      dataIndex: 'equipment',
      key: 'equipment'
    },
    {
      title: '状态',
      key: 'status',
      width: 100
    }
  ]
  
  // 只有管理员才显示操作列
  if (isAdminUser.value) {
    baseColumns.push({
      title: '操作',
      key: 'action',
      width: 150
    })
  }
  
  return baseColumns
})

const loadRoomList = async () => {
  loading.value = true
  try {
    const res = await getRoomList()
    roomList.value = res.data || []
  } catch (error) {
    console.error('加载会议室列表失败:', error)
    message.error('加载会议室列表失败')
  } finally {
    loading.value = false
  }
}

const handleEdit = (row: MeetingRoom) => {
  form.id = row.id
  form.name = row.name
  form.location = row.location || ''
  form.capacity = row.capacity
  form.area = row.area
  form.purpose = row.purpose || ''
  form.equipment = row.equipment || ''
  form.status = row.status
  dialogVisible.value = true
}

const handleDelete = (row: MeetingRoom) => {
  Modal.confirm({
    title: '提示',
    content: '确定要删除这个会议室吗？',
    okText: '确定',
    cancelText: '取消',
    onOk: async () => {
      try {
        await deleteRoom(row.id!)
        message.success('删除成功')
        loadRoomList()
      } catch (error) {
        console.error('删除失败:', error)
        message.error('删除失败')
      }
    }
  })
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    await updateRoom(form)
    message.success('更新成功')
    dialogVisible.value = false
    loadRoomList()
  } catch (error: any) {
    if (error.errorFields) {
      // 表单验证错误
      return
    }
    message.error(error.response?.data?.message || '更新失败')
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  form.id = undefined
  form.name = ''
  form.location = ''
  form.capacity = 1
  form.area = undefined
  form.purpose = ''
  form.equipment = ''
  form.status = 0
}

onMounted(() => {
  loadRoomList()
})
</script>

<style scoped>
.meeting-room-list {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

