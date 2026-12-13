<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { userService } from '@/services/userService'
import type {
  User,
  RequestView,
  WorkOrderView,
  AssetView,
  RequestStatus,
  WorkOrderStatus,
  AssetStatus,
} from '@/services/models.ts'
import { requestService } from '@/services/requestService'
import { workOrderService } from '@/services/workOrderService'
import { assetService } from '@/services/assetService'

import IconEdit from '@/assets/icons/edit.svg?component'
import IconKey from '@/assets/icons/edit.svg?component'
import IconTrash from '@/assets/icons/edit.svg?component'
import IconLock from '@/assets/icons/edit.svg?component'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const actionLoading = ref(false)

const currentUserRole = computed(() => authStore.user?.role || 'REQUESTER')
const currentUserId = computed(() => authStore.user?.id)

const profile = ref<User | null>(null)
const loading = ref(true)
const error = ref<string | null>(null)
const showPasswordModal = ref(false)
const passwordForm = ref({ currentPassword: '', newPassword: '' })
const passwordError = ref<string | null>(null)

const loadingTab = ref(false)

const reqSearch = ref('')
const reqStatus = ref<RequestStatus | 'ALL'>('ALL')
const userRequests = ref<RequestView[]>([])
const reqPage = ref(1)
const totalReqPages = ref(1)

const woSearch = ref('')
const woStatus = ref<WorkOrderStatus | 'ALL'>('ALL')
const userWorkOrders = ref<WorkOrderView[]>([])
const woPage = ref(1)
const totalWoPages = ref(1)

const assetSearch = ref('')
const assetStatus = ref<AssetStatus | 'ALL'>('ALL')
const userAssets = ref<AssetView[]>([])
const assetPage = ref(1)
const totalAssetPages = ref(1)

let searchTimeout: ReturnType<typeof setTimeout>
function debounceLoad() {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    if (activeTab.value === 'requests') reqPage.value = 1
    if (activeTab.value === 'workOrders') woPage.value = 1
    if (activeTab.value === 'assets') assetPage.value = 1
    loadTabData()
  }, 300)
}

watch([reqSearch, woSearch, assetSearch], () => debounceLoad())
watch([reqStatus, woStatus, assetStatus], () => {
  if (activeTab.value === 'requests') reqPage.value = 1
  if (activeTab.value === 'workOrders') woPage.value = 1
  if (activeTab.value === 'assets') assetPage.value = 1
  loadTabData()
})

const targetUserId = computed(() => {
  const id = route.params.id
  return id ? Number(id) : currentUserId.value
})

const isOwnProfile = computed(() => {
  const targetId = Number(targetUserId.value)
  const currentId = Number(currentUserId.value)
  if (isNaN(targetId) || isNaN(currentId)) return false
  return targetId === currentId
})

const canView = computed(() => {
  if (isOwnProfile.value) return true
  return ['ADMIN', 'MASTER'].includes(currentUserRole.value)
})

async function loadProfile() {
  if (!canView.value) {
    loading.value = false
    return
  }

  loading.value = true
  error.value = null
  try {
    profile.value = await userService.getUserById(targetUserId.value || 0)
  } catch {
    error.value = 'Пользователь не найден'
  } finally {
    loading.value = false
  }
}

