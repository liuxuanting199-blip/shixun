<template>
  <StudioLayout>
    <main class="mx-auto max-w-page_max_width px-4 pb-12 pt-6 sm:px-6 lg:px-10 lg:pt-8">
      <header class="mb-8 flex flex-col justify-between gap-5 sm:flex-row sm:items-end">
        <div>
          <p class="mb-2 text-label font-semibold text-primary">AI 运行配置</p>
          <h1 class="text-[30px] font-bold tracking-tight text-on-surface">AI 监控</h1>
          <p class="mt-2 max-w-3xl text-body leading-7 text-on-surface-variant">
            配置状态不等于真实可用。点击连通性检测后，后端会发送最小聊天请求并检查 RAG、Elasticsearch 与 Milvus。
          </p>
        </div>
        <div class="flex flex-wrap gap-2">
          <button class="monitor-secondary" :disabled="loading" @click="load">刷新配置</button>
          <button class="monitor-primary" :disabled="probing" @click="probe">{{ probing ? '检测中…' : '运行连通性检测' }}</button>
        </div>
      </header>

      <div v-if="error" class="mb-6 rounded-card border border-error/25 bg-error-container/50 px-5 py-4 text-error">{{ error }}</div>

      <section v-if="probeResult.checkedAt" class="mb-6 rounded-card border border-outline/35 bg-surface p-5 card-shadow">
        <div class="flex flex-wrap items-center justify-between gap-3">
          <div><p class="text-caption font-semibold text-on-surface">最近一次真实检测</p><p class="mt-1 text-[11px] text-on-surface-variant">{{ checkedAt }}</p></div>
          <div class="flex flex-wrap gap-2 text-[11px] font-bold">
            <span :class="probeResult.chatReachable ? 'probe-ok' : 'probe-bad'">聊天模型：{{ probeResult.chatReachable ? '可达' : '失败' }}</span>
            <span :class="probeResult.ragStatus === 'ok' ? 'probe-ok' : 'probe-bad'">RAG：{{ probeResult.ragStatus || '未检测' }}</span>
            <span class="rounded-full bg-primary-fixed px-3 py-1.5 text-primary">聊天延迟：{{ probeResult.chatLatencyMs ?? '—' }} ms</span>
          </div>
        </div>
        <p v-if="probeResult.chatErrorType" class="mt-3 text-xs text-error">聊天错误类型：{{ probeResult.chatErrorType }}</p>
      </section>

      <section class="grid gap-5 md:grid-cols-2 xl:grid-cols-4">
        <article v-for="item in serviceCards" :key="item.label" class="rounded-card border border-outline/35 bg-surface p-5 card-shadow">
          <div class="mb-5 flex items-center justify-between">
            <span class="material-symbols-outlined rounded-xl bg-primary-fixed p-2 text-primary">{{ item.icon }}</span>
            <span :class="item.ready ? 'bg-tertiary-fixed text-on-tertiary-container' : 'bg-surface-container-high text-on-surface-variant'" class="rounded-full px-2.5 py-1 text-[11px] font-bold">{{ item.ready ? '已配置' : '未配置' }}</span>
          </div>
          <p class="text-caption text-on-surface-variant">{{ item.label }}</p>
          <p class="mt-2 break-all text-body font-bold text-on-surface">{{ loading ? '—' : item.value }}</p>
        </article>
      </section>

      <section class="mt-7 grid gap-6 xl:grid-cols-5">
        <article class="rounded-card border border-outline/35 bg-surface p-6 card-shadow xl:col-span-3">
          <h2 class="text-section-title text-on-surface">近 7 天额度使用</h2>
          <p class="mt-1 text-caption text-on-surface-variant">来自 ai_quota_usage，按功能汇总真实扣减单位。</p>
          <div v-if="!loading && !features.length" class="empty-state mt-6">尚未产生 AI 额度使用记录。</div>
          <div v-else class="mt-6 space-y-4">
            <div v-for="feature in features" :key="feature.key" class="grid grid-cols-[100px_1fr_56px] items-center gap-3 sm:grid-cols-[130px_1fr_70px]">
              <span class="truncate text-caption font-medium text-on-surface">{{ feature.label }}</span>
              <div class="h-2 overflow-hidden rounded-full bg-surface-container-low"><div class="h-full rounded-full bg-gradient-to-r from-primary to-secondary" :style="{ width: feature.width + '%' }" /></div>
              <strong class="text-right text-caption text-primary">{{ feature.value }}</strong>
            </div>
          </div>
        </article>
        <article class="rounded-card border border-outline/35 bg-surface p-6 card-shadow xl:col-span-2">
          <h2 class="text-section-title text-on-surface">如何判断</h2>
          <ul class="mt-4 space-y-3 text-caption leading-6 text-on-surface-variant">
            <li>“已配置”仅说明环境变量和客户端已经装配。</li>
            <li>“聊天模型可达”才代表最小模型请求真实返回。</li>
            <li>RAG 为 ok 时，Elasticsearch 与 Milvus 均已通过健康检查。</li>
            <li>用户请求失败时，可用页面显示的请求编号关联后端日志。</li>
          </ul>
        </article>
      </section>
    </main>
  </StudioLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import StudioLayout from '@/components/layout/StudioLayout.vue'
