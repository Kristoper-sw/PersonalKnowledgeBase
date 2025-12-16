import request from '@/utils/request'
import type { LoginRequest, LoginResponse, RegisterRequest, User } from '@/types/user'

// 用户登录
export const login = (username: string, password: string) => {
  return request.post<LoginResponse>('/auth/login', {
    username,
    password
  })
}

// 用户注册
export const register = (data: RegisterRequest) => {
  return request.post('/auth/register', data)
}

// 获取用户信息
export const getUserInfo = () => {
  return request.get<User>('/user/info')
}

// 更新用户信息
export const updateUserInfo = (data: Partial<User>) => {
  return request.put('/user/info', data)
}

// 修改密码
export const changePassword = (oldPassword: string, newPassword: string) => {
  return request.put('/user/password', {
    oldPassword,
    newPassword
  })
}
