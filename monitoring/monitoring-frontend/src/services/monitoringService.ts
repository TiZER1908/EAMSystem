import api from './api'
import type { MonitoringData, MonitoringEvent, EventFilter } from './models.ts'

export const monitoringService = {
  async getMonitoringData(): Promise<MonitoringData> {
    const { data } = await api.get<MonitoringData>('/monitoring/data')
    return data
  },

  async switchoverLeader(targetNode: string): Promise<void> {
    await api.post('/correction/switchover', null, {
      params: { targetNode },
    })
  },

  async failover(targetNode: string): Promise<void> {
    await api.post('/correction/failover', null, {
      params: { targetNode },
    })
  },

  async restartNode(nodeName: string): Promise<void> {
    await api.post(`/correction/restart/${nodeName}`)
  },

  async togglePause(isPaused: boolean): Promise<void> {
    await api.patch('/correction/pause', null, {
      params: { isPaused },
    })
  },

  async getEvents(
    filter: EventFilter,
  ): Promise<{ content: MonitoringEvent[]; totalElements: number }> {
    const { data } = await api.get<{ content: MonitoringEvent[]; totalElements: number }>(
      '/monitoring/events',
      { params: filter },
    )
    return data
  },

  async getEamHealth(): Promise<{ status: 'UP' | 'DOWN' }> {
    const { data } = await api.get<{ status: 'UP' | 'DOWN' }>('/monitoring/health/eam')
    return data
  },
}
