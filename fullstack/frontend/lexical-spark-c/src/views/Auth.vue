<template>
  <div
    class="min-h-screen w-full flex flex-col items-center justify-center px-4 py-10 bg-gradient-to-br from-primary-fixed/30 via-surface to-secondary-fixed/20"
  >
    <!-- Branding -->
    <header class="flex flex-col items-center text-center mb-6">
      <h1
        class="text-[44px] font-bold leading-none tracking-tight"
        style="color: #6859cd"
      >
        语镜
      </h1>
      <p class="mt-2 text-[17px] font-semibold text-on-surface">Lexical Spark</p>
      <p class="mt-1 text-[14px] text-on-surface-variant">
        像读一本精装书一样学英语
      </p>
    </header>

    <!-- Tab Switch (Login / Register) -->
    <div class="w-full max-w-[400px] mb-4 flex bg-surface-container rounded-full p-1 border border-outline-variant">
      <button
        type="button"
        class="flex-1 h-10 rounded-full font-medium text-sm transition-all"
        :class="mode === 'login' ? 'bg-primary text-on-primary shadow-sm' : 'text-on-surface-variant'"
        @click="mode = 'login'"
      >
        登录
      </button>
      <button
        type="button"
        class="flex-1 h-10 rounded-full font-medium text-sm transition-all"
        :class="mode === 'register' ? 'bg-primary text-on-primary shadow-sm' : 'text-on-surface-variant'"
        @click="mode = 'register'"
      >
        一键注册
      </button>
    </div>

    <!-- Form card -->
    <div
      class="w-full max-w-[400px] bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-6 sm:p-10"
    >
      <!-- ====== 登录模式 ====== -->
      <form v-if="mode === 'login'" class="flex flex-col gap-5" @submit.prevent="handleLogin">
        <div class="text-center mb-2">
          <h2 class="text-[24px] font-bold text-on-surface">欢迎回来</h2>
          <p class="mt-1 text-[13px] text-on-surface-variant">继续你的英语学习旅程</p>
        </div>

        <div>
          <label for="login-identifier" class="block font-label text-label text-on-surface-variant mb-1.5">
            用户名
          </label>
          <input
            id="login-identifier"
            v-model="loginForm.identifier"
            type="text"
            autocomplete="username"
            placeholder="请输入用户名"
            class="w-full h-12 px-4 rounded-[12px] bg-surface text-on-surface font-body text-body border transition-colors outline-none focus:ring-1"
            :class="errors.identifier
              ? 'border-error focus:border-error focus:ring-error'
              : 'border-outline-variant focus:border-primary focus:ring-primary'"
          />
          <p v-if="errors.identifier" class="mt-1 font-caption text-[13px] text-error">
            {{ errors.identifier }}
          </p>
        </div>

        <div>
          <label for="login-password" class="block font-label text-label text-on-surface-variant mb-1.5">
            密码
          </label>
          <div class="relative">
            <input
              id="login-password"
              v-model="loginForm.password"
              :type="showPassword ? 'text' : 'password'"
              autocomplete="current-password"
              placeholder="请输入密码"
              class="w-full h-12 pl-4 pr-12 rounded-[12px] bg-surface text-on-surface font-body text-body border transition-colors outline-none focus:ring-1"
              :class="errors.password
                ? 'border-error focus:border-error focus:ring-error'
                : 'border-outline-variant focus:border-primary focus:ring-primary'"
            />
            <button
              type="button"
              class="absolute right-2 top-1/2 -translate-y-1/2 w-9 h-9 flex items-center justify-center rounded-full text-on-surface-variant hover:text-primary hover:bg-surface-container transition-colors"
              :aria-label="showPassword ? '隐藏密码' : '显示密码'"
              @click="showPassword = !showPassword"
            >
              <span class="material-symbols-outlined text-[20px]">{{ showPassword ? 'visibility_off' : 'visibility' }}</span>
            </button>
          </div>
          <p v-if="errors.password" class="mt-1 font-caption text-[13px] text-error">
            {{ errors.password }}
          </p>
        </div>

        <p v-if="errors.api" class="font-caption text-[13px] text-error text-center">{{ errors.api }}</p>

        <button
          type="submit"
          :disabled="loading"
          class="w-full h-12 rounded-[12px] bg-primary text-on-primary font-label text-label flex items-center justify-center gap-2 shadow-sm transition-transform hover:scale-[1.02] disabled:opacity-60 disabled:hover:scale-100"
        >
          <span v-if="loading" class="w-4 h-4 border-2 border-on-primary/40 border-t-on-primary rounded-full animate-spin"></span>
          <span>{{ loading ? '登录中...' : '登录' }}</span>
        </button>

        <p class="text-center font-caption text-caption text-on-surface-variant">
          还没有账号?
          <button type="button" class="ml-1 font-medium text-primary hover:underline" @click="switchToRegister">
            立即注册
          </button>
        </p>
      </form>

      <!-- ====== 注册模式 ====== -->
      <form v-else class="flex flex-col gap-5" @submit.prevent="handleRegister">
        <div class="text-center mb-2">
          <h2 class="text-[24px] font-bold text-on-surface">开始学习</h2>
          <p class="mt-1 text-[13px] text-on-surface-variant">可自行填写，也可生成安全的随机凭据</p>
        </div>

        <div>
          <label class="block font-label text-label text-on-surface-variant mb-1.5">
            用户名 (随机英文)
          </label>
          <div class="flex gap-2">
            <input
              v-model="registerForm.username"
              type="text"
              placeholder="user_abcd1234"
              class="flex-1 h-12 px-4 rounded-[12px] bg-surface text-on-surface font-body text-body border border-outline-variant outline-none focus:border-primary focus:ring-1 focus:ring-primary"
            />
            <button
              type="button"
              class="px-4 h-12 rounded-[12px] border border-primary text-primary font-medium hover:bg-primary-fixed/30 transition-colors whitespace-nowrap"
              @click="generateRandomAccount"
              title="生成随机账号"
            >
              🎲 随机
            </button>
          </div>
          <p class="mt-1 font-caption text-[12px] text-on-surface-variant">
            随机生成英文账号, 也可手动输入 (3-20 位字母/数字/下划线)
          </p>
        </div>

        <div>
          <label class="block font-label text-label text-on-surface-variant mb-1.5">
            密码
          </label>
          <div class="flex gap-2">
            <input
              v-model="registerForm.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="随机密码"
              class="flex-1 h-12 px-4 rounded-[12px] bg-surface text-on-surface font-body text-body border border-outline-variant outline-none focus:border-primary focus:ring-1 focus:ring-primary"
            />
            <button
              type="button"
              class="px-4 h-12 rounded-[12px] border border-primary text-primary font-medium hover:bg-primary-fixed/30 transition-colors whitespace-nowrap"
              @click="generateRandomPassword"
              title="生成随机密码"
            >
              🎲 随机
            </button>
            <button
              type="button"
              class="w-12 h-12 rounded-[12px] border border-outline-variant text-on-surface-variant hover:text-primary transition-colors flex items-center justify-center"
              :aria-label="showPassword ? '隐藏密码' : '显示密码'"
              @click="showPassword = !showPassword"
            >
              <span class="material-symbols-outlined text-[20px]">{{ showPassword ? 'visibility_off' : 'visibility' }}</span>
            </button>
          </div>
          <p class="mt-1 font-caption text-[12px] text-on-surface-variant">
            点击右侧按钮生成 16 位随机密码（至少需 8 位）
          </p>
        </div>

        <p v-if="errors.api" class="font-caption text-[13px] text-error text-center">{{ errors.api }}</p>

        <button
          type="submit"
          :disabled="loading"
          class="w-full h-12 rounded-[12px] bg-primary text-on-primary font-label text-label flex items-center justify-center gap-2 shadow-sm transition-transform hover:scale-[1.02] disabled:opacity-60 disabled:hover:scale-100"
        >
          <span v-if="loading" class="w-4 h-4 border-2 border-on-primary/40 border-t-on-primary rounded-full animate-spin"></span>
          <span>{{ loading ? '注册中...' : '一键注册并登录' }}</span>
        </button>

        <p class="text-center font-caption text-caption text-on-surface-variant">
          已有账号?
          <button type="button" class="ml-1 font-medium text-primary hover:underline" @click="mode = 'login'">
            返回登录
          </button>
        </p>
      </form>
    </div>

    <!-- Admin portal hint -->
    <footer class="mt-6 text-center font-caption text-[12px] text-on-surface-variant max-w-[360px]">
      管理员?
      <router-link to="/admin/login" class="text-primary hover:underline ml-1">前往管理工作台</router-link>
    </footer>

    <!-- Terms / copyright -->
    <footer
      class="mt-4 text-center font-caption text-[12px] text-on-surface-variant max-w-[360px] leading-relaxed"
    >
      注册前请阅读
      <router-link to="/privacy" class="text-primary hover:underline">《数据处理说明》</router-link>
      <br />
      © 2026 Lexical Spark · 语镜
    </footer>

    <div v-if="credentialConfirmation" class="fixed inset-0 z-[100] grid place-items-center bg-[#16112a]/55 p-5 backdrop-blur-sm">
      <section class="w-full max-w-[430px] rounded-[28px] bg-white p-6 shadow-[0_28px_80px_rgba(20,15,48,.32)] sm:p-8" role="dialog" aria-modal="true" aria-labelledby="credential-title">
        <div class="grid h-12 w-12 place-items-center rounded-2xl bg-primary-fixed text-primary"><span class="material-symbols-outlined">key</span></div>
        <h2 id="credential-title" class="mt-4 text-[24px] font-bold text-on-surface">{{ credentialConfirmation.title }}</h2>
        <p class="mt-2 text-sm leading-6 text-on-surface-variant">这是你唯一一次能直接看到这组密码。请复制到安全的位置；我们不会保存或显示明文密码。</p>
        <dl class="mt-5 space-y-3 rounded-2xl bg-[#f7f5fb] p-4 text-sm">
          <div><dt class="text-xs font-semibold text-on-surface-variant">用户名</dt><dd class="mt-1 break-all font-semibold text-on-surface">{{ credentialConfirmation.username }}</dd></div>
          <div class="border-t border-[#e7e1f1] pt-3"><dt class="text-xs font-semibold text-on-surface-variant">密码</dt><dd class="mt-1 break-all font-mono font-semibold text-on-surface">{{ credentialConfirmation.password }}</dd></div>
        </dl>
        <button type="button" class="mt-4 flex h-11 w-full items-center justify-center gap-2 rounded-xl border border-primary text-sm font-semibold text-primary hover:bg-primary-fixed" @click="copyCredentials"><span class="material-symbols-outlined text-[18px]">content_copy</span>{{ copied ? '已复制' : '复制账号和密码' }}</button>
        <button type="button" class="mt-3 flex h-12 w-full items-center justify-center rounded-xl bg-primary text-sm font-semibold text-on-primary shadow-sm" @click="continueAfterSaving">我已保存，开始诊断</button>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { auth, adminAuth } from '@/api'
