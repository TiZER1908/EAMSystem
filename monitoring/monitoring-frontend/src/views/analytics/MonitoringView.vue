<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { monitoringService } from '@/services/monitoringService'
import type { MonitoringData, MonitoringEvent } from '@/services/models.ts'

import IconRefresh from '@/assets/icons/monitoring.svg?component'
import IconAlert from '@/assets/icons/alert.svg?component'
import IconX from '@/assets/icons/x.svg?component'
import IconPlay from '@/assets/icons/play.svg?component'

const authStore = useAuthStore()
const role = computed(() => authStore.user?.role)
const canCorrect = computed(() => role.value === 'ADMIN')
const showEventsModal = ref(false)
const events = ref<MonitoringEvent[]>([])
const totalEvents = ref(0)
const eventPage = ref(1)
const eventSearch = ref('')
const eventTypeFilter = ref('ALL')
const eventsLoading = ref(false)
const totalEventPages = computed(() => Math.ceil(totalEvents.value / 10))

async function loadEvents() {
  eventsLoading.value = true
  try {
    const result = await monitoringService.getEvents({
      search: eventSearch.value,
      type: eventTypeFilter.value,
      page: eventPage.value,
      size: 10,
    })
    events.value = result.content
    totalEvents.value = result.totalElements
  } finally {
    eventsLoading.value = false
  }
}

function openEventsModal() {
  eventPage.value = 1
  eventSearch.value = ''
  eventTypeFilter.value = 'ALL'
  showEventsModal.value = true
  loadEvents()
}

watch([eventSearch, eventTypeFilter], () => {
  eventPage.value = 1
  loadEvents()
})

watch(eventPage, () => {
  loadEvents()
})

const data = ref<MonitoringData | null>(null)
const loading = ref(false)

async function loadData() {
  loading.value = true
  try {
    data.value = await monitoringService.getMonitoringData()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})

