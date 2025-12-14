import request from '@/utils/request'
import { ApiResponse } from '@/types/meeting'
import type { Meeting } from '@/types/meeting'

export function getMeetingList(): Promise<ApiResponse<Meeting[]>> {
  return request({
    url: '/meeting/list',
    method: 'get'
  })
}

export function getMeetingById(id: number): Promise<ApiResponse<Meeting>> {
  return request({
    url: `/meeting/${id}`,
    method: 'get'
  })
}

export function getMyMeetings(applicantId: number): Promise<ApiResponse<Meeting[]>> {
  return request({
    url: `/meeting/my?applicantId=${applicantId}`,
    method: 'get'
  })
}

export function getPendingMeetings(): Promise<ApiResponse<Meeting[]>> {
  return request({
    url: '/meeting/pending',
    method: 'get'
  })
}

export function bookMeeting(data: Meeting): Promise<ApiResponse<Meeting>> {
  return request({
    url: '/meeting/book',
    method: 'post',
    data
  })
}

export function approveMeeting(params: {
  meetingId: number
  approverId: number
  approved: boolean
  rejectReason?: string
}): Promise<ApiResponse<null>> {
  return request({
    url: '/meeting/approve',
    method: 'post',
    data: params
  })
}

export function saveMeeting(data: Meeting): Promise<ApiResponse<Meeting>> {
  return request({
    url: '/meeting/save',
    method: 'post',
    data
  })
}

export function updateMeeting(data: Meeting): Promise<ApiResponse<Meeting>> {
  return request({
    url: '/meeting/update',
    method: 'put',
    data
  })
}

export function deleteMeeting(id: number): Promise<ApiResponse<null>> {
  return request({
    url: `/meeting/${id}`,
    method: 'delete'
  })
}

