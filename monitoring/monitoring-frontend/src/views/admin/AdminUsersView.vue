<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { userService } from '@/services/userService'
import type { User, UserRole } from '@/services/models.ts'

import IconPlus from '@/assets/icons/users.svg?component'
import { useRouter } from 'vue-router'

const router = useRouter()
const authStore = useAuthStore()
const role = computed(() => authStore.user?.role)
const canView = computed(() => role.value === 'ADMIN')
const showPasswordModal = ref(false)
const passwordForm = ref({ currentPassword: '', newPassword: '' })
const passwordError = ref<string | null>(null)
const actionLoading = ref(false)
const selectUser = ref<User | null>(null)

const users = ref<User[]>([])
const totalElements = ref(0)
const loading = ref(true)

const search = ref('')
const roleFilter = ref<UserRole | 'ALL'>('ALL')
const page = ref(1)
const size = ref(10)

async function loadUsers() {
  loading.value = true
  try {
    const result = await userService.getUsers({
      search: search.value,
      role: roleFilter.value,
      page: page.value,
      size: size.value,
    })
    users.value = result.content
    totalElements.value = result.totalElements
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (canView.value) {
    loadUsers()
  }
})

let searchTimeout: ReturnType<typeof setTimeout>
watch(search, () => {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    page.value = 1
    loadUsers()
  }, 300)
})

watch(roleFilter, () => {
  page.value = 1
  loadUsers()
})

watch(page, () => {
  loadUsers()
})

const totalPages = computed(() => Math.ceil(totalElements.value / size.value))

function nextPage() {
  if (page.value < totalPages.value) page.value++
}

function prevPage() {
  if (page.value > 1) page.value--
}

function roleLabel(role: UserRole): string {
  const map: Record<UserRole, string> = {
    ADMIN: 'Администратор',
    MASTER: 'Мастер',
    TECHNICIAN: 'Механик',
    REQUESTER: 'Заявитель',
  }
  return map[role]
}

function openPasswordModal(user: User) {
  selectUser.value = user
  passwordForm.value = { currentPassword: '', newPassword: '' }
  passwordError.value = null
  showPasswordModal.value = true
}

async function handleChangePassword() {
  if (selectUser.value == null) return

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
    await userService.adminChangePassword(selectUser.value.id, passwordForm.value)
    alert('Пароль успешно изменен')
    showPasswordModal.value = false
  } catch {
    passwordError.value = 'Ошибка при смене пароля'
  } finally {
    actionLoading.value = false
  }
}

async function deleteUser(id: number, username: string) {
  if (
    !confirm(
      `Вы уверены, что хотите УДАЛИТЬ пользователя c ${username}? Это действие нельзя отменить.`,
    )
  )
    return

  try {
    await userService.deleteUser(id)
    loadUsers()
  } catch {
    alert('Ошибка при удалении пользователя')
  }
}
</script>

