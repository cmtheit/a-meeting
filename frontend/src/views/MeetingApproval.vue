<template>
  <div class="meeting-approval">
    <a-card>
      <template #title>
        <span>会议审批</span>
      </template>

      <a-table
        :dataSource="pendingMeetings"
        :columns="columns"
        :loading="loading"
        :pagination="{ pageSize: 10 }"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag color="orange">待审批</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="showDetail(record)">详情</a-button>
              <a-button type="link" size="small" @click="handleApprove(record, true)">通过</a-button>
              <a-button type="link" size="small" danger @click="handleApprove(record, false)">拒绝</a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 审批对话框 -->
    <a-modal
      v-model:open="approvalModalVisible"
      :title="approvalForm.approved ? '审批通过' : '审批拒绝'"
      @ok="submitApproval"
      @cancel="approvalModalVisible = false"
    >
      <a-form :model="approvalForm" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="会议主题">
          <span>{{ approvalForm.title }}</span>
        </a-form-item>
        <a-form-item label="会议室">
          <span>{{ approvalForm.roomName }}</span>
        </a-form-item>
        <a-form-item label="时间">
          <span>{{ approvalForm.startTime }} ~ {{ approvalForm.endTime }}</span>
        </a-form-item>
        <a-form-item label="参会人数">
          <span>{{ approvalForm.attendeeCount }}人</span>
        </a-form-item>
        <a-form-item v-if="!approvalForm.approved" label="拒绝原因" name="rejectReason">
          <a-textarea v-model:value="approvalForm.rejectReason" :rows="3" placeholder="请输入拒绝原因" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 详情对话框 -->
    <a-modal
      v-model:open="detailModalVisible"
      title="会议详情"
      :footer="null"
    >
      <a-descriptions :column="1" bordered>
        <a-descriptions-item label="会议主题">{{ currentMeeting?.title }}</a-descriptions-item>
        <a-descriptions-item label="会议描述">{{ currentMeeting?.description || '无' }}</a-descriptions-item>
        <a-descriptions-item label="开始时间">{{ currentMeeting?.startTime }}</a-descriptions-item>
        <a-descriptions-item label="结束时间">{{ currentMeeting?.endTime }}</a-descriptions-item>
        <a-descriptions-item label="参会人数">{{ currentMeeting?.attendeeCount }}人</a-descriptions-item>
        <a-descriptions-item label="组织者">{{ currentMeeting?.organizer }}</a-descriptions-item>
      </a-descriptions>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { getPendingMeetings, approveMeeting } from '@/api/meeting'
import { getRoomById } from '@/api/meetingRoom'
import { getUser } from '@/utils/auth'
import type { Meeting } from '@/types/meeting'
import type { MeetingRoom } from '@/types/meetingRoom'
import type { ColumnType } from 'ant-design-vue/es/table'

const loading = ref(false)
const pendingMeetings = ref<Meeting[]>([])
const approvalModalVisible = ref(false)
const detailModalVisible = ref(false)
const currentMeeting = ref<Meeting | null>(null)

const approvalForm = ref({
  meetingId: null as number | null,
  approved: true,
  rejectReason: '',
  title: '',
  roomName: '',
  startTime: '',
  endTime: '',
  attendeeCount: 0
})

const columns: ColumnType[] = [
  {
    title: 'ID',
    dataIndex: 'id',
    key: 'id',
    width: 80
  },
  {
    title: '会议主题',
    dataIndex: 'title',
    key: 'title'
  },
  {
    title: '开始时间',
    dataIndex: 'startTime',
    key: 'startTime'
  },
  {
    title: '结束时间',
    dataIndex: 'endTime',
    key: 'endTime'
  },
  {
    title: '参会人数',
    dataIndex: 'attendeeCount',
    key: 'attendeeCount'
  },
  {
    title: '组织者',
    dataIndex: 'organizer',
    key: 'organizer'
  },
  {
    title: '状态',
    key: 'status'
  },
  {
    title: '操作',
    key: 'action',
    width: 200
  }
]

const loadPendingMeetings = async () => {
  loading.value = true
  try {
    const res = await getPendingMeetings()
    pendingMeetings.value = res.data || []
  } catch (error) {
    console.error('加载待审批会议失败:', error)
  } finally {
    loading.value = false
  }
}

const showDetail = async (meeting: Meeting) => {
  currentMeeting.value = meeting
  detailModalVisible.value = true
}

const handleApprove = async (meeting: Meeting, approved: boolean) => {
  try {
    // 获取会议室信息
    let roomName = '未知'
    if (meeting.roomId) {
      const roomRes = await getRoomById(meeting.roomId)
      roomName = roomRes.data?.name || '未知'
    }

    approvalForm.value = {
      meetingId: meeting.id!,
      approved,
      rejectReason: '',
      title: meeting.title,
      roomName,
      startTime: meeting.startTime,
      endTime: meeting.endTime,
      attendeeCount: meeting.attendeeCount || 0
    }
    approvalModalVisible.value = true
  } catch (error) {
    console.error('获取会议室信息失败:', error)
  }
}

const submitApproval = async () => {
  if (!approvalForm.value.approved && !approvalForm.value.rejectReason) {
    message.warning('请输入拒绝原因')
    return
  }

  try {
    const user = getUser()
    if (!user || !user.id) {
      message.error('请先登录')
      return
    }

    await approveMeeting({
      meetingId: approvalForm.value.meetingId!,
      approverId: user.id,
      approved: approvalForm.value.approved,
      rejectReason: approvalForm.value.rejectReason
    })

    message.success(approvalForm.value.approved ? '审批通过' : '已拒绝')
    approvalModalVisible.value = false
    loadPendingMeetings()
  } catch (error: any) {
    message.error(error.response?.data?.message || '审批失败')
  }
}

onMounted(() => {
  loadPendingMeetings()
})
</script>

<style scoped>
.meeting-approval {
  max-width: 1200px;
  margin: 0 auto;
}
</style>

