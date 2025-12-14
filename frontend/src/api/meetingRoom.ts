import request from '@/utils/request'
import { ApiResponse } from '@/types/meeting'
import type { MeetingRoom, RoomSearchParams } from '@/types/meetingRoom'

export function getRoomList(): Promise<ApiResponse<MeetingRoom[]>> {
  return request({
    url: '/room/list',
    method: 'get'
  })
}

export function getRoomById(id: number): Promise<ApiResponse<MeetingRoom>> {
  return request({
    url: `/room/${id}`,
    method: 'get'
  })
}

export function getAvailableRooms(params: RoomSearchParams): Promise<ApiResponse<MeetingRoom[]>> {
  return request({
    url: '/room/available',
    method: 'post',
    data: params
  })
}

export function saveRoom(data: MeetingRoom): Promise<ApiResponse<MeetingRoom>> {
  return request({
    url: '/room/save',
    method: 'post',
    data
  })
}

export function updateRoom(data: MeetingRoom): Promise<ApiResponse<MeetingRoom>> {
  return request({
    url: '/room/update',
    method: 'put',
    data
  })
}

export function deleteRoom(id: number): Promise<ApiResponse<null>> {
  return request({
    url: `/room/${id}`,
    method: 'delete'
  })
}

