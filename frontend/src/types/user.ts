export interface User {
  id?: number
  username: string
  password?: string
  role: 'admin' | 'user'
  createTime?: string
}

export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  confirmPassword: string
}

export interface LoginResponse {
  token?: string
  user: User
}

