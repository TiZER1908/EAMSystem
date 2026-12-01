import type { WorkOrderDetailView, WorkOrderFilter, WorkOrderView, WorkOrder } from './models.ts'
import {
  MOCK_WORK_ORDERS,
  MOCK_ASSETS,
  MOCK_USERS,
  MOCK_REQUESTS,
  MOCK_WORK_ORDER_TASKS,
  MOCK_WORK_ORDER_SPARE_PARTS,
  MOCK_SPARE_PARTS,
} from './mockData'
import api from './api'

export const workOrderService = {
  async getWorkOrders(
    filter: WorkOrderFilter,
  ): Promise<{ content: WorkOrderView[]; totalElements: number }> {
    const { data } = await api.get<{ content: WorkOrderView[]; totalElements: number }>(
      '/work-orders',
      {
        params: filter,
      },
    )
    return data
  },

  async getWorkOrderById(id: number): Promise<WorkOrderDetailView> {
    const { data } = await api.get<WorkOrderDetailView>(`/work-orders/${id}`)
    return data
  },

  async updateWorkOrder(id: number, payload: Partial<WorkOrder>): Promise<WorkOrder> {
    const { data } = await api.put<WorkOrder>(`/work-orders/${id}`, payload)
    return data
  },

  async createWorkOrder(payload: Partial<WorkOrder>): Promise<WorkOrder> {
    const { data } = await api.post<WorkOrder>('/work-orders', payload)
    return data
  },
}
