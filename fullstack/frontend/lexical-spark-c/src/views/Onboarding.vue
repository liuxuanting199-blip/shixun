<template>
  <div
    class="min-h-screen w-full flex flex-col bg-gradient-to-b from-primary-fixed/30 to-surface"
  >
    <!-- Top bar: skip -->
    <div class="w-full flex justify-end px-4 sm:px-8 pt-6">
      <button
        type="button"
        class="font-label text-label text-on-surface-variant hover:text-primary transition-colors flex items-center gap-1"
        @click="skip"
      >
        跳过引导
        <span class="material-symbols-outlined text-[18px]">chevron_right</span>
      </button>
    </div>

    <!-- Slide content -->
    <div class="flex-1 flex items-center justify-center px-4 py-6">
      <div class="w-full max-w-[720px]">
        <Transition name="slide" mode="out-in">
          <!-- STEP 0: 性格化推荐 -->
          <section
            v-if="currentStep === 0"
            key="s0"
            class="flex flex-col items-center text-center"
          >
            <XiaojingOrb :size="132" state="happy" class="mb-3" />
            <p class="text-primary text-[12px] font-semibold tracking-[.16em]">你好，我是小镜</p>
            <h2 class="text-[28px] font-bold text-on-surface mt-2">想先进入哪一段英语世界？</h2>
            <p class="mt-2 font-body text-body text-on-surface-variant">
              选 1–3 个就好。我会据此准备你的第一段故事；以后随时能换。
            </p>

            <div class="w-full grid grid-cols-2 sm:grid-cols-3 gap-4 mt-8">
              <button
                v-for="item in interestOptions"
                :key="item.id"
                type="button"
                class="relative rounded-[16px] p-5 h-28 flex flex-col items-start justify-between text-left text-white overflow-hidden transition-transform hover:scale-[1.02]"
                :class="item.gradient"
                @click="toggleInterest(item.id)"
              >
                <span class="material-symbols-outlined text-[26px]">{{ item.icon }}</span>
                <span class="font-h3 text-[17px] font-semibold">{{ item.label }}</span>
                <span
                  v-if="interests.includes(item.id)"
                  class="absolute top-2 right-2 w-6 h-6 rounded-full bg-white/90 flex items-center justify-center"
                >
                  <span class="material-symbols-outlined text-[18px] text-primary"
                    >check</span
                  >
                </span>
              </button>
            </div>
          </section>

          <!-- STEP 1: 学习目标 -->
          <section
            v-else-if="currentStep === 1"
            key="s1"
            class="flex flex-col items-center text-center"
          >
            <XiaojingOrb :size="112" state="curious" class="mb-3" />
            <h2 class="text-[28px] font-bold text-on-surface">第一幕，我会慢慢认识你</h2>
            <p class="mt-2 font-body text-body text-on-surface-variant">
              不是考试。你只要完成一段 2–3 分钟的小剧情，我会悄悄调整难度。
            </p>

            <!-- Daily minutes -->
            <div class="w-full mt-8">
              <p class="font-label text-label text-on-surface-variant text-left mb-3">
                每日学习时长
              </p>
              <div class="grid grid-cols-3 gap-4">
                <button
                  v-for="min in minuteOptions"
                  :key="min"
                  type="button"
                  class="rounded-[16px] p-5 border-[1.5px] transition-colors"
                  :class="dailyMinutes === min
                    ? 'border-primary bg-primary-fixed/30'
                    : 'border-outline-variant bg-surface-container-lowest hover:border-primary/50'"
                  @click="dailyMinutes = min"
                >
                  <span class="block font-h2 text-h2 text-on-surface">{{ min }}</span>
                  <span class="block font-caption text-caption text-on-surface-variant"
                    >分钟</span
                  >
                </button>
              </div>
            </div>

            <!-- CEFR level -->
            <div class="w-full mt-6">
              <div class="rounded-[16px] border border-primary/15 bg-primary-fixed/25 p-4 text-left">
                <p class="font-semibold text-on-surface">你可以用文字，也可以开口回答。</p>
                <p class="mt-1 text-sm text-on-surface-variant">答错也没关系，小镜会先听懂你的意思，再给你更自然的表达。</p>
              </div>
            </div>
          </section>

          <!-- STEP 2: 通知设置 -->
          <section
            v-else-if="currentStep === 2"
            key="s2"
            class="flex flex-col items-center text-center"
          >
            <XiaojingOrb :size="112" state="thinking" class="mb-3" />
            <h2 class="text-[28px] font-bold text-on-surface">保持学习节奏</h2>
            <p class="mt-2 font-body text-body text-on-surface-variant">
              开启提醒，让学习成为习惯
            </p>

            <div class="w-full mt-8 flex flex-col gap-3">
              <!-- Daily reminder -->
              <div
                class="rounded-[16px] bg-surface-container-lowest border border-outline-variant p-5 flex items-center justify-between"
              >
                <div class="text-left">
                  <p class="font-h3 text-[17px] font-semibold text-on-surface">每日提醒</p>
                  <p class="font-caption text-caption text-on-surface-variant">
                    每天定时提醒你学习
                  </p>
                </div>
                <div class="flex items-center gap-3">
                  <input
                    v-if="dailyReminder"
                    v-model="reminderTime"
                    type="time"
                    class="h-10 px-3 rounded-[10px] bg-surface border border-outline-variant text-on-surface font-body text-caption outline-none focus:border-primary"
                  />
                  <button
                    type="button"
                    role="switch"
                    :aria-checked="dailyReminder"
                    class="relative w-12 h-7 rounded-full transition-colors flex-shrink-0"
                    :class="dailyReminder ? 'bg-primary' : 'bg-surface-variant'"
                    @click="dailyReminder = !dailyReminder"
                  >
                    <span
                      class="absolute top-1 left-1 w-5 h-5 rounded-full bg-white shadow transition-transform"
                      :class="dailyReminder ? 'translate-x-5' : ''"
                    ></span>
                  </button>
                </div>
              </div>

              <!-- Achievement notification -->
              <div
                class="rounded-[16px] bg-surface-container-lowest border border-outline-variant p-5 flex items-center justify-between"
              >
                <div class="text-left">
                  <p class="font-h3 text-[17px] font-semibold text-on-surface">成就通知</p>
                  <p class="font-caption text-caption text-on-surface-variant">
                    解锁成就时通知你
                  </p>
                </div>
                <button
                  type="button"
                  role="switch"
                  :aria-checked="achievementNotify"
                  class="relative w-12 h-7 rounded-full transition-colors flex-shrink-0"
                  :class="achievementNotify ? 'bg-primary' : 'bg-surface-variant'"
                  @click="achievementNotify = !achievementNotify"
                >
                  <span
                    class="absolute top-1 left-1 w-5 h-5 rounded-full bg-white shadow transition-transform"
                    :class="achievementNotify ? 'translate-x-5' : ''"
                  ></span>
                </button>
              </div>

              <!-- Weekly report -->
              <div
                class="rounded-[16px] bg-surface-container-lowest border border-outline-variant p-5 flex items-center justify-between"
              >
                <div class="text-left">
                  <p class="font-h3 text-[17px] font-semibold text-on-surface">周报推送</p>
                  <p class="font-caption text-caption text-on-surface-variant">
                    每周推送学习报告
                  </p>
                </div>
                <button
                  type="button"
                  role="switch"
                  :aria-checked="weeklyReport"
                  class="relative w-12 h-7 rounded-full transition-colors flex-shrink-0"
                  :class="weeklyReport ? 'bg-primary' : 'bg-surface-variant'"
                  @click="weeklyReport = !weeklyReport"
                >
                  <span
                    class="absolute top-1 left-1 w-5 h-5 rounded-full bg-white shadow transition-transform"
                    :class="weeklyReport ? 'translate-x-5' : ''"
                  ></span>
                </button>
              </div>
            </div>
          </section>

          <!-- STEP 3: 准备开始 -->
          <section
            v-else
            key="s3"
            class="flex flex-col items-center text-center"
          >
            <XiaojingOrb :size="130" state="cheer" class="mb-3" />
            <h1 class="text-[32px] font-bold text-on-surface">第一段故事准备好了！</h1>
            <p class="mt-2 font-body text-body text-on-surface-variant">
              我们已为你挑选了几个精彩故事，开启你的旅程吧
            </p>

            <div
              class="w-full mt-8 flex gap-4 overflow-x-auto pb-4 snap-x snap-mandatory"
              style="scrollbar-width: thin"
            >
              <article
                v-for="story in recommendedStories"
                :key="story.id"
                class="min-w-[220px] snap-start flex-shrink-0 rounded-[16px] bg-surface-container-lowest border border-outline-variant shadow-[0_8px_30px_rgba(0,0,0,0.06)] overflow-hidden text-left"
              >
                <div
                  class="h-28 flex items-center justify-center text-white"
                  :class="story.gradient"
                >
                  <span class="material-symbols-outlined text-[40px]">{{ story.icon }}</span>
                </div>
                <div class="p-4">
                  <h4 class="font-h3 text-[17px] font-semibold text-on-surface">
                    {{ story.title }}
                  </h4>
                  <p class="font-caption text-caption text-on-surface-variant">
                    {{ story.desc }}
                  </p>
                </div>
              </article>
            </div>

            <button
              type="button"
              class="w-full sm:w-auto px-10 h-14 mt-4 rounded-[16px] bg-primary text-on-primary font-h3 text-[18px] font-semibold shadow-sm transition-transform hover:scale-[1.02]"
              @click="startLearning"
            >
              开始第一次学习
            </button>
            <router-link to="/story-create" class="mt-3 text-sm font-semibold text-primary hover:underline">或者，让小镜按我的想法创作故事</router-link>
          </section>
        </Transition>
      </div>
    </div>

    <!-- Bottom navigation + progress dots -->
    <div class="w-full px-4 sm:px-8 pb-8 flex flex-col items-center gap-6">
      <!-- Progress dots -->
      <div class="flex items-center">
        <template v-for="(_, idx) in totalSteps" :key="idx">
          <button
            type="button"
            class="rounded-full transition-all"
            :class="idx === currentStep
              ? 'w-6 h-2.5 bg-primary'
              : idx < currentStep
                ? 'w-2.5 h-2.5 bg-primary/50'
                : 'w-2.5 h-2.5 bg-surface-variant'"
            :aria-label="`第 ${idx + 1} 步`"
            @click="currentStep = idx"
          ></button>
          <span
            v-if="idx < totalSteps - 1"
            class="w-6 h-0.5 mx-1 rounded-full"
            :class="idx < currentStep ? 'bg-primary/50' : 'bg-surface-variant'"
          ></span>
        </template>
      </div>

      <!-- Nav buttons -->
      <div class="w-full max-w-[720px] flex items-center justify-between">
        <button
          type="button"
          :disabled="currentStep === 0"
          class="h-11 px-6 rounded-[12px] font-label text-label text-on-surface-variant hover:text-primary transition-colors disabled:opacity-0 disabled:pointer-events-none"
          @click="prev"
        >
          上一步
        </button>
        <button
          v-if="currentStep < totalSteps - 1"
          type="button"
          class="h-12 px-8 rounded-[12px] bg-primary text-on-primary font-label text-label shadow-sm transition-transform hover:scale-[1.02]"
          @click="next"
        >
          下一步
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { stories as storiesApi, user as userApi } from '@/api'
import XiaojingOrb from '@/components/xiaojing/XiaojingOrb.vue'