async function loadTabData() {
  if (!profile.value) return
  loadingTab.value = true
  try {
    if (activeTab.value === 'requests') {
      const res = await requestService.getRequests({
        search: reqSearch.value,
        status: reqStatus.value,
        priority: 'ALL',
        authorId: profile.value.id,
        page: reqPage.value,
        size: 5,
      })
      userRequests.value = res.content
      totalReqPages.value = Math.ceil(res.totalElements / 5)
    } else if (activeTab.value === 'workOrders') {
      let res
      const filter = {
        search: woSearch.value,
        status: woStatus.value,
        page: woPage.value,
        size: 5,
      }

      if (profile.value.role === 'TECHNICIAN') {
        res = await workOrderService.getWorkOrders({ ...filter, technicianId: profile.value.id })
      } else {
        res = await workOrderService.getWorkOrders({ ...filter, masterId: profile.value.id })
      }
      userWorkOrders.value = res.content
      totalWoPages.value = Math.ceil(res.totalElements / 5)
    } else if (activeTab.value === 'assets') {
      const res = await assetService.getAssets({
        search: assetSearch.value,
        status: assetStatus.value,
        responsibleUserId: profile.value.id,
        page: assetPage.value,
        size: 5,
      })
      userAssets.value = res.content
      totalAssetPages.value = Math.ceil(res.totalElements / 5)
    }
  } catch (e) {
    console.error('Ошибка загрузки данных вкладки', e)
  } finally {
    loadingTab.value = false
  }
}

onMounted(async () => {
  await loadProfile()
  if (canView.value) {
    loadTabData()
  }
})

function formatFullName(user: User): string {
  return [user.lastName, user.firstName, user.middleName].filter(Boolean).join(' ')
}

function formatDate(dateStr: string): string {
  return new Date(dateStr).toLocaleDateString('ru-RU')
}

function roleLabel(role: string): string {
  const map: Record<string, string> = {
    ADMIN: 'Администратор',
    MASTER: 'Мастер',
    TECHNICIAN: 'Механик',
    REQUESTER: 'Заявитель',
  }
  return map[role] ?? role
}

function statusLabel(status: string): string {
  return status === 'ACTIVE' ? 'Активен' : 'Заблокирован'
}

function openPasswordModal() {
  passwordForm.value = { currentPassword: '', newPassword: '' }
  passwordError.value = null
  showPasswordModal.value = true
}

async function handleChangePassword() {
  passwordError.value = null
  if (!passwordForm.value.newPassword) {
    passwordError.value = 'Заполните поле'
    return
  }

  if (passwordForm.value.newPassword.length < 8) {
    passwordError.value = 'Пароль должен состоять минимум из 8 символов'
    return
  }

  actionLoading.value = true
  try {
    await userService.adminChangePassword(profile.value?.id || -1, passwordForm.value)
    alert('Пароль успешно изменен')
    showPasswordModal.value = false
  } catch {
    passwordError.value = 'Ошибка при смене пароля'
  } finally {
    actionLoading.value = false
  }
}

async function toggleBlock() {
  if (!profile.value) return
  const isBlocked = profile.value.status === 'BLOCKED'
  const action = isBlocked ? 'разблокировать' : 'заблокировать'

  if (!confirm(`Вы уверены, что хотите ${action} пользователя?`)) return

  actionLoading.value = true
  try {
    const newStatus = isBlocked ? 'ACTIVE' : 'BLOCKED'
    if (newStatus == 'BLOCKED') {
      await userService.blockUser(profile.value?.id || -1)
    } else {
      await userService.unblockUser(profile.value?.id || -1)
    }
    profile.value.status = newStatus
  } catch {
    alert('Ошибка при изменении статуса')
  } finally {
    actionLoading.value = false
  }
}

async function deleteUser() {
  if (!profile.value) return
  if (
    !confirm(
      `Вы уверены, что хотите УДАЛИТЬ пользователя ${profile.value.username}? Это действие нельзя отменить.`,
    )
  )
    return

  actionLoading.value = true
  try {
    await userService.deleteUser(profile.value?.id || -1)
    router.push('/admin/users')
  } catch {
    alert('Ошибка при удалении пользователя')
  } finally {
    actionLoading.value = false
  }
}

const canManage = computed(() => {
  return currentUserRole.value === 'ADMIN' && !isOwnProfile.value
})

const activeTab = ref<'requests' | 'workOrders' | 'assets'>('requests')

