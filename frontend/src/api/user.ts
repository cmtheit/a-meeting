import request from '@/utils/request'
import { ApiResponse } from '@/types/meeting'
import { LoginForm, RegisterForm, LoginResponse } from '@/types/user'

export function login(data: LoginForm): Promise<ApiResponse<LoginResponse>> {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function register(data: RegisterForm): Promise<ApiResponse<null>> {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function logout(): Promise<ApiResponse<null>> {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