<template>
  <div class="users">
    <div v-if="!canView" class="no-access">У вас нет доступа к управлению пользователями.</div>

    <template v-else>
      <div class="users__header">
        <div>
          <h1 class="users__title">Пользователи</h1>
          <p class="users__subtitle">Всего учётных записей: {{ totalElements }}</p>
        </div>
        <button class="btn btn--primary" @click="router.push('/admin/users/new')">
          <IconPlus class="btn-icon" />
          Создать пользователя
        </button>
      </div>

      <div class="users__filters">
        <div class="filter-group">
          <label class="filter-label">Поиск</label>
          <input
            v-model="search"
            type="text"
            class="filter-input"
            placeholder="Поиск по логину, ФИО или email..."
          />
        </div>
        <div class="filter-group">
          <label class="filter-label">Роль</label>
          <select v-model="roleFilter" class="filter-select">
            <option value="ALL">Все</option>
            <option value="ADMIN">Администратор</option>
            <option value="MASTER">Мастер</option>
          </select>
        </div>
      </div>

      <div class="table-wrapper">
        <div v-if="loading" class="table-loading">Загрузка данных...</div>

        <table v-else class="table">
          <thead>
            <tr>
              <th>Логин</th>
              <th>ФИО</th>
              <th>Роль</th>
              <th>Действия</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="users.length === 0">
              <td colspan="4" class="table-empty">Пользователи не найдены</td>
            </tr>
            <tr v-for="user in users" :key="user.id" class="table-row">
              <td class="table-cell--mono">{{ user.username }}</td>
              <td class="table-cell--bold">
                {{ [user.lastName, user.firstName, user.middleName].filter(Boolean).join(' ') }}
              </td>
              <td>
                <span class="badge" :class="`badge--role-${user.role.toLowerCase()}`">
                  {{ roleLabel(user.role) }}
                </span>
              </td>
              <td class="actions-col">
                <span v-if="user.username === authStore.user?.username">
                  <router-link to="/settings" class="action-btn"> Редактировать </router-link>
                </span>
                <span v-else>
                  <button
                    v-if="user.username != authStore.user?.username"
                    class="action-btn"
                    title="Сменить пароль"
                    @click="openPasswordModal(user)"
                  >
                    Сменить пароль
                  </button>
                  <button
                    class="action-btn"
                    :disabled="user.username === authStore.user?.username"
                    title="Удалить"
                    @click="deleteUser(user.id, user.username)"
                  >
                    Удалить
                  </button>
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-if="totalPages > 1" class="pagination">
        <button class="pagination__btn" :disabled="page === 1" @click="prevPage">← Назад</button>
        <span class="pagination__info">Страница {{ page }} из {{ totalPages }}</span>
        <button class="pagination__btn" :disabled="page === totalPages" @click="nextPage">
          Вперёд →
        </button>
      </div>
    </template>
  </div>
  <div
    v-if="showPasswordModal"
    class="modal-overlay"
    @click.self="((showPasswordModal = false), (selectUser = null))"
  >
    <div class="modal-content" style="max-width: 400px">
      <div class="modal-header">
        <h2 class="modal-title">Смена пароля</h2>
        <button class="modal-close" @click="showPasswordModal = false">×</button>
      </div>
      <div class="modal-body">
        <p style="margin-bottom: 16px; color: #64748b">
          Смена пароля для пользователя <strong>{{ selectUser?.username }}</strong>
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
        <button class="btn btn--primary" :disabled="actionLoading" @click="handleChangePassword()">
          {{ actionLoading ? 'Сохранение...' : 'Сменить пароль' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.users {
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

.users__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.users__title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px;
}

.users__subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0;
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
}

.btn--primary {
  background: #3b82f6;
  color: #fff;
}

.btn--primary:hover {
  background: #2563eb;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.users__filters {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  background: #fff;
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 200px;
  flex: 1;
}

.filter-label {
  font-size: 12px;
  font-weight: 500;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.filter-input,
.filter-select {
  padding: 9px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  color: #1e293b;
  background: #fff;
  font-family: inherit;
  transition: border-color 0.15s ease;
}

.filter-input:focus,
.filter-select:focus {
  outline: none;
  border-color: #3b82f6;
}

.table-wrapper {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow-x: auto;
}

.table-loading,
.table-empty {
  padding: 40px;
  text-align: center;
  color: #94a3b8;
  font-size: 14px;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.table thead {
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
}

.table th {
  text-align: left;
  padding: 12px 16px;
  font-size: 12px;
  font-weight: 600;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.table td {
  padding: 12px 16px;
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
  font-size: 13px;
  color: #64748b;
}

.table-cell--bold {
  font-weight: 500;
  color: #1e293b;
}

.table-cell--muted {
  color: #94a3b8;
}

.badge {
  display: inline-block;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
  white-space: nowrap;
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

.actions-col {
  text-align: right;
}

.action-btn {
  padding: 6px 10px;
  border: 1px solid #e2e8f0;
  background: #fff;
  border-radius: 6px;
  font-size: 12px;
  color: #334155;
  cursor: pointer;
  transition: background 0.15s ease;
  font-family: inherit;
  margin-left: 5px;
}

.action-btn:hover:not(:disabled) {
  background: #f8fafc;
}

.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.pagination__btn {
  padding: 8px 14px;
  border: 1px solid #e2e8f0;
  background: #fff;
  border-radius: 8px;
  font-size: 13px;
  color: #334155;
  cursor: pointer;
  transition: background 0.15s ease;
  font-family: inherit;
}

.pagination__btn:hover:not(:disabled) {
  background: #f8fafc;
}

.pagination__btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination__info {
  font-size: 13px;
  color: #64748b;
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
</style>
