import type {
  WorkOrderDetailView,
  WorkOrderFilter,
  WorkOrderView,
  WorkOrder,
  WorkOrderSparePart,
} from './models.ts'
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

  async changeStatus(id: number, payload: Partial<WorkOrder>): Promise<WorkOrder> {
    const { data } = await api.put<WorkOrder>(`/work-orders/${id}/status`, payload)
    return data
  },

  async addTask(workOrderId: number, name: string, sortOrder: number): Promise<void> {
    await api.post(`/work-orders/${workOrderId}/tasks`, { name, sortOrder })
  },

  async updateTask(
    workOrderId: number,
    taskId: number,
    name: string,
    volume: string | null,
  ): Promise<void> {
    await api.put(`/work-orders/${workOrderId}/tasks/${taskId}`, { name, volume })
  },

  async completeTask(workOrderId: number, taskId: number): Promise<void> {
    await api.put(`/work-orders/${workOrderId}/tasks/${taskId}/complete`)
  },

  async cancelTask(workOrderId: number, taskId: number): Promise<void> {
    await api.put(`/work-orders/${workOrderId}/tasks/${taskId}/cancel`)
  },

  async toggleTask(workOrderId: number, taskId: number): Promise<void> {
    await api.put(`/work-orders/${workOrderId}/tasks/${taskId}/toggle`)
  },

  async removeTask(workOrderId: number, taskId: number): Promise<void> {
    await api.delete(`/work-orders/${workOrderId}/tasks/${taskId}`)
  },

  async addSparePart(
    workOrderId: number,
    sparePartId: number,
    plannedQuantity: number,
  ): Promise<void> {
    await api.post(`/work-orders/${workOrderId}/spare-parts`, { sparePartId, plannedQuantity })
  },

  async updateSparePartPlannedQuantity(
    workOrderId: number,
    wospId: number,
    plannedQuantity: number,
  ): Promise<void> {
    await api.put(`/work-orders/${workOrderId}/spare-parts/planned/${wospId}`, { plannedQuantity })
  },

  async updateSparePartActualQuantity(
    workOrderId: number,
    wospId: number,
    actualQuantity: number,
  ): Promise<void> {
    await api.put(`/work-orders/${workOrderId}/spare-parts/actual/${wospId}`, { actualQuantity })
  },

  async removeSparePart(workOrderId: number, wospId: number): Promise<void> {
    await api.delete(`/work-orders/${workOrderId}/spare-parts/${wospId}`)
  },
}
