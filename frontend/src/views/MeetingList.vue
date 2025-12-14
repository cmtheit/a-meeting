<template>
  <div class="meeting-list">
    <a-card>
      <template #title>
        <div class="card-header">
          <span>{{ isAdminUser ? '所有用户预约会议' : '我的预约会议' }}</span>
          <a-space>
            <a-select
              v-if="isAdminUser"
              v-model:value="statusFilter"
              placeholder="筛选状态"
              style="width: 120px"
              allow-clear
              @change="loadMeetingList"
            >
              <a-select-option :value="undefined">全部</a-select-option>
              <a-select-option :value="0">待审批</a-select-option>
              <a-select-option :value="1">已批准</a-select-option>
              <a-select-option :value="2">已拒绝</a-select-option>
              <a-select-option :value="3">已取消</a-select-option>
            </a-select>
            <a-button v-if="!isAdminUser" type="primary" @click="$router.push('/book')">
              预约会议室
            </a-button>
          </a-space>
        </div>
      </template>

      <a-table
        :dataSource="meetingList"
        :columns="columns"
        :loading="loading"
        :pagination="{ pageSize: 10 }"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusText(record.status) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'approveTime'">
            <span v-if="record.status === 1 || record.status === 2">
              {{ record.updateTime ? dayjs(record.updateTime).format('YYYY-MM-DD HH:mm:ss') : '-' }}
            </span>
            <span v-else style="color: #999;">-</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <!-- 普通用户操作 -->
              <a-button v-if="!isAdminUser && record.status === 0" type="link" size="small" danger @click="handleCancel(record)">取消</a-button>
              <a-popover v-if="!isAdminUser && record.status === 2 && record.rejectReason" title="拒绝理由" placement="topLeft">
                <template #content>
                  <p style="margin: 0; max-width: 300px; white-space: pre-wrap;">{{ record.rejectReason }}</p>
                </template>
                <a-button type="link" size="small" danger>
                  <ExclamationCircleOutlined />
                  拒绝理由
                </a-button>
              </a-popover>
              
              <!-- 管理员操作 -->
              <template v-if="isAdminUser">
                <a-popover 
                  v-if="record.status === 0" 
                  placement="top" 
                  trigger="click"
                  :overlay-style="{ zIndex: 999 }"
                >
                  <template #content>
                    <a-space direction="vertical" style="width: 100%">
                      <a-button type="primary" block size="small" @click="handleApprove(record, true)">
                        <CheckOutlined />
                        批准
                      </a-button>
                      <a-button danger block size="small" @click="handleReject(record)">
                        <CloseOutlined />
                        拒绝
                      </a-button>
                      <a-button block size="small" @click="showDetail(record)">
                        <EyeOutlined />
                        查看详情
                      </a-button>
                    </a-space>
                  </template>
                  <a-button type="link" size="small">审批</a-button>
                </a-popover>
                <a-popover v-else-if="record.status === 2 && record.rejectReason" title="拒绝理由" placement="topLeft">
                  <template #content>
                    <p style="margin: 0; max-width: 300px; white-space: pre-wrap;">{{ record.rejectReason }}</p>
                  </template>
                  <a-button type="link" size="small" danger>
                    <ExclamationCircleOutlined />
                    拒绝理由
                  </a-button>
                </a-popover>
              </template>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 审批对话框 -->
    <a-modal
      v-model:open="approvalModalVisible"
      :title="rejectReasonVisible ? '拒绝会议' : '批准会议'"
      :ok-text="rejectReasonVisible ? '确认拒绝' : '确认批准'"
      :ok-button-props="{ danger: rejectReasonVisible }"
      @ok="submitApproval"
      @cancel="handleApprovalCancel"
      :confirm-loading="isApproving"
    >
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="会议主题">
          <span>{{ currentApprovalMeeting?.title }}</span>
        </a-form-item>
        <a-form-item label="会议室">
          <span>{{ currentApprovalMeeting?.roomId }}</span>
        </a-form-item>
        <a-form-item label="时间">
          <span>{{ currentApprovalMeeting?.startTime }} ~ {{ currentApprovalMeeting?.endTime }}</span>
        </a-form-item>
        <a-form-item label="参会人数">
          <span>{{ currentApprovalMeeting?.attendeeCount }}人</span>
        </a-form-item>
        <a-form-item label="组织者">
          <span>{{ currentApprovalMeeting?.organizer || '-' }}</span>
        </a-form-item>
        <a-form-item v-if="rejectReasonVisible" label="拒绝原因" required>
          <a-textarea
            v-model:value="rejectReason"
            :rows="3"
            placeholder="请输入拒绝原因"
            :maxlength="500"
            show-count
          />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 详情对话框 -->
    <a-modal
      v-model:open="detailModalVisible"
      title="会议详情"
      :footer="null"
      width="600px"
    >
      <a-descriptions :column="1" bordered v-if="currentDetailMeeting">
        <a-descriptions-item label="会议主题">{{ currentDetailMeeting.title }}</a-descriptions-item>
        <a-descriptions-item label="会议描述">{{ currentDetailMeeting.description || '-' }}</a-descriptions-item>
        <a-descriptions-item label="会议室ID">{{ currentDetailMeeting.roomId }}</a-descriptions-item>
        <a-descriptions-item label="组织者">{{ currentDetailMeeting.organizer || '-' }}</a-descriptions-item>
        <a-descriptions-item label="参会人数">{{ currentDetailMeeting.attendeeCount }}人</a-descriptions-item>
        <a-descriptions-item label="开始时间">{{ currentDetailMeeting.startTime }}</a-descriptions-item>
        <a-descriptions-item label="结束时间">{{ currentDetailMeeting.endTime }}</a-descriptions-item>
        <a-descriptions-item label="申请人ID">{{ currentDetailMeeting.applicantId }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="getStatusColor(currentDetailMeeting.status)">
            {{ getStatusText(currentDetailMeeting.status) }}
          </a-tag>
        </a-descriptions-item>
        <a-descriptions-item v-if="currentDetailMeeting.rejectReason" label="拒绝原因">
          {{ currentDetailMeeting.rejectReason }}
        </a-descriptions-item>
      </a-descriptions>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { ExclamationCircleOutlined, CheckOutlined, CloseOutlined, EyeOutlined } from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import { getMeetingList, getMyMeetings, updateMeeting, approveMeeting } from '@/api/meeting'
import { isAdmin, getUser } from '@/utils/auth'
import type { Meeting } from '@/types/meeting'
import type { ColumnType } from 'ant-design-vue/es/table'

const meetingList = ref<Meeting[]>([])
const loading = ref(false)
const statusFilter = ref<number | undefined>(undefined)
const approvalModalVisible = ref(false)
const rejectReasonVisible = ref(false)
const currentApprovalMeeting = ref<Meeting | null>(null)
const rejectReason = ref('')
const detailModalVisible = ref(false)
const currentDetailMeeting = ref<Meeting | null>(null)
const isApproving = ref(false)

const isAdminUser = computed(() => isAdmin())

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
    title: '会议室',
    dataIndex: 'roomId',
    key: 'roomId'
  },
  {
    title: '参会人数',
    dataIndex: 'attendeeCount',
    key: 'attendeeCount'
  },
  {
    title: '申请人',
    dataIndex: 'applicantId',
    key: 'applicantId',
    width: 100
  },
  {
    title: '组织者',
    dataIndex: 'organizer',
    key: 'organizer'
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
    title: '状态',
    key: 'status'
  },
  {
    title: '审批时间',
    dataIndex: 'updateTime',
    key: 'approveTime',
    width: 180
  },
  {
    title: '操作',
    key: 'action',
    width: 200
  }
]

