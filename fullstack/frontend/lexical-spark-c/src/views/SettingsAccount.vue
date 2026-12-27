<template>
  <AppLayout>
    <main class="flex-grow w-full max-w-[900px] mx-auto px-margin_mobile md:px-margin_desktop py-8 md:py-12">
      <!-- Header -->
      <header class="flex items-center gap-4 mb-10">
        <button
          @click="goBack"
          class="w-10 h-10 rounded-full bg-surface-container-lowest border border-outline-variant/40 flex items-center justify-center hover:bg-surface-container transition-colors"
          aria-label="返回"
        >
          <span class="material-symbols-outlined text-on-surface">arrow_back</span>
        </button>
        <div>
          <h1 class="font-h1 text-h1-mobile md:text-h1 text-on-surface">账号安全</h1>
          <p class="font-caption text-caption text-on-surface-variant mt-1">管理你的账户信息、密码和登录方式</p>
        </div>
      </header>

      <p role="status" class="p-6 rounded-2xl bg-surface-container-lowest text-on-surface-variant">账号安全管理、修改密码、登录历史和账号注销功能尚未开通。</p>
      <div v-if="false">
      <!-- Account Info -->
      <section class="mb-8">
        <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">账号信息</h2>
        <div class="bg-surface-container-lowest rounded-[24px] p-6 md:p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC]">
          <div class="flex items-center gap-6 pb-6 border-b border-outline-variant/20">
            <div class="relative group flex-shrink-0">
              <div class="w-20 h-20 rounded-full overflow-hidden border-2 border-outline-variant">
                <img
                  class="w-full h-full object-cover"
                  alt="用户头像"
                  src="https://api.dicebear.com/7.x/personas/svg?seed=default&backgroundColor=b6e3f4"
                  v-img-error:avatar
                />
              </div>
              <button
                class="absolute inset-0 bg-black/40 text-white rounded-full flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity"
                aria-label="更换头像"
              >
                <span class="material-symbols-outlined text-[20px]">edit</span>
              </button>
            </div>
            <div class="flex-1 min-w-0">
              <p class="font-h3 text-h3 text-on-surface">李晓 Julian</p>
              <p class="font-caption text-caption text-on-surface-variant mt-1">ID: 88471209</p>
            </div>
          </div>

          <div class="pt-6 space-y-4">
            <div class="flex items-center justify-between gap-4">
              <div>
                <p class="font-label text-label text-on-surface-variant mb-1">邮箱</p>
                <p class="font-body text-body text-on-surface">demo@example.com</p>
              </div>
              <button class="font-label text-label text-primary hover:text-primary-fixed-dim transition-colors">更换邮箱</button>
            </div>
            <div class="h-px bg-outline-variant/20"></div>
            <div class="flex items-center justify-between gap-4">
              <div>
                <p class="font-label text-label text-on-surface-variant mb-1">手机号</p>
                <p class="font-body text-body text-on-surface">+86 138 **** 5621</p>
              </div>
              <button class="font-label text-label text-primary hover:text-primary-fixed-dim transition-colors">更换手机</button>
            </div>
          </div>
        </div>
      </section>

      <!-- Password -->
      <section class="mb-8">
        <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">密码安全</h2>
        <div class="bg-surface-container-lowest rounded-[24px] p-6 md:p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC]">
          <div class="flex items-center justify-between gap-4 flex-wrap">
            <div class="flex-1 min-w-[200px]">
              <p class="font-body text-body font-semibold text-on-surface mb-2">{{ hasPassword ? '登录密码' : '设置密码' }}</p>
              <p class="font-caption text-caption text-on-surface-variant">
                {{ hasPassword ? '上次修改:' + lastPasswordChange : '当前使用第三方登录,设置密码可同时使用邮箱登录' }}
              </p>
              <div v-if="hasPassword" class="mt-3">
                <div class="flex items-center gap-2 mb-1">
                  <div class="flex-1 h-1.5 bg-surface-variant rounded-full overflow-hidden">
                    <div
                      class="h-full rounded-full transition-all"
                      :class="passwordStrength.barClass"
                      :style="{ width: passwordStrength.percent + '%' }"
                    ></div>
                  </div>
                  <span class="font-label text-label" :class="passwordStrength.textClass">{{ passwordStrength.label }}</span>
                </div>
                <p class="font-caption text-caption text-on-surface-variant">密码强度</p>
              </div>
            </div>
            <button
              @click="openPasswordModal"
              class="px-5 py-2.5 bg-primary text-on-primary rounded-full font-label text-label hover:bg-primary-fixed-dim transition-colors"
            >
              {{ hasPassword ? '修改密码' : '设置密码' }}
            </button>
          </div>
        </div>
      </section>

      <!-- Connected Services -->
      <section class="mb-8">
        <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">登录方式</h2>
        <div class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] divide-y divide-outline-variant/20 overflow-hidden">
          <div
            v-for="service in connectedServices"
            :key="service.id"
            class="p-6 flex items-center justify-between gap-4"
          >
            <div class="flex items-center gap-4 flex-1 min-w-0">
              <div
                class="w-12 h-12 rounded-xl flex items-center justify-center flex-shrink-0"
                :class="service.bg"
              >
                <span class="material-symbols-outlined text-[24px]" :class="service.color">{{ service.icon }}</span>
              </div>
              <div class="min-w-0">
                <p class="font-body text-body font-semibold text-on-surface">{{ service.name }}</p>
                <p class="font-caption text-caption text-on-surface-variant">
                  {{ service.connected ? service.account : '未连接' }}
                </p>
              </div>
            </div>
            <label class="relative inline-flex items-center cursor-pointer flex-shrink-0">
              <input
                v-model="service.connected"
                @change="toggleService(service)"
                type="checkbox"
                class="sr-only apple-toggle"
              />
              <div class="toggle-bg w-11 h-6 bg-surface-container-highest rounded-full transition-colors duration-200">
                <div class="toggle-dot w-5 h-5 bg-white rounded-full shadow-sm mt-0.5 ml-0.5 transition-transform duration-200"></div>
              </div>
            </label>
          </div>
        </div>
      </section>

      <!-- Login History -->
      <section class="mb-8">
        <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">登录历史</h2>
        <div class="bg-surface-container-lowest rounded-[24px] p-6 md:p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC]">
          <div class="flex items-center justify-between mb-4">
            <p class="font-body text-body text-on-surface-variant">最近的登录记录</p>
            <button
              @click="logoutAllDevices"
              class="font-label text-label text-error hover:underline transition-colors"
            >
              全部登出其他设备
            </button>
          </div>
          <div class="divide-y divide-outline-variant/20">
            <div
              v-for="(login, idx) in loginHistory"
              :key="idx"
              class="py-4 flex items-center gap-4"
            >
              <div
                class="w-10 h-10 rounded-full flex items-center justify-center flex-shrink-0"
                :class="login.current ? 'bg-primary-fixed text-primary' : 'bg-surface-container text-on-surface-variant'"
              >
                <span class="material-symbols-outlined text-[20px]">{{ login.icon }}</span>
              </div>
              <div class="flex-1 min-w-0">
                <div class="flex items-center gap-2">
                  <p class="font-body text-body font-medium text-on-surface">{{ login.device }}</p>
                  <span
                    v-if="login.current"
                    class="px-2 py-0.5 bg-primary/10 text-primary rounded-full font-label text-label"
                  >当前设备</span>
                </div>
                <p class="font-caption text-caption text-on-surface-variant mt-0.5">
                  {{ login.location }} · {{ login.ip }}
                </p>
              </div>
              <span class="font-caption text-caption text-on-surface-variant whitespace-nowrap">{{ login.time }}</span>
            </div>
          </div>
        </div>
      </section>

      <!-- Danger Zone -->
      <section class="mb-8">
        <h2 class="font-label text-label uppercase text-error mb-3 px-2">危险操作</h2>
        <div class="bg-surface-container-lowest rounded-[24px] p-6 md:p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-error/30">
          <div class="flex items-start justify-between gap-4 flex-wrap">
            <div class="flex-1 min-w-[200px]">
              <p class="font-body text-body font-semibold text-error">注销账号</p>
              <p class="font-caption text-caption text-on-surface-variant mt-1 max-w-md">
                注销后所有学习数据、生词本和成就将永久删除,无法恢复。请谨慎操作。
              </p>
            </div>
            <button
              @click="openDeleteModal"
              class="px-5 py-2.5 border-2 border-error text-error rounded-full font-label text-label hover:bg-error hover:text-on-error transition-colors"
            >
              注销账号
            </button>
          </div>
        </div>
      </section>

      <!-- Password Modal -->
      <Teleport to="body">
        <div
          v-if="showPasswordModal"
          class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-sm"
          @click.self="closePasswordModal"
        >
          <div class="bg-surface-container-lowest rounded-[24px] w-full max-w-md p-8 shadow-2xl">
            <div class="flex items-center justify-between mb-6">
              <h3 class="font-h3 text-h3 text-on-surface">{{ hasPassword ? '修改密码' : '设置密码' }}</h3>
              <button
                @click="closePasswordModal"
                class="w-8 h-8 rounded-full flex items-center justify-center hover:bg-surface-container"
                aria-label="关闭"
              >
                <span class="material-symbols-outlined text-on-surface-variant">close</span>
              </button>
            </div>

            <form @submit.prevent="submitPassword" class="space-y-4">
              <div v-if="hasPassword">
                <label class="block font-label text-label text-on-surface-variant mb-2">当前密码</label>
                <input
                  v-model="passwordForm.current"
                  type="password"
                  class="w-full px-4 py-3 bg-surface-container border border-transparent rounded-xl font-body text-body text-on-surface focus:border-primary focus:outline-none transition-colors"
                  :class="passwordErrors.current && 'border-error'"
                />
                <p v-if="passwordErrors.current" class="font-caption text-caption text-error mt-1">{{ passwordErrors.current }}</p>
              </div>

              <div>
                <label class="block font-label text-label text-on-surface-variant mb-2">新密码</label>
                <input
                  v-model="passwordForm.next"
                  type="password"
                  class="w-full px-4 py-3 bg-surface-container border border-transparent rounded-xl font-body text-body text-on-surface focus:border-primary focus:outline-none transition-colors"
                  :class="passwordErrors.next && 'border-error'"
                />
                <p v-if="passwordErrors.next" class="font-caption text-caption text-error mt-1">{{ passwordErrors.next }}</p>
                <p v-else class="font-caption text-caption text-on-surface-variant mt-1">
                  至少 8 位,包含字母和数字
                </p>
              </div>

              <div>
                <label class="block font-label text-label text-on-surface-variant mb-2">确认新密码</label>
                <input
                  v-model="passwordForm.confirm"
                  type="password"
                  class="w-full px-4 py-3 bg-surface-container border border-transparent rounded-xl font-body text-body text-on-surface focus:border-primary focus:outline-none transition-colors"
                  :class="passwordErrors.confirm && 'border-error'"
                />
                <p v-if="passwordErrors.confirm" class="font-caption text-caption text-error mt-1">{{ passwordErrors.confirm }}</p>
              </div>

              <div class="flex gap-3 pt-2">
                <button
                  type="button"
                  @click="closePasswordModal"
                  class="flex-1 py-3 border border-outline-variant text-on-surface rounded-full font-label text-label hover:bg-surface-container transition-colors"
                >
                  取消
                </button>
                <button
                  type="submit"
                  class="flex-1 py-3 bg-primary text-on-primary rounded-full font-label text-label hover:bg-primary-fixed-dim transition-colors"
                >
                  确认
                </button>
              </div>
            </form>
          </div>
        </div>
      </Teleport>

      <!-- Delete Account Modal -->
      <Teleport to="body">
        <div
          v-if="showDeleteModal"
          class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-sm"
          @click.self="closeDeleteModal"
        >
          <div class="bg-surface-container-lowest rounded-[24px] w-full max-w-md p-8 shadow-2xl">
            <div class="flex items-center gap-3 mb-4">
              <div class="w-12 h-12 rounded-full bg-error-container flex items-center justify-center">
                <span class="material-symbols-outlined text-error text-[24px]">warning</span>
              </div>
              <h3 class="font-h3 text-h3 text-error">注销账号</h3>
            </div>

            <p class="font-body text-body text-on-surface mb-6 leading-relaxed">
              注销账号将永久删除所有数据,此操作不可逆。请输入 <span class="font-semibold text-error">"确认注销"</span> 以继续。
            </p>

            <div class="space-y-4 mb-6">
              <label
                v-for="(item, idx) in deleteConfirmations"
                :key="idx"
                class="flex items-start gap-3 cursor-pointer"
              >
                <input
                  v-model="item.checked"
                  type="checkbox"
                  class="mt-1 w-4 h-4 accent-error"
                />
                <span class="font-body text-body text-on-surface">{{ item.text }}</span>
              </label>
            </div>

            <div class="mb-6">
              <label class="block font-label text-label text-on-surface-variant mb-2">输入"确认注销"</label>
              <input
                v-model="deleteConfirmText"
                type="text"
                class="w-full px-4 py-3 bg-surface-container border border-transparent rounded-xl font-body text-body text-on-surface focus:border-error focus:outline-none transition-colors"
                placeholder="确认注销"
              />
            </div>

            <div class="flex gap-3">
              <button
                type="button"
                @click="closeDeleteModal"
                class="flex-1 py-3 border border-outline-variant text-on-surface rounded-full font-label text-label hover:bg-surface-container transition-colors"
              >
                取消
              </button>
              <button
                type="button"
                @click="confirmDelete"
                :disabled="!canDelete"
                class="flex-1 py-3 bg-error text-on-error rounded-full font-label text-label hover:bg-error/90 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
              >
                永久注销
              </button>
            </div>
          </div>
        </div>
      </Teleport>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { useRouter } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'