const userActivity = ref([
  { id: 1, message: 'Создал заявку на ремонт станка', timestamp: new Date().toISOString() },
  { id: 2, message: 'Изменил пароль', timestamp: new Date(Date.now() - 86400000).toISOString() },
])

watch(activeTab, () => {
  loadTabData()
})

function changeReqPage(offset: number) {
  reqPage.value += offset
  loadTabData()
}
function changeWoPage(offset: number) {
  woPage.value += offset
  loadTabData()
}
function changeAssetPage(offset: number) {
  assetPage.value += offset
  loadTabData()
}

function requestStatusLabel(status: string): string {
  const map: Record<string, string> = {
    NEW: 'Новая',
    ACCEPTED: 'Принята',
    IN_PROGRESS: 'В работе',
    CLOSED: 'Закрыта',
    REJECTED: 'Отклонена',
    CANCELLED: 'Отменена',
  }
  return map[status] || status
}

function workOrderStatusLabel(status: string): string {
  const map: Record<string, string> = {
    DRAFT: 'Черновик',
    ASSIGNED: 'Назначен',
    IN_PROGRESS: 'В работе',
    COMPLETED: 'Выполнен',
    CLOSED: 'Закрыт',
    CANCELLED: 'Отменён',
  }
  return map[status] || status
}

function assetStatusLabel(status: string): string {
  const map: Record<string, string> = {
    ACTIVE: 'В работе',
    UNDER_REPAIR: 'На ремонте',
    INACTIVE: 'Неактивен',
    DECOMMISSIONED: 'Списано',
  }
  return map[status] || status
}
</script>