const loadMeetingList = async () => {
  loading.value = true
  try {
    const currentUser = getUser()
    if (!currentUser || !currentUser.id) {
      message.error('请先登录')
      return
    }

    if (isAdminUser.value) {
      // 管理员：获取所有会议（包括所有状态的：待审批、已批准、已拒绝、已取消），但排除管理员自己的
      const res = await getMeetingList()
      let allMeetings = res.data || []
      // 过滤掉管理员自己的会议，保留所有状态的会议
      allMeetings = allMeetings.filter(meeting => meeting.applicantId !== currentUser.id)
      // 如果设置了状态筛选，则进一步过滤
      if (statusFilter.value !== undefined) {
        allMeetings = allMeetings.filter(meeting => meeting.status === statusFilter.value)
      }
      // 排序：待审批的排在前面，然后按创建时间倒序
      meetingList.value = allMeetings.sort((a, b) => {
        // 待审批的优先
        if (a.status === 0 && b.status !== 0) return -1
        if (a.status !== 0 && b.status === 0) return 1
        // 其他按创建时间倒序
        const timeA = a.createTime ? new Date(a.createTime).getTime() : 0
        const timeB = b.createTime ? new Date(b.createTime).getTime() : 0
        return timeB - timeA
      })
    } else {
      // 普通用户：只获取自己的会议
      const res = await getMyMeetings(currentUser.id)
      meetingList.value = res.data || []
    }
  } catch (error) {
    console.error('加载会议列表失败:', error)
    message.error('加载会议列表失败')
  } finally {
    loading.value = false
  }
}