import { createCredentialConfirmation } from '@/integrations/auth/credentialConfirmation'

const router = useRouter()
const route = useRoute()

// Mode: 'login' | 'register'
const mode = ref('login')
const showPassword = ref(false)
const loading = ref(false)
const credentialConfirmation = ref(null)
const copied = ref(false)

const loginForm = reactive({ identifier: '', password: '' })
const registerForm = reactive({ username: '', password: '' })

const errors = reactive({ identifier: '', password: '', api: '' })

// A protected page may send the learner here with ?redirect=/target. For a
// normal login from the welcome page, enter the learning dashboard directly.
const postLoginDestination = () => {
  const redirect = route.query.redirect
  if (typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//') && redirect !== '/') {
    return redirect
  }
  return '/dashboard'
}

const secureRandom = (length, chars) => {
  const values = new Uint32Array(length)
  window.crypto.getRandomValues(values)
  return Array.from(values, value => chars[value % chars.length]).join('')
}

// 使用浏览器密码学随机源生成便于体验的账号。
const generateRandomAccount = () => {
  const random = secureRandom(10, 'abcdefghijklmnopqrstuvwxyz0123456789')
  registerForm.username = `user_${random}`
}

// 随机密码生成（16 位字母数字组合）。
const generateRandomPassword = () => {
  const chars = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789'
  registerForm.password = secureRandom(16, chars)
}

