import type { Request, RequestFilter, RequestView } from './models.ts'
import { MOCK_REQUESTS, MOCK_ASSETS, MOCK_USERS } from './mockData'
import api from './api'

export const requestService = {
  async getRequests(
    filter: RequestFilter,
  ): Promise<{ content: RequestView[]; totalElements: number }> {
    const { data } = await api.get<{ content: RequestView[]; totalElements: number }>('/requests', {
      params: filter,
    })
    return data
  },

  async getRequestById(id: number): Promise<RequestView> {
    const { data } = await api.get<RequestView>(`/requests/${id}`)
    return data
  },

  async createRequest(payload: Partial<Request>): Promise<Request> {
    const { data } = await api.post<Request>('/requests', payload)
    return data
  },

  async updateRequest(id: number, payload: Partial<Request>): Promise<Request> {
    const { data } = await api.put<Request>(`/requests/${id}`, payload)
    return data
  },
}
