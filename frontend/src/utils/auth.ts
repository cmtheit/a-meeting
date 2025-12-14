import { User } from '@/types/user'

const TOKEN_KEY = 'meeting_token'
const USER_KEY = 'meeting_user'

export function setToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

export function setUser(user: User) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function getUser(): User | null {
  const userStr = localStorage.getItem(USER_KEY)
  return userStr ? JSON.parse(userStr) : null
}

export function removeUser() {
  localStorage.removeItem(USER_KEY)
}

export function isLoggedIn(): boolean {
  return !!getToken() && !!getUser()
}

export function isAdmin(): boolean {
  const user = getUser()
  return user?.role === 'admin'
}

export function clearAuth() {
  removeToken()
  removeUser()
}

