import {
  MOCK_ASSETS,
  MOCK_ASSET_HISTORY,
  MOCK_ASSET_ATTACHMENTS,
  MOCK_ASSET_TYPES,
  MOCK_LOCATIONS,
  MOCK_USERS,
} from './mockData'
import api from './api'
import type { AssetFilter, AssetView, AssetHistoryView, AssetAttachment, Asset } from './models.ts'

export const assetService = {
  async getAssets(filter: AssetFilter): Promise<{ content: AssetView[]; totalElements: number }> {
    const { data } = await api.get<{ content: AssetView[]; totalElements: number }>('/assets', {
      params: filter,
    })
    return data
  },

  async getAssetById(id: number): Promise<AssetView> {
    const { data } = await api.get<AssetView>(`/assets/${id}`)
    return data
  },

  async getAssetHistory(id: number): Promise<AssetHistoryView[]> {
    // const { data } = await api.get<AssetHistoryView[]>(`/assets/${id}/history`)
    // return data

    await new Promise((r) => setTimeout(r, 200))
    const rawHistory = MOCK_ASSET_HISTORY.filter((h) => h.assetId === id)

    return rawHistory.map((item) => {
      const user = MOCK_USERS.find((u) => u.id === item.userId)
      return {
        ...item,
        user: user
          ? {
              id: user.id,
              lastName: user.lastName,
              firstName: user.firstName,
              middleName: user.middleName,
              role: user.role,
            }
          : null,
      }
    })
  },

  async getAssetAttachments(id: number): Promise<AssetAttachment[]> {
    // const { data } = await api.get<AssetAttachment[]>(`/assets/${id}/attachments`)
    // return data

    await new Promise((r) => setTimeout(r, 200))
    return MOCK_ASSET_ATTACHMENTS.filter((att) => att.assetId === id)
  },

  async updateAsset(id: number, payload: Partial<Asset>): Promise<AssetView> {
    const { data } = await api.put<AssetView>(`/assets/${id}`, payload)
    return data
  },

  async createAsset(payload: Partial<Asset>): Promise<Asset> {
    const { data } = await api.post<Asset>('/assets', payload)
    return data
  },
}