<template>
  <div class="profile">
    <div v-if="!canView" class="no-access">У вас нет доступа к просмотру этого профиля.</div>

    <div v-else-if="loading" class="profile__loading">Загрузка профиля...</div>

    <div v-else-if="error" class="profile__error">
      {{ error }}
    </div>

    <template v-else-if="profile">
      <div class="profile__header">
        <div class="profile__avatar">
          {{ profile.lastName.charAt(0).toUpperCase() }}
        </div>
        <div class="profile__title-block">
          <h1 class="profile__name">{{ formatFullName(profile) }}</h1>
          <div class="profile__meta">
            <span class="badge" :class="`badge--role-${profile.role.toLowerCase()}`">
              {{ roleLabel(profile.role) }}
            </span>
            <span
              class="badge"
              :class="
                profile.status === 'ACTIVE' ? 'badge--status-active' : 'badge--status-blocked'
              "
            >
              {{ statusLabel(profile.status) }}
            </span>
          </div>
        </div>
        <div class="profile__actions">
          <router-link v-if="isOwnProfile" to="/settings" class="btn btn--primary">
            <IconEdit class="btn-icon" /> Редактировать
          </router-link>

          <template v-if="canManage && !isOwnProfile">
            <button class="btn btn--outline" @click="openPasswordModal">
              <IconKey class="btn-icon" /> Сменить пароль
            </button>
            <button
              class="btn"
              :class="profile.status === 'ACTIVE' ? 'btn--warning-outline' : 'btn--success-outline'"
              @click="toggleBlock"
            >
              <IconLock class="btn-icon" />
              {{ profile.status === 'ACTIVE' ? 'Заблокировать' : 'Разблокировать' }}
            </button>
            <button class="btn btn--danger-outline" @click="deleteUser">
              <IconTrash class="btn-icon" /> Удалить
            </button>
          </template>
        </div>
      </div>

      <div class="profile__layout">
        <div class="panel">
          <div class="panel__header">
            <h2 class="panel__title">Основная информация</h2>
          </div>
          <div class="panel__body">
            <div class="info-row">
              <span class="info-label">Логин</span>
              <span class="info-value">{{ profile.username }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">Email</span>
              <span class="info-value">{{ profile.email }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">Телефон</span>
              <span class="info-value">{{ profile.phone || '—' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">Роль</span>
              <span class="info-value">{{ roleLabel(profile.role) }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">Дата регистрации</span>
              <span class="info-value">{{ formatDate(profile.createdAt) }}</span>
            </div>
          </div>
        </div>
        <div class="panel">
          <div class="panel__header">
            <h2 class="panel__title">Последние действия</h2>
          </div>
          <div class="panel__body activity-feed">
            <div v-for="event in userActivity" :key="event.id" class="activity-item">
              <div class="activity-dot"></div>
              <div class="activity-content">
                <div class="activity-text">{{ event.message }}</div>
                <div class="activity-time">{{ formatDate(event.timestamp) }}</div>
              </div>
            </div>
            <div v-if="userActivity.length === 0" class="text-muted">Нет недавних действий</div>
          </div>
        </div>
      </div>
      <div class="profile__tabs-section">
        <div class="tabs-header">
          <button
            class="tab-btn"
            :class="{ 'tab-btn--active': activeTab === 'requests' }"
            @click="activeTab = 'requests'"
          >
            Заявки
          </button>
          <button
            v-if="profile.role !== 'REQUESTER'"
            class="tab-btn"
            :class="{ 'tab-btn--active': activeTab === 'workOrders' }"
            @click="activeTab = 'workOrders'"
          >
            Наряды
          </button>
          <button
            class="tab-btn"
            :class="{ 'tab-btn--active': activeTab === 'assets' }"
            @click="activeTab = 'assets'"
          >
            Ответственное оборудование
          </button>
        </div>

        <div class="tab-content">
          <div v-if="activeTab === 'requests'">
            <div class="tab-filters">
              <input
                v-model="reqSearch"
                type="text"
                class="filter-input"
                placeholder="Поиск по описанию или оборудованию..."
              />
              <select v-model="reqStatus" class="filter-select">
                <option value="ALL">Все статусы</option>
                <option value="NEW">Новая</option>
                <option value="ACCEPTED">Принята</option>
                <option value="IN_PROGRESS">В работе</option>
                <option value="CLOSED">Закрыта</option>
                <option value="REJECTED">Отклонена</option>
                <option value="CANCELLED">Отменена</option>
              </select>
            </div>
            <div v-if="loadingTab" class="text-center">Загрузка заявок...</div>
            <template v-else>
              <table v-if="userRequests.length > 0" class="mini-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Оборудование</th>
                    <th>Описание</th>
                    <th>Статус</th>
                    <th>Дата</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="req in userRequests"
                    :key="req.id"
                    class="table-row table-row--clickable"
                    @click="router.push(`/requests/${req.id}`)"
                  >
                    <td class="table-cell--mono">#{{ req.id }}</td>
                    <td>{{ req.asset.name }}</td>
                    <td class="table-cell--desc">{{ req.description }}</td>
                    <td>
                      <span class="badge" :class="`badge--status-${req.status.toLowerCase()}`">
                        {{ requestStatusLabel(req.status) }}
                      </span>
                    </td>
                    <td class="text-muted">{{ formatDate(req.createdAt) }}</td>
                  </tr>
                </tbody>
              </table>
              <div v-else class="text-muted">Заявок не найдено</div>

              <div v-if="totalReqPages > 1" class="mini-pagination">
                <button
                  class="btn btn--sm btn--outline"
                  :disabled="reqPage === 1"
                  @click="changeReqPage(-1)"
                >
                  ← Назад
                </button>
                <span class="text-muted">{{ reqPage }} из {{ totalReqPages }}</span>
                <button
                  class="btn btn--sm btn--outline"
                  :disabled="reqPage === totalReqPages"
                  @click="changeReqPage(1)"
                >
                  Вперёд →
                </button>
              </div>
            </template>
          </div>

          <div v-if="activeTab === 'workOrders'">
            <div class="tab-filters">
              <input
                v-model="woSearch"
                type="text"
                class="filter-input"
                placeholder="Поиск по оборудованию..."
              />
              <select v-model="woStatus" class="filter-select">
                <option value="ALL">Все статусы</option>
                <option value="DRAFT">Черновик</option>
                <option value="ASSIGNED">Назначен</option>
                <option value="IN_PROGRESS">В работе</option>
                <option value="COMPLETED">Выполнен</option>
                <option value="CLOSED">Закрыт</option>
                <option value="CANCELLED">Отменён</option>
              </select>
            </div>
            <div v-if="loadingTab" class="text-center">Загрузка нарядов...</div>
            <template v-else>
              <table v-if="userWorkOrders.length > 0" class="mini-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Оборудование</th>
                    <th>Роль</th>
                    <th>Статус</th>
                    <th>Дата</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="wo in userWorkOrders"
                    :key="wo.id"
                    class="table-row table-row--clickable"
                    @click="router.push(`/work-orders/${wo.id}`)"
                  >
                    <td class="table-cell--mono">#{{ wo.id }}</td>
                    <td>{{ wo.asset.name }}</td>
                    <td>{{ wo.masterId === profile?.id ? 'Мастер' : 'Исполнитель' }}</td>
                    <td>
                      <span class="badge" :class="`badge--status-${wo.status.toLowerCase()}`">
                        {{ workOrderStatusLabel(wo.status) }}
                      </span>
                    </td>
                    <td class="text-muted">{{ formatDate(wo.createdAt) }}</td>
                  </tr>
                </tbody>
              </table>
              <div v-else class="text-muted">Нарядов не найдено</div>

              <div v-if="totalWoPages > 1" class="mini-pagination">
                <button
                  class="btn btn--sm btn--outline"
                  :disabled="woPage === 1"
                  @click="changeWoPage(-1)"
                >
                  ← Назад
                </button>
                <span class="text-muted">{{ woPage }} из {{ totalWoPages }}</span>
                <button
                  class="btn btn--sm btn--outline"
                  :disabled="woPage === totalWoPages"
                  @click="changeWoPage(1)"
                >
                  Вперёд →
                </button>
              </div>
            </template>
          </div>

          <div v-if="activeTab === 'assets'">
            <div class="tab-filters">
              <input
                v-model="assetSearch"
                type="text"
                class="filter-input"
                placeholder="Поиск по названию или инв. номеру..."
              />
              <select v-model="assetStatus" class="filter-select">
                <option value="ALL">Все статусы</option>
                <option value="ACTIVE">В работе</option>
                <option value="UNDER_REPAIR">На ремонте</option>
                <option value="INACTIVE">Неактивен</option>
                <option value="DECOMMISSIONED">Списано</option>
              </select>
            </div>
            <div v-if="loadingTab" class="text-center">Загрузка активов...</div>
            <template v-else>
              <table v-if="userAssets.length > 0" class="mini-table">
                <thead>
                  <tr>
                    <th>Инв. №</th>
                    <th>Наименование</th>
                    <th>Тип</th>
                    <th>Статус</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="asset in userAssets"
                    :key="asset.id"
                    class="table-row table-row--clickable"
                    @click="router.push(`/assets/${asset.id}`)"
                  >
                    <td class="table-cell--mono">{{ asset.inventoryNumber }}</td>
                    <td class="table-cell--bold">{{ asset.name }}</td>
                    <td>{{ asset.assetType.name }}</td>
                    <td>
                      <span class="badge" :class="`badge--${asset.status.toLowerCase()}`">
                        {{ assetStatusLabel(asset.status) }}
                      </span>
                    </td>
                  </tr>
                </tbody>
              </table>
              <div v-else class="text-muted">Активов не найдено</div>

              <div v-if="totalAssetPages > 1" class="mini-pagination">
                <button
                  class="btn btn--sm btn--outline"
                  :disabled="assetPage === 1"
                  @click="changeAssetPage(-1)"
                >
                  ← Назад
                </button>
                <span class="text-muted">{{ assetPage }} из {{ totalAssetPages }}</span>
                <button
                  class="btn btn--sm btn--outline"
                  :disabled="assetPage === totalAssetPages"
                  @click="changeAssetPage(1)"
                >
                  Вперёд →
                </button>
              </div>
            </template>
          </div>
        </div>
      </div>
    </template>
  </div>
  <div v-if="showPasswordModal" class="modal-overlay" @click.self="showPasswordModal = false">
    <div class="modal-content" style="max-width: 400px">
      <div class="modal-header">
        <h2 class="modal-title">Смена пароля</h2>
        <button class="modal-close" @click="showPasswordModal = false">×</button>
      </div>
      <div class="modal-body">
        <p style="margin-bottom: 16px; color: #64748b">
          Смена пароля для пользователя <strong>{{ profile?.username }}</strong>
        </p>
        <div class="form__field">
          <label class="form__label">Новый пароль</label>
          <input
            v-model="passwordForm.newPassword"
            type="password"
            class="form__input"
            placeholder="••••••••"
          />
        </div>
        <div v-if="passwordError" class="form__error" style="margin-top: 12px">
          {{ passwordError }}
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn--outline" @click="showPasswordModal = false">Отмена</button>
        <button class="btn btn--primary" :disabled="actionLoading" @click="handleChangePassword">
          {{ actionLoading ? 'Сохранение...' : 'Сменить пароль' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.profile {
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
}

.no-access,
.profile__error {
  padding: 40px;
  text-align: center;
  color: #ef4444;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 12px;
  font-size: 16px;
}

.profile__loading {
  padding: 40px;
  text-align: center;
  color: #94a3b8;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  font-size: 16px;
}

.profile__header {
  display: flex;
  align-items: center;
  gap: 20px;
  background: #fff;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.profile__avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: #3b82f6;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 600;
  flex-shrink: 0;
}

.profile__title-block {
  flex: 1;
}

.profile__name {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px;
}

.profile__meta {
  display: flex;
  gap: 8px;
}

.profile__actions {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.profile__layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  align-items: stretch;
}

@media (max-width: 1024px) {
  .profile__layout {
    grid-template-columns: 1fr;
  }
}

.panel {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.panel__header {
  padding: 16px 20px;
  border-bottom: 1px solid #e2e8f0;
}

.panel__title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.panel__body {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 12px;
}

.info-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.info-label {
  font-size: 14px;
  color: #64748b;
}

.info-value {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.activity-feed {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 300px;
  overflow-y: auto;
}

.activity-item {
  display: flex;
  gap: 12px;
  position: relative;
}

.activity-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #3b82f6;
  margin-top: 4px;
  flex-shrink: 0;
}

.activity-text {
  font-size: 14px;
  color: #1e293b;
}

.activity-time {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
}

.profile__tabs-section {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.tabs-header {
  display: flex;
  border-bottom: 1px solid #e2e8f0;
  background: #f8fafc;
}

.tab-btn {
  padding: 16px 24px;
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
  transition: all 0.15s ease;
}

.tab-btn:hover {
  color: #1e293b;
}

.tab-btn--active {
  color: #3b82f6;
  border-bottom-color: #3b82f6;
  background: #fff;
}

.tab-content {
  padding: 20px;
}

.mini-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.mini-table th {
  text-align: left;
  padding: 10px 12px;
  background: #f8fafc;
  color: #64748b;
  font-weight: 500;
  font-size: 12px;
  text-transform: uppercase;
}

.mini-table td {
  padding: 12px;
  border-bottom: 1px solid #f1f5f9;
}

.mini-table tbody tr:last-child td {
  border-bottom: none;
}

.table-cell--desc {
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.table-cell--mono {
  font-family: monospace;
  color: #64748b;
}

.table-cell--bold {
  font-weight: 500;
}

.mini-pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}

.text-center {
  text-align: center;
  padding: 20px;
  color: #94a3b8;
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.15s ease;
  font-family: inherit;
  text-decoration: none;
  white-space: nowrap;
}

.btn--primary {
  background: #3b82f6;
  color: #fff;
}

.btn--primary:hover {
  background: #2563eb;
}

.btn--outline {
  background: #fff;
  color: #334155;
  border-color: #cbd5e1;
}

.btn--outline:hover {
  background: #f8fafc;
  border-color: #94a3b8;
}

.btn--danger-outline {
  background: #fff;
  color: #ef4444;
  border-color: #fecaca;
}

.btn--danger-outline:hover {
  background: #fef2f2;
  border-color: #ef4444;
}

.btn--warning-outline {
  background: #fff;
  color: #d97706;
  border-color: #fde68a;
}

.btn--warning-outline:hover {
  background: #fffbeb;
  border-color: #f59e0b;
}

.btn--success-outline {
  background: #fff;
  color: #059669;
  border-color: #a7f3d0;
}

.btn--success-outline:hover {
  background: #ecfdf5;
  border-color: #10b981;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.badge {
  display: inline-block;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.badge--role-admin {
  background: #fee2e2;
  color: #991b1b;
}

.badge--role-master {
  background: #dbeafe;
  color: #1e40af;
}

.badge--role-technician {
  background: #fef3c7;
  color: #92400e;
}

.badge--role-requester {
  background: #f1f5f9;
  color: #64748b;
}

.badge--status-active {
  background: #d1fae5;
  color: #065f46;
}

.badge--status-blocked {
  background: #f1f5f9;
  color: #64748b;
  text-decoration: line-through;
}

.badge--status-new {
  background: #dbeafe;
  color: #1e40af;
}

.badge--status-accepted {
  background: #e0e7ff;
  color: #3730a3;
}

.badge--status-in_progress {
  background: #fef3c7;
  color: #92400e;
}

.badge--status-closed {
  background: #d1fae5;
  color: #065f46;
}

.badge--status-rejected {
  background: #fee2e2;
  color: #991b1b;
}

.badge--status-cancelled {
  background: #f1f5f9;
  color: #64748b;
}

.badge--status-draft {
  background: #f1f5f9;
  color: #64748b;
}

.badge--status-assigned {
  background: #dbeafe;
  color: #1e40af;
}

.badge--status-completed {
  background: #e0e7ff;
  color: #3730a3;
}

.badge--active {
  background: #d1fae5;
  color: #065f46;
}

.badge--under_repair {
  background: #fef3c7;
  color: #92400e;
}

.badge--inactive {
  background: #f1f5f9;
  color: #64748b;
}

.badge--decommissioned {
  background: #fee2e2;
  color: #991b1b;
}

.form__field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form__label {
  font-size: 14px;
  font-weight: 500;
  color: #334155;
}

.form__input {
  padding: 10px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  color: #1e293b;
  background: #fff;
  width: 100%;
}

.form__input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
}

.form__error {
  color: #ef4444;
  font-size: 13px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(15, 23, 42, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: #fff;
  border-radius: 12px;
  width: 100%;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
}

.modal-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #64748b;
  cursor: pointer;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  padding: 16px 20px;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  background: #f8fafc;
  border-radius: 0 0 12px 12px;
}

.table-row--clickable {
  cursor: pointer;
}

.table-row:hover {
  background: #f8fafc;
}

.tab-filters {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.filter-input {
  flex: 1;
  min-width: 200px;
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 14px;
  color: #1e293b;
  font-family: inherit;
  transition: border-color 0.15s ease;
}

.filter-select {
  width: 180px;
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 14px;
  color: #1e293b;
  font-family: inherit;
  background: #fff;
  transition: border-color 0.15s ease;
}

.filter-input:focus,
.filter-select:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
}
</style>
