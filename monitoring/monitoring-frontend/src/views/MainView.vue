<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { monitoringService } from '@/services/monitoringService'

import IconSuccess from '@/assets/icons/success.svg?component'
import IconAlert from '@/assets/icons/alert.svg?component'
import IconX from '@/assets/icons/x.svg?component'

const router = useRouter()
const authStore = useAuthStore()

const eamHealth = ref<'UP' | 'DOWN' | 'UNKNOWN'>('UNKNOWN')
const loading = ref(true)

onMounted(async () => {
  loading.value = true
  try {
    const health = await monitoringService.getEamHealth()
    eamHealth.value = health.status
  } catch {
    eamHealth.value = 'DOWN'
  } finally {
    loading.value = false
  }
})

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return 'Доброй ночи'
  if (hour < 12) return 'Доброе утро'
  if (hour < 18) return 'Добрый день'
  return 'Добрый вечер'
})

const today = computed(() =>
  new Date().toLocaleDateString('ru-RU', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }),
)

function goToEam() {
  const eamUrl = import.meta.env.VITE_EAM_URL || 'http://localhost:5173'
  window.location.href = eamUrl
}
</script>

<template>
  <div class="main">
    <div class="main__welcome">
      <h1 class="main__greeting">{{ greeting }}, {{ authStore.user?.fullName }}!</h1>
      <p class="main__date">{{ today }}</p>
    </div>

    <div v-if="loading" class="main__loading">Проверка состояния системы...</div>

    <template v-else>
      <div
        class="card system-status-card"
        :class="`system-status-card--${eamHealth.toLowerCase()}`"
      >
        <div class="system-status-card__icon">
          <IconSuccess v-if="eamHealth === 'UP'" class="icon-lg" />
          <IconAlert v-else-if="eamHealth === 'UNKNOWN'" class="icon-lg" />
          <IconX v-else class="icon-lg" />
        </div>
        <div class="system-status-card__content">
          <h2 class="system-status-card__title">
            {{
              eamHealth === 'UP'
                ? 'Основная система работает штатно'
                : eamHealth === 'DOWN'
                  ? 'Основная система недоступна'
                  : 'Состояние неизвестно'
            }}
          </h2>
          <p class="system-status-card__desc">
            {{
              eamHealth === 'UP'
                ? 'Все сервисы EAM запущены и готовы к работе.'
                : 'Проверьте состояние кластера БД и логи приложения.'
            }}
          </p>
        </div>
        <div class="system-status-card__action">
          <button v-if="eamHealth === 'UP'" class="btn btn--primary" @click="goToEam">
            Перейти в систему →
          </button>
        </div>
      </div>

      <section class="card action-card">
        <div class="action-card__body">
          <div class="action-card__info">
            <h2 class="action-card__title">Панель мониторинга и коррекции</h2>
            <p class="action-card__desc">
              Просмотр состояния узлов PostgreSQL, управление кластером (Switchover, Pause) и лента
              событий.
            </p>
          </div>
          <button class="btn btn--outline" @click="router.push('/monitoring')">
            Открыть мониторинг
          </button>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.main {
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
  max-width: 1000px;
  margin: 0 auto;
}

.main__welcome {
  margin-bottom: 8px;
}

.main__greeting {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px;
}

.main__date {
  font-size: 14px;
  color: #64748b;
  margin: 0;
  text-transform: capitalize;
}

.main__loading {
  padding: 40px;
  text-align: center;
  color: #94a3b8;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

/* Стили для карточки состояния системы */
.system-status-card {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 32px;
  border-left: 6px solid #cbd5e1;
  transition: all 0.2s ease;
}

.system-status-card--up {
  border-left-color: #10b981;
  background: #f0fdf4;
}

.system-status-card--down {
  border-left-color: #ef4444;
  background: #fef2f2;
}

.system-status-card--unknown {
  border-left-color: #f59e0b;
  background: #fffbeb;
}

.system-status-card__icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  flex-shrink: 0;
}

.icon-lg {
  width: 32px;
  height: 32px;
}

.system-status-card--up .icon-lg {
  color: #10b981;
}
.system-status-card--down .icon-lg {
  color: #ef4444;
}
.system-status-card--unknown .icon-lg {
  color: #f59e0b;
}

.system-status-card__content {
  flex: 1;
}

.system-status-card__title {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 8px;
}

.system-status-card--up .system-status-card__title {
  color: #065f46;
}
.system-status-card--down .system-status-card__title {
  color: #991b1b;
}
.system-status-card--unknown .system-status-card__title {
  color: #92400e;
}

.system-status-card__desc {
  font-size: 14px;
  color: #475569;
  margin: 0;
}

/* Кнопки */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.15s ease;
  font-family: inherit;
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

/* Карточка перехода в мониторинг */
.action-card {
  border: 1px solid #e2e8f0;
}

.action-card__body {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  gap: 20px;
}

.action-card__info {
  flex: 1;
}

.action-card__title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 6px;
}

.action-card__desc {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

@media (max-width: 768px) {
  .system-status-card {
    flex-direction: column;
    text-align: center;
    padding: 24px;
  }
  .action-card__body {
    flex-direction: column;
    text-align: center;
  }
}
</style>
