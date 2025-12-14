export interface Meeting {
  id?: number
  title: string
  description?: string
  startTime: string
  endTime: string
  roomId?: number
  location?: string
  organizer?: string
  attendeeCount?: number
  status: number // 0-待审批，1-已批准，2-已拒绝，3-已取消
  applicantId?: number
  approverId?: number
  rejectReason?: string
  createTime?: string
  updateTime?: string
}

export interface MeetingForm {
  id?: number | null
  title: string
  description: string
  startTime: string
  endTime: string
  location: string
  organizer: string
  status: number
}

export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