const handleCancel = (row: Meeting) => {
  Modal.confirm({
    title: '提示',
    content: '确定要取消这条会议预约吗？',
    okText: '确定',
    cancelText: '取消',
    onOk: async () => {
      try {
        // 调用取消接口，将状态改为已取消(3)
        const updateData: Meeting = {
          ...row,
          status: 3
        }
        await updateMeeting(updateData)
        message.success('取消成功')
        loadMeetingList()
      } catch (error) {
        console.error('取消失败:', error)
        message.error('取消失败')
      }
    }
  })
}

const getStatusColor = (status: number): string => {
  const colorMap: Record<number, string> = {
    0: 'orange',  // 待审批
    1: 'success', // 已批准
    2: 'error',   // 已拒绝
    3: 'default'  // 已取消
  }
  return colorMap[status] || 'default'
}

const getStatusText = (status: number): string => {
  const textMap: Record<number, string> = {
    0: '待审批',
    1: '已批准',
    2: '已拒绝',
    3: '已取消'
  }
  return textMap[status] || '未知'
}

const handleApprove = (row: Meeting, approved: boolean) => {
  currentApprovalMeeting.value = row
  rejectReasonVisible.value = !approved
  rejectReason.value = ''
  approvalModalVisible.value = true
}

const handleReject = (row: Meeting) => {
  handleApprove(row, false)
}

const submitApproval = async () => {
  if (!currentApprovalMeeting.value) return
  
  const currentUser = getUser()
  if (!currentUser || !currentUser.id) {
    message.error('请先登录')
    return
  }

  if (rejectReasonVisible.value && !rejectReason.value.trim()) {
    message.warning('请输入拒绝原因')
    return
  }

  isApproving.value = true
  try {
    await approveMeeting({
      meetingId: currentApprovalMeeting.value.id!,
      approverId: currentUser.id,
      approved: !rejectReasonVisible.value,
      rejectReason: rejectReasonVisible.value ? rejectReason.value : undefined
    })
    message.success(rejectReasonVisible.value ? '已拒绝' : '已批准')
    approvalModalVisible.value = false
    rejectReason.value = ''
    currentApprovalMeeting.value = null
    loadMeetingList()
  } catch (error: any) {
    message.error(error.response?.data?.message || '审批失败')
  } finally {
    isApproving.value = false
  }
}

const handleApprovalCancel = () => {
  approvalModalVisible.value = false
  rejectReasonVisible.value = false
  rejectReason.value = ''
  currentApprovalMeeting.value = null
}

const showDetail = (row: Meeting) => {
  currentDetailMeeting.value = { ...row }
  detailModalVisible.value = true
}

onMounted(() => {
  loadMeetingList()
})
</script>

<style scoped>
.meeting-list {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