function formatDate(dateStr: string): string {
  return new Date(dateStr).toLocaleString('ru-RU', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatUptime(seconds: number): string {
  const d = Math.floor(seconds / 86400)
  const h = Math.floor((seconds % 86400) / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  return `${d}д ${h}ч ${m}м`
}

function eventClass(type: MonitoringEvent['type']): string {
  if (type === 'CRITICAL') return 'event--critical'
  if (type === 'WARNING') return 'event--warning'
  return 'event--info'
}

const heapPercentage = computed(() => {
  if (!data.value) return 0
  return Math.round((data.value.resources.jvmHeapUsedMb / data.value.resources.jvmHeapMaxMb) * 100)
})

const hikariPercentage = computed(() => {
  if (!data.value) return 0
  return Math.round(
    (data.value.resources.hikariActiveConnections / data.value.resources.hikariMaxConnections) *
      100,
  )
})

async function switchover(targetNodeName: string) {
  if (!confirm(`Вы уверены, что хотите сделать узел "${targetNodeName}" новым лидером?`)) return

  try {
    await monitoringService.switchoverLeader(targetNodeName)
    alert('Команда на переключение отправлена. Обновите данные через 5 секунд.')
    setTimeout(loadData, 5000)
  } catch {
    alert('Ошибка при переключении лидера')
  }
}

async function restartNode(nodeName: string) {
  if (!confirm(`Перезапустить узел ${nodeName}?`)) return

  try {
    await monitoringService.restartNode(nodeName)
    alert('Команда на перезапуск отправлена.')
    setTimeout(loadData, 5000)
  } catch {
    alert('Ошибка при перезапуске узла')
  }
}

async function togglePause(pauseState: boolean) {
  const actionName = pauseState ? 'приостановить' : 'возобновить'

  if (!confirm(`Вы уверены, что хотите ${actionName} автоматическое переключение (failover)?`)) {
    return
  }

  try {
    await monitoringService.togglePause(pauseState)
    alert(`Режим failover успешно ${pauseState ? 'приостановлен' : 'возобновлен'}`)
    await loadData()
  } catch {
    alert('Ошибка при изменении режима Patroni')
  }
}
</script>

<template>
  <div class="monitoring">
    <div>
      <div class="monitoring__header">
        <div>
          <h1 class="monitoring__title">Мониторинг и коррекция</h1>
          <p class="monitoring__subtitle">Состояние приложения и кластера БД</p>
        </div>
        <div class="header-actions">
          <button class="btn btn--outline" @click="openEventsModal">Лента событий</button>

          <button class="btn btn--outline" :disabled="loading" @click="loadData">
            <IconRefresh class="btn-icon" :class="{ spin: loading }" />
            Обновить
          </button>
        </div>
      </div>

      <div v-if="loading && !data" class="monitoring__loading">Загрузка данных...</div>

      <template v-else-if="data">
        <div class="monitoring__section">
          <h2 class="monitoring__section-title">Приложение</h2>
          <div class="monitoring__grid">
            <div
              class="status-card"
              :class="data.app.health === 'DOWN' ? 'status-card--danger' : ''"
            >
              <div class="status-card__label">Состояние Backend</div>
              <div class="status-card__value">{{ data.app.health }}</div>
              <div class="status-card__hint">Версия: {{ data.app.version }}</div>
            </div>

            <div class="status-card">
              <div class="status-card__label">Время работы (Uptime)</div>
              <div class="status-card__value">{{ formatUptime(data.app.uptimeSeconds) }}</div>
              <div class="status-card__hint">Без перезагрузок</div>
            </div>

            <div class="status-card">
              <div class="status-card__label">Запросов в секунду</div>
              <div class="status-card__value">{{ data.app.httpRequestsPerSecond }}</div>
              <div class="status-card__hint">RPS (HTTP)</div>
            </div>

            <div
              class="status-card"
              :class="{ 'status-card--warning': data.app.httpAvgResponseTimeMs > 500 }"
            >
              <div class="status-card__label">Среднее время ответа</div>
              <div class="status-card__value">{{ data.app.httpAvgResponseTimeMs }} мс</div>
              <div class="status-card__hint">Норма &lt; 500 мс</div>
            </div>

            <div
              class="status-card"
              :class="{ 'status-card--danger': data.app.errorRatePercentage > 5 }"
            >
              <div class="status-card__label">Ошибки (Error Rate)</div>
              <div class="status-card__value">{{ data.app.errorRatePercentage }}%</div>
              <div class="status-card__hint">Ответы 4xx и 5xx</div>
            </div>
          </div>
        </div>

        <div class="monitoring__section">
          <h2 class="monitoring__section-title">Ресурсы</h2>
          <div class="monitoring__grid">
            <div class="status-card" :class="{ 'status-card--warning': heapPercentage > 80 }">
              <div class="status-card__label">JVM Heap Memory</div>
              <div class="status-card__value">
                {{ data.resources.jvmHeapUsedMb }} / {{ data.resources.jvmHeapMaxMb }} МБ
              </div>
              <div class="progress-bar">
                <div class="progress-bar__fill" :style="{ width: heapPercentage + '%' }"></div>
              </div>
              <div class="status-card__hint">Использовано {{ heapPercentage }}%</div>
            </div>

            <div class="status-card">
              <div class="status-card__label">Загрузка CPU</div>
              <div class="status-card__value">{{ data.resources.cpuUsagePercentage }}%</div>
              <div class="status-card__hint">Загрузка процессора JVM</div>
            </div>

            <div
              class="status-card"
              :class="{ 'status-card--warning': data.resources.hikariPendingConnections > 0 }"
            >
              <div class="status-card__label">Соединения с БД (Hikari)</div>
              <div class="status-card__value">
                {{ data.resources.hikariActiveConnections }} /
                {{ data.resources.hikariMaxConnections }}
              </div>
              <div class="progress-bar">
                <div class="progress-bar__fill" :style="{ width: hikariPercentage + '%' }"></div>
              </div>
              <div class="status-card__hint" v-if="data.resources.hikariPendingConnections > 0">
                Ожидают: {{ data.resources.hikariPendingConnections }}
              </div>
              <div class="status-card__hint" v-else>Нет очереди</div>
            </div>
          </div>
        </div>

        <div class="monitoring__section">
          <h2 class="monitoring__section-title">Кластер БД</h2>
          <div class="monitoring__grid">
            <div class="status-card">
              <div class="status-card__label">Текущий лидер</div>
              <div class="status-card__value status-card__value--primary">
                {{ data.cluster.leader }}
              </div>
              <div class="status-card__hint">Принимает запросы на запись</div>
            </div>

            <div class="status-card">
              <div class="status-card__label">Доступные реплики</div>
              <div class="status-card__value">{{ data.cluster.replicasCount }} из 2</div>
              <div class="status-card__hint">Принимают запросы на чтение</div>
            </div>

            <div
              class="status-card"
              :class="{ 'status-card--warning': data.cluster.maxReplicationLagMb > 10 }"
            >
              <div class="status-card__label">Макс. лаг репликации</div>
              <div class="status-card__value">{{ data.cluster.maxReplicationLagMb }} МБ</div>
              <div class="status-card__hint">Отставание данных на репликах</div>
            </div>

            <div
              class="status-card"
              :class="data.cluster.haproxyStatus === 'DOWN' ? 'status-card--danger' : ''"
            >
              <div class="status-card__label">HAProxy</div>
              <div class="status-card__value">{{ data.cluster.haproxyStatus }}</div>
              <div class="status-card__hint">Балансировщик нагрузки</div>
            </div>

            <div
              class="status-card status-card--relative"
              :class="data.cluster.isPaused ? 'status-card--warning' : 'status-card--success'"
            >
              <div class="status-card__action">
                <button
                  v-if="data.cluster.isPaused && canCorrect"
                  class="btn-icon-only btn-icon-only--success"
                  @click="togglePause(false)"
                  title="Включить автоматический Failover"
                >
                  <IconPlay class="icon-sm" />
                </button>
                <button
                  v-if="!data.cluster.isPaused && canCorrect"
                  class="btn-icon-only btn-icon-only--warning"
                  @click="togglePause(true)"
                  title="Приостановить автоматический Failover"
                >
                  <IconX class="icon-sm" />
                </button>
              </div>

              <div class="status-card__label">Failover (Авто)</div>

              <div class="status-card__value" style="font-size: 24px">
                {{ data.cluster.isPaused ? 'PAUSED' : 'ACTIVE' }}
              </div>

              <div class="status-card__hint">
                {{ data.cluster.isPaused ? 'На паузе' : 'Следит за узлами' }}
              </div>
            </div>
          </div>
        </div>

        <section class="panel" style="margin-bottom: 20px">
          <div class="panel__header">
            <h2 class="panel__title">Состояние узлов БД</h2>
          </div>
          <div class="table-wrapper">
            <table class="table">
              <thead>
                <tr>
                  <th>Узел</th>
                  <th>Роль</th>
                  <th>Состояние</th>
                  <th>Лаг (МБ)</th>
                  <th>Действия</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="node in data.cluster.nodes" :key="node.name" class="table-row">
                  <td class="table-cell--mono">{{ node.name }}</td>
                  <td>
                    <span
                      class="badge"
                      :class="node.role === 'Leader' ? 'badge--leader' : 'badge--replica'"
                    >
                      {{ node.role }}
                    </span>
                  </td>
                  <td>
                    <span class="node-state" :class="`node-state--${node.state}`">
                      {{ node.state }}
                    </span>
                  </td>
                  <td :class="{ 'text-warning': node.lagMb > 10 }">{{ node.lagMb }}</td>
                  <td>
                    <div class="action-buttons">
                      <button
                        v-if="node.role === 'Replica' && canCorrect"
                        class="btn btn--sm btn--outline"
                        @click="switchover(node.name)"
                      >
                        Сделать лидером
                      </button>
                      <button
                        v-if="canCorrect"
                        class="btn btn--sm btn--danger-outline"
                        @click="restartNode(node.name)"
                      >
                        <IconRefresh class="icon-sm" /> Перезапустить
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <div v-if="showEventsModal" class="modal-overlay" @click.self="showEventsModal = false">
          <div class="modal-content">
            <div class="modal-header">
              <h2 class="modal-title">Лента событий</h2>
              <button class="modal-close" @click="showEventsModal = false">×</button>
            </div>

            <div class="modal-filters">
              <input
                v-model="eventSearch"
                type="text"
                class="form__input"
                placeholder="Поиск по событию..."
              />
              <select v-model="eventTypeFilter" class="form__select">
                <option value="ALL">Все типы</option>
                <option value="INFO">Info</option>
                <option value="WARNING">Warning</option>
                <option value="CRITICAL">Critical</option>
              </select>
            </div>

            <div class="modal-body events-list">
              <div v-if="eventsLoading" class="text-center">Загрузка...</div>
              <template v-else>
                <div
                  v-for="event in events"
                  :key="event.id"
                  class="event"
                  :class="eventClass(event.type)"
                >
                  <div class="event__icon">
                    <IconAlert v-if="event.type !== 'INFO'" class="event__svg" />
                    <div v-else class="event__dot"></div>
                  </div>
                  <div class="event__content">
                    <div class="event__message">{{ event.message }}</div>
                    <div class="event__time">{{ formatDate(event.timestamp) }}</div>
                  </div>
                </div>
                <div v-if="events.length === 0" class="text-muted text-center">
                  Событий не найдено
                </div>
              </template>
            </div>

            <div v-if="totalEventPages > 1" class="modal-footer">
              <button
                class="btn btn--outline btn--sm"
                :disabled="eventPage === 1"
                @click="eventPage--"
              >
                ← Назад
              </button>
              <span class="pagination-info">Страница {{ eventPage }} из {{ totalEventPages }}</span>
              <button
                class="btn btn--outline btn--sm"
                :disabled="eventPage === totalEventPages"
                @click="eventPage++"
              >
                Вперёд →
              </button>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped>
.monitoring {
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
}

.no-access {
  padding: 40px;
  text-align: center;
  color: #ef4444;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 12px;
  font-size: 16px;
}

.monitoring__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.monitoring__title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px;
}

.monitoring__subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.monitoring__loading {
  padding: 40px;
  text-align: center;
  color: #94a3b8;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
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
  transition: background 0.15s ease;
  font-family: inherit;
  background: #fff;
  color: #334155;
  border-color: #e2e8f0;
}

.btn:hover:not(:disabled) {
  background: #f8fafc;
}

.btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.btn--sm {
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.15s ease;
  border: 1px solid transparent;
}

.btn--outline {
  background: #fff;
  color: #3b82f6;
  border-color: #bfdbfe;
}

.btn--outline:hover {
  background: #eff6ff;
  border-color: #3b82f6;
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
  padding: 10px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn--warning-outline:hover {
  background: #fffbeb;
  border-color: #f59e0b;
}

.btn--success-outline {
  background: #fff;
  color: #059669;
  border-color: #a7f3d0;
  padding: 10px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn--success-outline:hover {
  background: #ecfdf5;
  border-color: #10b981;
}

.icon-sm {
  width: 14px;
  height: 14px;
}

.monitoring__section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 12px;
}

.monitoring__section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
  padding-left: 4px;
  border-left: 3px solid #3b82f6;
}

.monitoring__grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.status-card {
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border-left: 4px solid #3b82f6;
}

.status-card--warning {
  border-left-color: #f59e0b;
}

.status-card--danger {
  border-left-color: #ef4444;
  background: #fef2f2;
}

.status-card__label {
  font-size: 13px;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  font-weight: 500;
}

.status-card__value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 8px 0 4px;
}

.status-card__value--primary {
  color: #2563eb;
}

.status-card__hint {
  font-size: 12px;
  color: #94a3b8;
}

.progress-bar {
  height: 6px;
  background: #e2e8f0;
  border-radius: 3px;
  margin: 8px 0;
  overflow: hidden;
}

.progress-bar__fill {
  height: 100%;
  background: #3b82f6;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.panel {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  margin-top: 18px;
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

.table-wrapper {
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.table th {
  text-align: left;
  padding: 12px 20px;
  font-size: 12px;
  font-weight: 600;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  background: #f8fafc;
}

.table td {
  padding: 12px 20px;
  border-bottom: 1px solid #f1f5f9;
  color: #334155;
}

.table tbody tr:last-child td {
  border-bottom: none;
}

.table-row:hover {
  background: #f8fafc;
}

.table-cell--mono {
  font-family: 'Courier New', monospace;
  font-weight: 600;
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.badge--leader {
  background: #dbeafe;
  color: #1e40af;
}

.badge--replica {
  background: #f1f5f9;
  color: #64748b;
}

.node-state {
  font-size: 13px;
  font-weight: 500;
}

.node-state--running,
.node-state--streaming {
  color: #059669;
}

.node-state--stopped {
  color: #dc2626;
}

.text-warning {
  color: #d97706;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

.correction-panel {
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.correction-panel__header {
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e2e8f0;
}

.correction-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.correction-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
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
  max-width: 700px;
  max-height: 85vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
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
  color: #1e293b;
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #64748b;
  cursor: pointer;
  line-height: 1;
  transition: color 0.15s ease;
}

.modal-close:hover {
  color: #ef4444;
}

.modal-filters {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
}

.modal-filters .form__input,
.modal-filters .form__select {
  padding: 9px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 14px;
  color: #1e293b;
  background: #fff;
  font-family: inherit;
  transition: border-color 0.15s ease;
}

.modal-filters .form__input {
  flex: 1;
}

.modal-filters .form__select {
  width: 180px;
}

.modal-filters .form__input:focus,
.modal-filters .form__select:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
}

.modal-body {
  padding: 0 20px;
  overflow-y: auto;
  flex: 1;
}

.events-list .event {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
}

.events-list .event:last-child {
  border-bottom: none;
}

.event__icon {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 2px;
}

.event__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3b82f6;
  margin-top: 6px;
}

.event__svg {
  width: 18px;
  height: 18px;
}

.event--critical .event__svg {
  color: #ef4444;
}

.event--warning .event__svg {
  color: #f59e0b;
}

.event--info .event__dot {
  background: #3b82f6;
}

.event__content {
  flex: 1;
}

.event__message {
  font-size: 14px;
  color: #334155;
  line-height: 1.4;
}

.event__time {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
}

.text-center {
  text-align: center;
  padding: 20px 0;
  color: #64748b;
}

.modal-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
  border-bottom-left-radius: 12px;
  border-bottom-right-radius: 12px;
}

.pagination-info {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

.status-card--relative {
  position: relative;
}

.status-card__action {
  position: absolute;
  top: 16px;
  right: 16px;
}

.btn-icon-only {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  background: #f1f5f9;
  color: #64748b;
}

.btn-icon-only:hover {
  transform: scale(1.05);
}

.btn-icon-only--success {
  background: #d1fae5;
  color: #065f46;
}
.btn-icon-only--success:hover {
  background: #a7f3d0;
}

.btn-icon-only--warning {
  background: #fef3c7;
  color: #92400e;
}
.btn-icon-only--warning:hover {
  background: #fde68a;
}
</style>
