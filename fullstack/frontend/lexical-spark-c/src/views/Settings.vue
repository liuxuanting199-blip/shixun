<template>
  <AppLayout>
    <main class="pt-[100px] pb-24 px-margin_mobile">
      <div class="max-w-[800px] mx-auto">
        <h1 class="font-h1 text-h1 mb-section_gap text-on-surface">设置</h1>

        <!-- 1. Profile Section -->
        <section class="mb-section_gap">
          <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">个人资料</h2>
          <div
            class="bg-surface-container-lowest rounded-card p-6 shadow-sm flex items-center gap-6"
          >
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
              <div class="mb-3">
                <label class="block font-label text-label text-on-surface-variant mb-1">昵称</label>
                <input
                  v-model="nickname"
                  class="w-full font-body text-body p-0 border-none focus:ring-0 bg-transparent font-medium text-on-surface"
                  type="text"
                />
              </div>
              <div>
                <label class="block font-label text-label text-on-surface-variant mb-1">邮箱</label>
                <input
                  v-model="email"
                  class="w-full font-body text-body p-0 border-none focus:ring-0 bg-transparent text-on-surface-variant"
                  type="email"
                />
              </div>
            </div>
          </div>
        </section>

        <!-- 2. Learning Section -->
        <section class="mb-section_gap">
          <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">学习设置</h2>
          <div class="bg-surface-container-lowest rounded-card overflow-hidden shadow-sm divide-y divide-outline-variant/30">
            <!-- Pronunciation Assessment -->
            <div class="p-6">
              <label class="block font-body text-body font-semibold mb-4 text-on-surface">口音评测</label>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <label
                  class="relative flex items-center gap-3 p-4 border border-outline-variant rounded-xl cursor-pointer transition-all"
                  :class="pronunciation === 'us' ? 'border-primary bg-primary/5' : 'hover:border-primary/50'"
                >
                  <input v-model="pronunciation" class="hidden" name="pronunciation" type="radio" value="us" />
                  <span class="material-symbols-outlined text-primary">public</span>
                  <span class="font-body text-body text-on-surface">美式英语</span>
                  <span
                    class="material-symbols-outlined absolute right-4 text-primary transition-opacity"
                    :class="pronunciation === 'us' ? 'opacity-100' : 'opacity-0'"
                    >check_circle</span
                  >
                </label>
                <label
                  class="relative flex items-center gap-3 p-4 border border-outline-variant rounded-xl cursor-pointer transition-all"
                  :class="pronunciation === 'uk' ? 'border-primary bg-primary/5' : 'hover:border-primary/50'"
                >
                  <input v-model="pronunciation" class="hidden" name="pronunciation" type="radio" value="uk" />
                  <span
                    class="material-symbols-outlined"
                    :class="pronunciation === 'uk' ? 'text-primary' : 'text-on-surface-variant'"
                    >language</span
                  >
                  <span class="font-body text-body text-on-surface">英式英语</span>
                  <span
                    class="material-symbols-outlined absolute right-4 text-primary transition-opacity"
                    :class="pronunciation === 'uk' ? 'opacity-100' : 'opacity-0'"
                    >check_circle</span
                  >
                </label>
              </div>
            </div>

            <!-- Listening Speed -->
            <div class="p-6">
              <label class="block font-body text-body font-semibold mb-4 text-on-surface">听力语速</label>
              <div class="flex bg-surface-container p-1 rounded-xl">
                <button
                  v-for="speed in [0.75, 1.0, 1.25, 1.5]"
                  :key="speed"
                  @click="listeningSpeed = speed"
                  class="flex-1 py-2 text-body font-medium rounded-lg transition-all"
                  :class="
                    listeningSpeed === speed
                      ? 'bg-surface-container-lowest shadow-sm text-primary'
                      : 'text-on-surface-variant hover:bg-surface-container-lowest/50'
                  "
                >
                  {{ speed }}x
                </button>
              </div>
            </div>

            <!-- Daily Reminder -->
            <div class="p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">notifications</span>
                <div>
                  <p class="font-body text-body font-medium text-on-surface">每日提醒</p>
                  <p class="font-caption text-caption text-on-surface-variant">坚持是掌握语言的关键。</p>
                </div>
              </div>
              <div class="flex items-center justify-between sm:justify-end gap-4">
                <div class="flex items-center gap-2">
                  <span class="font-caption text-caption text-on-surface-variant">每日 20:00 提醒</span>
                  <input
                    v-model="reminderTime"
                    class="border-none bg-surface-container text-body rounded-lg px-3 py-1 focus:ring-1 focus:ring-primary text-on-surface"
                    type="time"
                  />
                </div>
                <label class="relative inline-flex items-center cursor-pointer">
                  <input v-model="dailyReminder" type="checkbox" class="sr-only apple-toggle" />
                  <div class="toggle-bg w-11 h-6 bg-surface-container-highest rounded-full transition-colors duration-200">
                    <div class="toggle-dot w-5 h-5 bg-white rounded-full shadow-sm mt-0.5 ml-0.5 transition-transform duration-200"></div>
                  </div>
                </label>
              </div>
            </div>
          </div>
        </section>

        <!-- 3. Notification Preferences -->
        <section class="mb-section_gap">
          <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">通知偏好</h2>
          <div class="bg-surface-container-lowest rounded-card overflow-hidden shadow-sm divide-y divide-outline-variant/30">
            <div class="p-6 flex items-center justify-between">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">mail</span>
                <span class="font-body text-body font-medium text-on-surface">邮件通知</span>
              </div>
              <label class="relative inline-flex items-center cursor-pointer">
                <input v-model="emailNotify" type="checkbox" class="sr-only apple-toggle" />
                <div class="toggle-bg w-11 h-6 bg-surface-container-highest rounded-full transition-colors duration-200">
                  <div class="toggle-dot w-5 h-5 bg-white rounded-full shadow-sm mt-0.5 ml-0.5 transition-transform duration-200"></div>
                </div>
              </label>
            </div>
            <div class="p-6 flex items-center justify-between">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">notifications_active</span>
                <span class="font-body text-body font-medium text-on-surface">浏览器推送</span>
              </div>
              <label class="relative inline-flex items-center cursor-pointer">
                <input v-model="browserPush" type="checkbox" class="sr-only apple-toggle" />
                <div class="toggle-bg w-11 h-6 bg-surface-container-highest rounded-full transition-colors duration-200">
                  <div class="toggle-dot w-5 h-5 bg-white rounded-full shadow-sm mt-0.5 ml-0.5 transition-transform duration-200"></div>
                </div>
              </label>
            </div>
          </div>
        </section>

        <!-- 4. Appearance Section -->
        <section class="mb-section_gap">
          <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">外观设置</h2>
          <div class="bg-surface-container-lowest rounded-card overflow-hidden shadow-sm divide-y divide-outline-variant/30">
            <!-- Language Switch -->
            <div class="p-6 flex items-center justify-between">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">translate</span>
                <span class="font-body text-body font-medium text-on-surface">界面语言</span>
              </div>
              <div class="flex bg-surface-container p-1 rounded-lg">
                <button
                  @click="language = 'en'"
                  class="px-4 py-1.5 font-caption text-caption rounded-md transition-all"
                  :class="
                    language === 'en'
                      ? 'bg-surface-container-lowest shadow-sm text-primary font-semibold'
                      : 'text-on-surface-variant font-medium'
                  "
                >
                  英文
                </button>
                <button
                  @click="language = 'zh'"
                  class="px-4 py-1.5 font-caption text-caption rounded-md transition-all"
                  :class="
                    language === 'zh'
                      ? 'bg-surface-container-lowest shadow-sm text-primary font-semibold'
                      : 'text-on-surface-variant font-medium'
                  "
                >
                  中文
                </button>
              </div>
            </div>

            <!-- Theme Toggle -->
            <div class="p-6 flex items-center justify-between">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">contrast</span>
                <span class="font-body text-body font-medium text-on-surface">显示模式</span>
              </div>
              <div class="flex gap-2">
                <button
                  @click="theme = 'light'"
                  class="flex items-center gap-2 px-3 py-1.5 rounded-full text-caption transition-all"
                  :class="
                    theme === 'light'
                      ? 'border-2 border-primary bg-primary/5 text-primary font-semibold'
                      : 'border border-outline-variant text-on-surface-variant font-medium hover:bg-surface-container'
                  "
                >
                  <span class="material-symbols-outlined text-[18px]">light_mode</span> 浅色
                </button>
                <button
                  @click="theme = 'dark'"
                  class="flex items-center gap-2 px-3 py-1.5 rounded-full text-caption transition-all"
                  :class="
                    theme === 'dark'
                      ? 'border-2 border-primary bg-primary/5 text-primary font-semibold'
                      : 'border border-outline-variant text-on-surface-variant font-medium hover:bg-surface-container'
                  "
                >
                  <span class="material-symbols-outlined text-[18px]">dark_mode</span> 深色
                </button>
              </div>
            </div>
          </div>
        </section>

        <!-- 5. Privacy Section -->
        <section class="mb-section_gap">
          <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">隐私管理</h2>
          <div class="bg-surface-container-lowest rounded-card overflow-hidden shadow-sm divide-y divide-outline-variant/30">
            <div class="p-6 flex items-center justify-between">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">visibility</span>
                <span class="font-body text-body font-medium text-on-surface">公开个人主页</span>
              </div>
              <label class="relative inline-flex items-center cursor-pointer">
                <input v-model="publicProfile" type="checkbox" class="sr-only apple-toggle" />
                <div class="toggle-bg w-11 h-6 bg-surface-container-highest rounded-full transition-colors duration-200">
                  <div class="toggle-dot w-5 h-5 bg-white rounded-full shadow-sm mt-0.5 ml-0.5 transition-transform duration-200"></div>
                </div>
              </label>
            </div>
            <div class="p-6 flex items-center justify-between">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">person_off</span>
                <span class="font-body text-body font-medium text-on-surface">匿名参与排名</span>
              </div>
              <label class="relative inline-flex items-center cursor-pointer">
                <input v-model="anonymousRanking" type="checkbox" class="sr-only apple-toggle" />
                <div class="toggle-bg w-11 h-6 bg-surface-container-highest rounded-full transition-colors duration-200">
                  <div class="toggle-dot w-5 h-5 bg-white rounded-full shadow-sm mt-0.5 ml-0.5 transition-transform duration-200"></div>
                </div>
              </label>
            </div>
          </div>
        </section>

        <!-- 6. Account Section -->
        <section class="mb-section_gap">
          <h2 class="font-label text-label uppercase text-on-surface-variant mb-3 px-2">账号安全</h2>
          <div class="bg-surface-container-lowest rounded-card overflow-hidden shadow-sm divide-y divide-outline-variant/30">
            <button
              @click="changePassword"
              class="w-full p-6 flex items-center justify-between hover:bg-surface-container/30 transition-colors"
            >
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-on-surface-variant">lock_reset</span>
                <span class="font-body text-body font-medium text-on-surface">修改密码</span>
              </div>
              <span class="material-symbols-outlined text-outline">chevron_right</span>
            </button>
            <button
              @click="logout"
              class="w-full p-6 flex items-center justify-between hover:bg-error/5 group transition-colors"
            >
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-error">logout</span>
                <span class="font-body text-body font-medium text-error">退出登录</span>
              </div>
              <span class="material-symbols-outlined text-error opacity-0 group-hover:opacity-100 transition-opacity">chevron_right</span>
            </button>
          </div>
        </section>

        <!-- Save Button Area -->
        <div class="mt-12 flex flex-col items-center gap-4">
          <button
            @click="saveSettings"
            class="w-full py-4 bg-spark-blue text-white rounded-xl font-body font-semibold text-body shadow-lg hover:opacity-90 active:scale-[0.98] transition-all"
            style="box-shadow: 0 8px 20px rgba(91, 108, 255, 0.25)"
          >
            保存修改
          </button>
          <p class="font-caption text-caption text-on-surface-variant text-center">
            此页面的设置暂不支持保存。
          </p>
        </div>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'
import { auth } from '@/api'
import { useRouter } from 'vue-router'
const router = useRouter()

// Profile
const nickname = ref('Julian Spark')
const email = ref('demo@example.com')

// Learning
const pronunciation = ref('us')
const listeningSpeed = ref(1.0)
const dailyReminder = ref(true)
const reminderTime = ref('20:00')

// Notifications
const emailNotify = ref(true)
const browserPush = ref(false)

// Appearance
const language = ref('zh')
const theme = ref('light')

// Privacy
const publicProfile = ref(true)
const anonymousRanking = ref(false)

function saveSettings() {
  alert('该设置页面尚未接入保存功能')
  console.log('Settings not saved', {
    nickname: nickname.value,
    email: email.value,
    pronunciation: pronunciation.value,
    listeningSpeed: listeningSpeed.value,
    dailyReminder: dailyReminder.value,
    reminderTime: reminderTime.value,
    emailNotify: emailNotify.value,
    browserPush: browserPush.value,
    language: language.value,
    theme: theme.value,
    publicProfile: publicProfile.value,
    anonymousRanking: anonymousRanking.value,
  })
}

function changePassword() {
  alert('修改密码功能尚未开通')
}

function logout() {
  auth.logout()
  router.push('/login')
}
</script>
