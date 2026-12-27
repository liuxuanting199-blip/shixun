<template>
  <AppLayout>
    <main class="profile-edit-page flex-grow w-full px-margin_mobile md:px-margin_desktop py-gutter">
      <div class="max-w-[1180px] mx-auto flex flex-col gap-6 pb-32">
        <!-- Top Nav -->
        <header class="profile-edit-header flex items-center gap-4">
          <button
            class="w-10 h-10 rounded-full bg-surface-container-lowest border border-outline-variant flex items-center justify-center text-on-surface hover:bg-surface-container transition-colors"
            aria-label="返回"
            @click="handleBack"
          >
            <span class="material-symbols-outlined">arrow_back</span>
          </button>
          <h1 class="font-h1 text-h1 text-on-surface">编辑资料</h1>
        </header>

        <!-- Form Card -->
        <form
          class="profile-edit-form bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-6 md:p-8 grid grid-cols-1 lg:grid-cols-[260px_minmax(0,1fr)] gap-x-10 gap-y-7"
          @submit.prevent="handleSave"
        >
          <!-- Avatar -->
          <section class="profile-avatar-panel flex flex-col items-center gap-3 lg:row-span-8 lg:sticky lg:top-8 lg:self-start lg:rounded-2xl lg:border lg:border-primary/10 lg:bg-primary/5 lg:p-7">
            <div class="relative group">
              <div
                class="w-[100px] h-[100px] rounded-full overflow-hidden border-4 border-surface-container-low shadow-md"
              >
                <img
                  alt="Avatar"
                  class="w-full h-full object-cover"
                  :src="form.avatar"
                  v-img-error:avatar
                />
              </div>
              <button
                type="button"
                class="absolute inset-0 rounded-full bg-black/40 opacity-0 group-hover:opacity-100 flex items-center justify-center text-white transition-opacity"
                aria-label="更换头像"
                @click="avatarInput?.click()"
              >
                <span class="material-symbols-outlined">photo_camera</span>
              </button>
            </div>
            <button
              type="button"
              class="font-label text-label text-primary hover:underline"
              @click="avatarInput?.click()"
            >
              更换头像
            </button>
            <input
              ref="avatarInput"
              type="file"
              class="sr-only"
              accept="image/jpeg,image/png,image/webp"
              @change="handleAvatarSelect"
            />
            <p class="text-center text-[11px] leading-5 text-on-surface-variant">支持 JPG、PNG、WebP，最大 5MB</p>
          </section>

          <!-- Nickname -->
          <section class="flex flex-col gap-2">
            <label
              class="font-label text-label text-on-surface-variant flex justify-between"
            >
              <span>昵称</span>
              <span class="text-on-surface-variant">
                {{ form.nickname.length }}/20
              </span>
            </label>
            <input
              v-model="form.nickname"
              maxlength="20"
              type="text"
              class="h-12 px-4 rounded-[14px] border border-outline-variant bg-surface text-on-surface focus:border-primary focus:ring-1 focus:ring-primary outline-none font-body text-body transition-colors"
            />
          </section>

          <!-- Bio -->
          <section class="flex flex-col gap-2">
            <label
              class="font-label text-label text-on-surface-variant flex justify-between"
            >
              <span>个人简介</span>
              <span class="text-on-surface-variant">
                {{ form.bio.length }}/200
              </span>
            </label>
            <textarea
              v-model="form.bio"
              maxlength="200"
              rows="4"
              class="px-4 py-3 rounded-[14px] border border-outline-variant bg-surface text-on-surface focus:border-primary focus:ring-1 focus:ring-primary outline-none font-body text-body resize-none transition-colors"
              placeholder="向其他学习者介绍一下你自己..."
            ></textarea>
          </section>

          <!-- Gender -->
          <section class="flex flex-col gap-3">
            <label class="font-label text-label text-on-surface-variant"
              >性别</label
            >
            <div class="flex gap-3">
              <label
                v-for="opt in genderOptions"
                :key="opt.value"
                class="flex-1 h-12 px-4 rounded-[14px] border flex items-center gap-2 cursor-pointer transition-colors"
                :class="
                  form.gender === opt.value
                    ? 'border-primary bg-primary-fixed/30'
                    : 'border-outline-variant hover:border-primary'
                "
              >
                <input
                  v-model="form.gender"
                  type="radio"
                  :value="opt.value"
                  class="accent-primary"
                />
                <span class="font-body text-body text-on-surface">{{
                  opt.label
                }}</span>
              </label>
            </div>
          </section>

          <!-- Birthday -->
          <section class="flex flex-col gap-2">
            <label class="font-label text-label text-on-surface-variant"
              >生日</label
            >
            <input
              v-model="form.birthday"
              type="date"
              class="h-12 px-4 rounded-[14px] border border-outline-variant bg-surface text-on-surface focus:border-primary focus:ring-1 focus:ring-primary outline-none font-body text-body transition-colors"
            />
          </section>

          <!-- Email (disabled) -->
          <section class="flex flex-col gap-2">
            <label class="font-label text-label text-on-surface-variant"
              >邮箱</label
            >
            <div class="flex items-center gap-3">
              <input
                v-model="form.email"
                type="email"
                disabled
                class="flex-1 h-12 px-4 rounded-[14px] border border-outline-variant bg-surface-container text-on-surface-variant cursor-not-allowed font-body text-body"
              />
              <button
                type="button"
                class="font-label text-label text-primary hover:underline"
                disabled
              >
                请在账户安全中修改
              </button>
            </div>
          </section>

          <!-- Phone -->
          <section class="flex flex-col gap-2">
            <label class="font-label text-label text-on-surface-variant"
              >手机号</label
            >
            <div class="flex items-center gap-3">
              <input
                v-model="form.phone"
                type="tel"
                placeholder="暂未绑定"
                disabled
                class="flex-1 h-12 px-4 rounded-[14px] border border-outline-variant bg-surface-container text-on-surface-variant cursor-not-allowed font-body text-body"
              />
              <button
                type="button"
                class="h-12 px-4 rounded-[14px] border border-primary text-primary font-label text-label hover:bg-primary-fixed transition-colors whitespace-nowrap"
                disabled
              >
                暂未开放
              </button>
            </div>
          </section>

          <!-- Learning Interests (multi-select chips) -->
          <section class="flex flex-col gap-3">
            <label class="font-label text-label text-on-surface-variant"
              >学习目标 (剧情线)</label
            >
            <div class="flex flex-wrap gap-2">
              <button
                v-for="tag in interestTags"
                :key="tag"
                type="button"
                class="rounded-full px-4 py-2 font-label text-label border transition-colors"
                :class="
                  form.interests.includes(tag)
                    ? 'bg-primary text-on-primary border-primary'
                    : 'bg-surface-container-lowest text-on-surface border-outline-variant hover:border-primary'
                "
                @click="toggleInterest(tag)"
              >
                {{ tag }}
              </button>
            </div>
          </section>

          <!-- Daily Goal Slider -->
          <section class="flex flex-col gap-4">
            <div class="flex justify-between items-center">
              <label class="font-label text-label text-on-surface-variant"
                >每日学习目标</label
              >
              <span class="font-h3 text-h3 text-primary">
                {{ form.dailyGoal }} 分钟
              </span>
            </div>
            <input
              v-model.number="form.dailyGoal"
              type="range"
              min="15"
              max="120"
              step="15"
              class="w-full accent-primary"
            />
            <div class="flex justify-between font-caption text-caption text-on-surface-variant">
              <span
                v-for="mark in [15, 30, 45, 60, 90]"
                :key="mark"
                class="flex flex-col items-center gap-1"
                :class="form.dailyGoal >= mark ? 'text-primary' : ''"
              >
                <span class="w-1 h-1 rounded-full bg-current"></span>
                {{ mark }}
              </span>
            </div>
          </section>

          <!-- Weekly learning rhythm -->
          <section class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <label class="flex flex-col gap-2">
              <span class="font-label text-label text-on-surface-variant">每周学习天数</span>
              <select
                v-model.number="form.weeklyGoal"
                class="h-12 px-4 rounded-[14px] border border-outline-variant bg-surface text-on-surface outline-none transition-colors focus:border-primary focus:ring-1 focus:ring-primary"
              >
                <option v-for="day in [3, 4, 5, 6, 7]" :key="day" :value="day">每周 {{ day }} 天</option>
              </select>
            </label>
            <label class="flex flex-col gap-2">
              <span class="font-label text-label text-on-surface-variant">连续学习目标</span>
              <select
                v-model.number="form.streakGoal"
                class="h-12 px-4 rounded-[14px] border border-outline-variant bg-surface text-on-surface outline-none transition-colors focus:border-primary focus:ring-1 focus:ring-primary"
              >
                <option v-for="day in [7, 14, 21, 30, 60]" :key="day" :value="day">连续 {{ day }} 天</option>
              </select>
            </label>
          </section>

          <!-- Difficulty Preference -->
          <section class="flex flex-col gap-3">
            <label class="font-label text-label text-on-surface-variant"
              >难度偏好</label
            >
            <div class="grid grid-cols-3 gap-3">
              <label
                v-for="opt in difficultyOptions"
                :key="opt.value"
                class="h-12 px-4 rounded-[14px] border flex flex-col items-center justify-center cursor-pointer transition-colors"
                :class="
                  form.difficulty === opt.value
                    ? 'border-primary bg-primary-fixed/30'
                    : 'border-outline-variant hover:border-primary'
                "
              >
                <input
                  v-model="form.difficulty"
                  type="radio"
                  :value="opt.value"
                  class="sr-only"
                />
                <span class="font-label text-label text-on-surface">{{
                  opt.label
                }}</span>
                <span
                  class="font-caption text-caption text-on-surface-variant"
                  >{{ opt.desc }}</span
                >
              </label>
            </div>
          </section>

          <!-- AI Grading Switch -->
          <section
            class="flex items-center justify-between p-4 rounded-[14px] bg-surface-container-low border border-outline-variant"
          >
            <div class="flex items-center gap-3">
              <span
                class="w-10 h-10 rounded-[12px] bg-secondary-fixed text-secondary flex items-center justify-center"
              >
                <span class="material-symbols-outlined">auto_awesome</span>
              </span>
              <div>
                <p class="font-label text-label text-on-surface">AI 评分模式</p>
                <p class="font-caption text-caption text-on-surface-variant">
                  AI 可用时自动评分
                </p>
              </div>
            </div>
            <button
              type="button"
              role="switch"
              :aria-checked="form.aiGrading"
              class="relative w-12 h-6 rounded-full transition-colors"
              :class="form.aiGrading ? 'bg-primary' : 'bg-surface-variant'"
              @click="form.aiGrading = !form.aiGrading"
            >
              <span
                class="absolute top-0.5 w-5 h-5 rounded-full bg-white shadow-md transition-transform"
                :class="form.aiGrading ? 'translate-x-6' : 'translate-x-0.5'"
              ></span>
            </button>
          </section>
        </form>
      </div>

      <!-- Sticky Save Bar -->
      <div
        class="fixed bottom-0 left-0 right-0 z-30 bg-surface-container-lowest/95 backdrop-blur-md border-t border-outline-variant p-4 flex gap-3 md:rounded-[20px] md:bottom-5 md:left-1/2 md:-translate-x-1/2 md:w-[min(780px,calc(100%-48px))] md:border md:shadow-ambient"
      >
        <button
          type="button"
          class="h-12 px-6 text-on-surface-variant hover:text-on-surface font-label text-label transition-colors"
          @click="handleBack"
        >
          取消
        </button>
        <button
          type="button"
          class="flex-1 h-12 bg-primary text-on-primary rounded-[14px] font-label text-label hover:bg-primary-fixed-dim transition-colors shadow-ambient"
          :disabled="saving"
          @click="handleSave"
        >
          {{ saving ? '保存中…' : '保存修改' }}
        </button>
      </div>

      <!-- Unsaved Changes Warning Modal -->
      <transition
        enter-active-class="transition-opacity duration-200"
        enter-from-class="opacity-0"
        enter-to-class="opacity-100"
      >
        <div
          v-if="showWarningModal"
          class="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4"
          @click.self="showWarningModal = false"
        >
          <div
            class="bg-surface-container-lowest rounded-[24px] p-8 max-w-md w-full flex flex-col gap-6 shadow-ambient"
          >
            <div class="flex flex-col items-center text-center gap-3">
              <div
                class="w-16 h-16 rounded-full bg-error-container text-error flex items-center justify-center"
              >
                <span class="material-symbols-outlined text-3xl">warning</span>
              </div>
              <h3 class="font-h3 text-h3 text-on-surface">你有未保存的修改</h3>
              <p class="font-body text-body text-on-surface-variant">
                确定离开吗?未保存的修改将会丢失。
              </p>
            </div>
            <div class="flex gap-3">
              <button
                class="flex-1 h-12 rounded-[14px] border border-outline-variant bg-surface-container-lowest font-label text-label text-on-surface hover:bg-surface-container transition-colors"
                @click="showWarningModal = false"
              >
                取消
              </button>
              <button
                class="flex-1 h-12 rounded-[14px] bg-error text-on-error font-label text-label hover:bg-error/90 transition-colors shadow-sm"
                @click="confirmLeave"
              >
                确定离开
              </button>
            </div>
          </div>
        </div>
      </transition>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'
