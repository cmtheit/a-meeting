export interface MeetingRoom {
  id?: number
  name: string
  location?: string // 房号
  capacity: number // 容纳人数
  area?: number // 面积（平方米）
  purpose?: string // 用途
  equipment?: string
  description?: string
  status: number
  createTime?: string
  updateTime?: string
}

export interface RoomSearchParams {
  startTime: string
  endTime: string
  capacity: number
}