const router = useRouter()

const hasPassword = ref(true)
const lastPasswordChange = ref('2026-04-12')

const passwordStrength = computed(() => {
  // Demo: assume 'medium'
  return {
    percent: 60,
    label: '中等',
    barClass: 'bg-[#F59E0B]',
    textClass: 'text-[#B45309]',
  }
})

const connectedServices = ref([
  { id: 'wechat', name: '微信', icon: 'chat', bg: 'bg-[#D1FAE5]', color: 'text-[#059669]', connected: false, account: '' },
  { id: 'apple', name: 'Apple ID', icon: 'phone_iphone', bg: 'bg-surface-container', color: 'text-on-surface', connected: false, account: '未连接' },
  { id: 'google', name: 'Google', icon: 'mail', bg: 'bg-[#FEE2E2]', color: 'text-error', connected: false, account: '' },
])

const loginHistory = ref([
  { device: 'MacBook Pro · Chrome', location: '上海, 中国', ip: '192.168.1.**', time: '当前会话', icon: 'laptop_mac', current: true },
  { device: 'iPhone 15 · App', location: '上海, 中国', ip: '192.168.1.**', time: '2 小时前', icon: 'phone_iphone', current: false },
  { device: 'iPad · Safari', location: '北京, 中国', ip: '114.88.**', time: '昨天 21:30', icon: 'tablet_mac', current: false },
  { device: 'Windows · Edge', location: '杭州, 中国', ip: '36.21.**', time: '3 天前', icon: 'desktop_windows', current: false },
])