const router = useRouter()

const totalSteps = 4
const currentStep = ref(0)

// Step 1: interests
const interestOptions = [
  { id: 'campus', label: '校园日常', icon: 'school', gradient: 'bg-gradient-to-br from-pink-400 to-rose-400' },
  { id: 'interview', label: '求职面试', icon: 'badge', gradient: 'bg-gradient-to-br from-primary to-primary-fixed-variant' },
  { id: 'work', label: '职场协作', icon: 'groups', gradient: 'bg-gradient-to-br from-violet-500 to-indigo-600' },
  { id: 'travel', label: '旅行与应急', icon: 'luggage', gradient: 'bg-gradient-to-br from-sky-400 to-cyan-500' },
  { id: 'social', label: '日常社交', icon: 'waving_hand', gradient: 'bg-gradient-to-br from-amber-400 to-orange-500' },
  { id: 'world', label: '世界观察', icon: 'public', gradient: 'bg-gradient-to-br from-emerald-400 to-teal-600' },
]
const interests = ref([])
const toggleInterest = (id) => {
  const i = interests.value.indexOf(id)
  if (i === -1) interests.value.push(id)
  else interests.value.splice(i, 1)
}

// Step 2: goals
const minuteOptions = [15, 30, 60]
const dailyMinutes = ref(30)
const level = ref('B1')

