import type { User, UserFilter, UserShort } from './models.ts'
import { MOCK_USERS } from './mockData'

import api from './api'

export function fullName(user: User): string {
  return [user.lastName, user.firstName, user.middleName].filter(Boolean).join(' ')
}

export const userService = {
  async getUsers(filter: UserFilter): Promise<{ content: User[]; totalElements: number }> {
    const { data } = await api.get('/users', { params: filter })
    return data
  },

  async getUserById(id: number): Promise<User> {
    const { data } = await api.get<User>(`/users/${id}`)
    return data
  },

  async updateUser(id: number, payload: Partial<User>): Promise<User> {
    const { data } = await api.put<User>(`/users/${id}`, payload)
    return data
  },

  async blockUser(id: number): Promise<void> {
    await api.patch(`/admin/users/${id}/block`)
  },

  async unblockUser(id: number): Promise<void> {
    await api.patch(`/admin/users/${id}/unblock`)
  },

  async adminChangePassword(id: number, payload: { newPassword: string }): Promise<void> {
    await api.post(`/admin/users/${id}/change-password`, payload)
  },

  async updateProfile(id: number, payload: Partial<User>): Promise<User> {
    const { data } = await api.put<User>(`/users/${id}/profile`, payload)
    return data
  },

  async changePassword(
    id: number,
    payload: { currentPassword: string; newPassword: string },
  ): Promise<void> {
    await api.post(`/users/${id}/change-password`, payload)
  },

  async createUser(payload: Partial<User>): Promise<User> {
    const { data } = await api.post<User>('/users', payload)
    return data
  },

  async deleteUser(id: number): Promise<void> {
    await api.delete(`/users/${id}`)
  },
}