// Password Modal
const showPasswordModal = ref(false)
const passwordForm = reactive({ current: '', next: '', confirm: '' })
const passwordErrors = reactive({ current: '', next: '', confirm: '' })

function openPasswordModal() {
  passwordForm.current = ''
  passwordForm.next = ''
  passwordForm.confirm = ''
  passwordErrors.current = ''
  passwordErrors.next = ''
  passwordErrors.confirm = ''
  showPasswordModal.value = true
}

function closePasswordModal() {
  showPasswordModal.value = false
}

function submitPassword() {
  passwordErrors.current = ''
  passwordErrors.next = ''
  passwordErrors.confirm = ''

  let ok = true
  if (hasPassword.value && !passwordForm.current) {
    passwordErrors.current = '请输入当前密码'
    ok = false
  }
  if (!passwordForm.next || passwordForm.next.length < 8) {
    passwordErrors.next = '新密码至少 8 位'
    ok = false
  } else if (!/[A-Za-z]/.test(passwordForm.next) || !/\d/.test(passwordForm.next)) {
    passwordErrors.next = '需同时包含字母和数字'
    ok = false
  }
  if (passwordForm.next !== passwordForm.confirm) {
    passwordErrors.confirm = '两次输入的密码不一致'
    ok = false
  }

  if (ok) {
    hasPassword.value = true
    lastPasswordChange.value = new Date().toISOString().slice(0, 10)
    closePasswordModal()
  }
}

// Delete Modal
const showDeleteModal = ref(false)
const deleteConfirmText = ref('')
const deleteConfirmations = ref([
  { text: '我已阅读并理解注销账号的不可逆性', checked: false },
  { text: '我同意所有学习数据、生词本和成就将被永久删除', checked: false },
  { text: '我已确认账号内没有未使用的课程或权益', checked: false },
])

const canDelete = computed(() => {
  return (
    deleteConfirmText.value === '确认注销' &&
    deleteConfirmations.value.every((c) => c.checked)
  )
})

function openDeleteModal() {
  deleteConfirmText.value = ''
  deleteConfirmations.value.forEach((c) => (c.checked = false))
  showDeleteModal.value = true
}

function closeDeleteModal() {
  showDeleteModal.value = false
}

function confirmDelete() {
  if (canDelete.value) {
    console.log('Account deleted')
    closeDeleteModal()
  }
}

function toggleService(service) {
  console.log('Toggle', service.id, service.connected)
}

function logoutAllDevices() {
  console.log('Logout all other devices')
}

function goBack() {
  router.back()
}
</script>