import { auth, user } from '@/api'

const router = useRouter()

const initialForm = {
  avatar: '',
  nickname: '',
  bio: '',
  gender: 'prefer_not',
  birthday: '',
  email: '',
  phone: '',
  interests: [],
  dailyGoal: 30,
  weeklyGoal: 5,
  streakGoal: 7,
  difficulty: 'auto',
  aiGrading: true,
}

const form = reactive({ ...initialForm })

const showWarningModal = ref(false)
const saving = ref(false)
const avatarInput = ref(null)
const avatarFile = ref(null)
let avatarPreviewUrl = ''

const genderOptions = [
  { value: 'male', label: '男' },
  { value: 'female', label: '女' },
  { value: 'prefer_not', label: '不便透露' },
]

const difficultyOptions = [
  { value: 'auto', label: '自动', desc: 'AI 推荐' },
  { value: 'progressive', label: '进阶', desc: '逐步提升' },
  { value: 'conservative', label: '保守', desc: '巩固基础' },
]

const interestTags = [
  '校园恋爱',
  '商务职场',
  '科幻冒险',
  '悬疑探案',
  '历史文化',
  '日常生活',
]

const isDirty = () => {
  return JSON.stringify(form) !== JSON.stringify(initialForm)
}

const toggleInterest = (tag) => {
  const idx = form.interests.indexOf(tag)
  if (idx > -1) form.interests.splice(idx, 1)
  else form.interests.push(tag)
}

