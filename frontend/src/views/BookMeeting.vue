<template>
  <div class="book-meeting">
    <a-card>
      <template #title>
        <span>预约会议室</span>
      </template>

      <a-steps :current="currentStep" style="margin-bottom: 30px">
        <a-step title="选择条件" />
        <a-step title="选择会议室" />
        <a-step title="填写信息" />
      </a-steps>

      <!-- 步骤1：选择条件 -->
      <div v-if="currentStep === 0" class="step-content">
        <a-form :model="searchForm" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
          <a-form-item label="会议日期" name="date" :rules="[{ required: true, message: '请选择会议日期' }]">
            <a-date-picker
              v-model:value="searchForm.date"
              style="width: 100%"
              placeholder="请选择会议日期"
              @change="handleDateChange"
            />
          </a-form-item>
          <a-form-item label="开始时间" name="startTime" :rules="[{ required: true, message: '请选择开始时间' }]">
            <a-time-picker
              v-model:value="searchForm.startTime"
              format="HH:mm"
              style="width: 100%"
              placeholder="请选择开始时间"
            />
          </a-form-item>
          <a-form-item label="结束时间" name="endTime" :rules="[{ required: true, message: '请选择结束时间' }]">
            <a-time-picker
              v-model:value="searchForm.endTime"
              format="HH:mm"
              style="width: 100%"
              placeholder="请选择结束时间"
            />
          </a-form-item>
          <a-form-item label="参会人数" name="capacity" :rules="[{ required: true, message: '请输入参会人数' }]">
            <a-input-number
              v-model:value="searchForm.capacity"
              :min="1"
              :max="100"
              style="width: 100%"
              placeholder="请输入参会人数"
            />
          </a-form-item>
          <a-form-item>
            <a-button type="primary" @click="searchRooms" :loading="searching">
              查找可用会议室
            </a-button>
          </a-form-item>
        </a-form>
      </div>

      <!-- 步骤2：选择会议室 -->
      <div v-if="currentStep === 1" class="step-content">
        <a-spin :spinning="searching">
          <a-empty v-if="availableRooms.length === 0" description="没有找到可用会议室" />
          <a-row :gutter="16" v-else>
            <a-col :span="8" v-for="room in availableRooms" :key="room.id">
              <a-card
                :title="room.name"
                :hoverable="true"
                :class="{ 'selected-room': selectedRoom?.id === room.id }"
                @click="selectRoom(room)"
                style="margin-bottom: 16px; cursor: pointer"
              >
                <p><strong>房号：</strong>{{ room.location || '-' }}</p>
                <p><strong>容纳人数：</strong>{{ room.capacity }}人</p>
                <p v-if="room.area"><strong>面积：</strong>{{ room.area }} ㎡</p>
                <p v-if="room.purpose"><strong>用途：</strong>{{ room.purpose }}</p>
                <p><strong>设备：</strong>{{ room.equipment || '无' }}</p>
                <p v-if="room.description">{{ room.description }}</p>
              </a-card>
            </a-col>
          </a-row>
        </a-spin>
        <div style="margin-top: 20px">
          <a-button @click="currentStep = 0">上一步</a-button>
          <a-button type="primary" @click="nextStep" :disabled="!selectedRoom" style="margin-left: 10px">
            下一步
          </a-button>
        </div>
      </div>

      <!-- 步骤3：填写信息 -->
      <div v-if="currentStep === 2" class="step-content">
        <a-form :model="meetingForm" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
          <a-form-item label="会议主题" name="title" :rules="[{ required: true, message: '请输入会议主题' }]">
            <a-input v-model:value="meetingForm.title" placeholder="请输入会议主题" />
          </a-form-item>
          <a-form-item label="会议描述" name="description">
            <a-textarea v-model:value="meetingForm.description" :rows="3" placeholder="请输入会议描述" />
          </a-form-item>
          <a-form-item label="组织者" name="organizer">
            <a-input v-model:value="meetingForm.organizer" placeholder="请输入组织者" />
          </a-form-item>
          <a-form-item>
            <a-button @click="currentStep = 1">上一步</a-button>
            <a-button type="primary" @click="submitBooking" :loading="submitting" style="margin-left: 10px">
              提交预约
            </a-button>
          </a-form-item>
        </a-form>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import dayjs, { type Dayjs } from 'dayjs'
import { getAvailableRooms } from '@/api/meetingRoom'
import { bookMeeting } from '@/api/meeting'
import { getUser } from '@/utils/auth'
import type { MeetingRoom } from '@/types/meetingRoom'
import type { Meeting } from '@/types/meeting'

const router = useRouter()
const currentStep = ref(0)
const searching = ref(false)
const submitting = ref(false)
const availableRooms = ref<MeetingRoom[]>([])
const selectedRoom = ref<MeetingRoom | null>(null)

const searchForm = reactive({
  date: null as Dayjs | null,
  startTime: null as Dayjs | null,
  endTime: null as Dayjs | null,
  capacity: null as number | null
})

const meetingForm = reactive({
  title: '',
  description: '',
  organizer: ''
})

const handleDateChange = () => {
  // 日期变化时的处理
}

const searchRooms = async () => {
  if (!searchForm.date || !searchForm.startTime || !searchForm.endTime || !searchForm.capacity) {
    message.warning('请填写完整的查询条件')
    return
  }

  searching.value = true
  try {
    const dateStr = searchForm.date.format('YYYY-MM-DD')
    const startTimeStr = `${dateStr} ${searchForm.startTime.format('HH:mm:ss')}`
    const endTimeStr = `${dateStr} ${searchForm.endTime.format('HH:mm:ss')}`

    const res = await getAvailableRooms({
      startTime: startTimeStr,
      endTime: endTimeStr,
      capacity: searchForm.capacity!
    })

    availableRooms.value = res.data || []
    if (availableRooms.value.length === 0) {
      message.warning('没有找到可用会议室，请调整查询条件')
    } else {
      currentStep.value = 1
    }
  } catch (error) {
    console.error('查询失败:', error)
  } finally {
    searching.value = false
  }
}

const selectRoom = (room: MeetingRoom) => {
  selectedRoom.value = room
}

const nextStep = () => {
  if (selectedRoom.value) {
    currentStep.value = 2
  }
}

const submitBooking = async () => {
  if (!meetingForm.title) {
    message.warning('请输入会议主题')
    return
  }

  submitting.value = true
  try {
    const user = getUser()
    if (!user || !user.id) {
      message.error('请先登录')
      router.push('/login')
      return
    }

    const dateStr = searchForm.date!.format('YYYY-MM-DD')
    const startTimeStr = `${dateStr} ${searchForm.startTime!.format('HH:mm:ss')}`
    const endTimeStr = `${dateStr} ${searchForm.endTime!.format('HH:mm:ss')}`

    const meeting: Meeting = {
      title: meetingForm.title,
      description: meetingForm.description,
      startTime: startTimeStr,
      endTime: endTimeStr,
      roomId: selectedRoom.value!.id,
      organizer: meetingForm.organizer || user.username,
      attendeeCount: searchForm.capacity!,
      applicantId: user.id,
      status: 0 // 待审批
    }

    await bookMeeting(meeting)
    message.success('预约成功，等待审批')
    router.push('/meeting')
  } catch (error: any) {
    message.error(error.response?.data?.message || '预约失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.book-meeting {
  max-width: 1200px;
  margin: 0 auto;
}

.step-content {
  min-height: 400px;
}

.selected-room {
  border: 2px solid #1890ff;
}
</style>