const switchToRegister = () => {
  mode.value = 'register'
  // 自动生成随机账号和密码
  if (!registerForm.username) generateRandomAccount()
  if (!registerForm.password) generateRandomPassword()
}

onMounted(() => {
  // 默认填充一组随机账号 (供新用户体验)
  if (!registerForm.username) generateRandomAccount()
  if (!registerForm.password) generateRandomPassword()
})

const validateLogin = () => {
  errors.identifier = ''
  errors.password = ''
  errors.api = ''
  let ok = true
  if (!loginForm.identifier) {
    errors.identifier = '请输入用户名'
    ok = false
  }
  if (!loginForm.password) {
    errors.password = '请输入密码'
    ok = false
  } else if (loginForm.password.length < 4) {
    errors.password = '密码至少 4 位'
    ok = false
  }
  return ok
}

const validateRegister = () => {
  errors.api = ''
  let ok = true
  if (!registerForm.username) {
    errors.api = '请填写用户名'
    ok = false
  } else if (!/^[a-zA-Z0-9_]{3,20}$/.test(registerForm.username)) {
    errors.api = '用户名为 3-20 位字母/数字/下划线'
    ok = false
  }
  if (!registerForm.password || registerForm.password.length < 8) {
    errors.api = '密码至少 8 位'
    ok = false
  }
  return ok
}