const handleAvatarSelect = (event) => {
  const [file] = event.target.files || []
  event.target.value = ''
  if (!file) return
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    alert('请选择 JPG、PNG 或 WebP 格式的头像图片')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    alert('头像图片不能超过 5MB')
    return
  }
  if (avatarPreviewUrl) URL.revokeObjectURL(avatarPreviewUrl)
  avatarPreviewUrl = URL.createObjectURL(file)
  avatarFile.value = file
  form.avatar = avatarPreviewUrl
}

const updateCachedAvatar = (avatarUrl) => {
  try {
    const cached = JSON.parse(localStorage.getItem('lexical_user') || '{}')
    localStorage.setItem('lexical_user', JSON.stringify({ ...cached, avatarUrl }))
    window.dispatchEvent(new Event('lexical-user-updated'))
  } catch (_) {
    // The profile endpoint remains the source of truth if local storage is unavailable.
  }
}

const handleSave = async () => {
  if (saving.value) return
  saving.value = true
  try {
    if (avatarFile.value) {
      const result = await user.uploadAvatar(avatarFile.value)
      form.avatar = result.avatarUrl
      avatarFile.value = null
      if (avatarPreviewUrl) {
        URL.revokeObjectURL(avatarPreviewUrl)
        avatarPreviewUrl = ''
      }
      updateCachedAvatar(form.avatar)
    }
    await user.updateProfile({
      displayName: form.nickname.trim(),
      bio: form.bio.trim(),
      gender: form.gender,
      birthday: form.birthday || null,
      dailyStudyGoalMinutes: form.dailyGoal,
      weeklyStudyGoalDays: form.weeklyGoal,
      streakGoalDays: form.streakGoal,
      preferredTags: JSON.stringify(form.interests),
      difficultyPreference: form.difficulty,
      aiGradingEnabled: form.aiGrading,
    }, { clearBirthday: Boolean(initialForm.birthday && !form.birthday) })
    Object.assign(initialForm, JSON.parse(JSON.stringify(form)))
    router.push('/profile')
  } catch (error) {
    alert(error.message || '保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

const handleBack = () => {
  if (isDirty()) {
    showWarningModal.value = true
  } else {
    router.back()
  }
}

const confirmLeave = () => {
  showWarningModal.value = false
  router.back()
}

onMounted(async () => {
  try {
    const [account, profile] = await Promise.all([auth.me(), user.profile()])
    let interests = []
    try {
      interests = profile?.preferredTags ? JSON.parse(profile.preferredTags) : []
    } catch (_) {
      interests = []
    }
    const loaded = {
      avatar: account?.avatarUrl || '',
      nickname: profile?.displayName || account?.username || '',
      bio: profile?.bio || '',
      gender: profile?.gender || 'prefer_not',
      birthday: profile?.birthday || '',
      email: account?.email || '',
      phone: '',
      interests: Array.isArray(interests) ? interests : [],
      dailyGoal: profile?.dailyStudyGoalMinutes || 30,
      weeklyGoal: profile?.weeklyStudyGoalDays || 5,
      streakGoal: profile?.streakGoalDays || 7,
      difficulty: profile?.difficultyPreference || 'auto',
      aiGrading: profile?.aiGradingEnabled ?? true,
    }
    Object.assign(initialForm, JSON.parse(JSON.stringify(loaded)))
    Object.assign(form, JSON.parse(JSON.stringify(loaded)))
  } catch (error) {
    alert(error.message || '资料加载失败')
  }
})

onBeforeUnmount(() => {
  if (avatarPreviewUrl) URL.revokeObjectURL(avatarPreviewUrl)
})
</script>

<style scoped>
.profile-edit-page {
  background:
    radial-gradient(circle at 8% 0%, rgba(125, 102, 223, .10), transparent 30rem),
    linear-gradient(180deg, rgba(248, 247, 255, .7), transparent 34rem);
}
.profile-edit-header {
  min-height: 72px;
}
.profile-edit-form > section {
  animation: profile-field-in .38s ease both;
}
.profile-edit-form > section:nth-child(2) { animation-delay: .04s; }
.profile-edit-form > section:nth-child(3) { animation-delay: .08s; }
.profile-edit-form > section:nth-child(4) { animation-delay: .12s; }
.profile-edit-form > section:nth-child(5) { animation-delay: .16s; }
@keyframes profile-field-in {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
@media (min-width: 1024px) {
  .profile-edit-form > section:not(.profile-avatar-panel) {
    max-width: 720px;
  }
}
</style>