import { ai, operations } from '@/api'

const loading = ref(false)
const probing = ref(false)
const error = ref('')
const status = ref({})
const probeResult = ref({})
const metric = ref({ aiByFeature: {} })
const serviceCards = computed(() => [
  { label: '聊天模型', icon: 'psychology', value: status.value.chatModel || '未配置', ready: Boolean(status.value.chatClientAvailable) },
  { label: '模型提供商', icon: 'hub', value: status.value.chatProvider || '未配置', ready: Boolean(status.value.chatClientAvailable) },
  { label: '聊天服务地址', icon: 'lan', value: status.value.chatBaseHost || '未配置', ready: Boolean(status.value.chatClientAvailable) },
  { label: 'RAG 服务', icon: 'account_tree', value: status.value.ragBaseHost || '未配置', ready: Boolean(status.value.ragServiceConfigured) },
])
const featureNames = {
  writing_ai: '写作评测', speaking_ai: '口语建议', reading_ai: '阅读洞察',
  listening_ai: '听力建议', assistant_ai: '小镜问答', story_ai: '故事生成', story_turn_ai: '故事互动',
}
const features = computed(() => {
  const entries = Object.entries(metric.value.aiByFeature || {})
  const max = Math.max(1, ...entries.map(([, value]) => Number(value || 0)))
  return entries.map(([key, value]) => ({
    key, label: featureNames[key] || key, value: Number(value || 0),
    width: Math.max(3, Math.round(Number(value || 0) / max * 100)),
  }))
})
const checkedAt = computed(() => probeResult.value.checkedAt ? new Date(probeResult.value.checkedAt).toLocaleString('zh-CN') : '—')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [aiStatus, metrics] = await Promise.all([ai.status(), operations.metrics({ days: 7 })])
    status.value = aiStatus || {}
    metric.value = metrics || { aiByFeature: {} }
  } catch (e) {
    error.value = e?.message || 'AI 运行信息加载失败，请检查后端服务。'
  } finally {
    loading.value = false
  }
}

async function probe() {
  probing.value = true
  error.value = ''
  try {
    probeResult.value = await ai.probe()
  } catch (e) {
    error.value = e?.message || '连通性检测失败，请根据请求编号检查后端日志。'
  } finally {
    probing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.empty-state { @apply rounded-xl border border-dashed border-outline-variant bg-surface-container-low px-5 py-10 text-center text-caption text-on-surface-variant; }
.monitor-primary { @apply rounded-button bg-primary px-4 py-2 text-caption font-semibold text-white disabled:opacity-50; }
.monitor-secondary { @apply rounded-button border border-outline-variant bg-surface px-4 py-2 text-caption font-semibold text-on-surface hover:bg-primary-fixed disabled:opacity-50; }
.probe-ok { @apply rounded-full bg-tertiary-fixed px-3 py-1.5 text-on-tertiary-container; }
.probe-bad { @apply rounded-full bg-error-container px-3 py-1.5 text-error; }
</style>