const handleLogin = async () => {
  if (!validateLogin()) return
  loading.value = true
  try {
    const result = await auth.login(loginForm.identifier, loginForm.password)
    if (result?.user?.role && ['super_admin', 'content_admin', 'user_admin'].includes(result.user.role)) {
      auth.logout()
      errors.api = '该账号为管理员账号, 请前往管理工作台登录'
      return
    }
    router.push(result?.user?.diagnosticCompleted === false ? '/diagnostic?resume=1' : postLoginDestination())
  } catch (e) {
    // 同一登录页识别管理员：普通账号登录返回 401 时，再尝试管理员登录。
    if (e?.status === 401) {
      try {
        await adminAuth.login(loginForm.identifier, loginForm.password)
        const adminBase = (import.meta.env.VITE_ADMIN_BASE_URL || '/admin/').replace(/\/$/, '')
        window.location.href = `${adminBase}/dashboard`
        return
      } catch (ignored) {
        // 不是管理员账号，按普通登录失败处理
      }
    }
    errors.api = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!validateRegister()) return
  loading.value = true
  try {
    // 简化注册: 只传 username + password
    const result = await auth.register(registerForm.username, registerForm.password)
    if (result?.user?.role && ['super_admin', 'content_admin', 'user_admin'].includes(result.user.role)) {
      auth.logout()
      errors.api = '该账号为管理员账号, 无法注册'
      return
    }
    credentialConfirmation.value = createCredentialConfirmation(registerForm.username, registerForm.password)
  } catch (e) {
    errors.api = e.message || '注册失败'
    if (errors.api.includes('已被注册') || errors.api.includes('已注册')) {
      // 用户名重复, 自动重新生成
      generateRandomAccount()
      generateRandomPassword()
    }
  } finally {
    loading.value = false
  }
}

const copyCredentials = async () => {
  const value = credentialConfirmation.value
  if (!value) return
  try {
    if (!navigator.clipboard?.writeText) throw new Error('clipboard unavailable')
    await navigator.clipboard.writeText(`语镜 Lexical Spark\n用户名：${value.username}\n密码：${value.password}`)
    copied.value = true
  } catch (_) {
    copied.value = false
  }
}

const continueAfterSaving = () => {
  credentialConfirmation.value = null
  copied.value = false
  registerForm.password = ''
  localStorage.setItem('lexical_diagnostic_pending', '1')
  router.replace('/diagnostic?welcome=1')
}
</script>