// Step 3: notifications
const dailyReminder = ref(true)
const reminderTime = ref('20:00')
const achievementNotify = ref(true)
const weeklyReport = ref(false)

// Step 4: recommended stories
const recommendedStories = ref([])

const next = () => {
  if (currentStep.value < totalSteps - 1) currentStep.value++
}
const prev = () => {
  if (currentStep.value > 0) currentStep.value--
}
const skip = () => {
  router.push('/story-center')
}
const startLearning = async () => {
  try {
    await userApi.updateProfile({
      preferredTags: JSON.stringify(interests.value),
      dailyStudyGoalMinutes: dailyMinutes.value,
      difficultyPreference: level.value,
      dailyReminder: dailyReminder.value,
      reminderTime: reminderTime.value,
      achievementNotify: achievementNotify.value,
      weeklyReport: weeklyReport.value,
    })
    if (recommendedStories.value[0]) {
      router.push(`/story/${recommendedStories.value[0].id}`)
    } else {
      router.push('/story-center')
    }
  } catch {
    router.push('/story-center')
  }
}

const loadRecommendations = async () => {
  const data = await storiesApi.list({ cefrLevel: level.value, pageSize: 3 })
  recommendedStories.value = (data?.list || []).map(story => ({
    id: story.id,
    title: story.titleCn || story.title,
    desc: `${story.category || '综合'} · ${story.cefrLevel || level.value}`,
    icon: 'auto_stories',
    gradient: 'bg-gradient-to-br from-primary to-secondary',
  }))
}

onMounted(() => loadRecommendations().catch(error => {
  console.warn('[Onboarding] recommendations failed', error)
  recommendedStories.value = []
}))
</script>

<style scoped>
.slide-enter-active,
.slide-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.slide-enter-from {
  opacity: 0;
  transform: translateX(24px);
}
.slide-leave-to {
  opacity: 0;
  transform: translateX(-24px);
}
</style>
