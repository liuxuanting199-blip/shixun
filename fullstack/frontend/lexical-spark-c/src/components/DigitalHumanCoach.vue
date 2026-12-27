<template>
  <section
    class="digital-human-coach"
    :class="immersive
      ? 'relative h-full min-h-[560px] overflow-hidden rounded-[28px] bg-[#e9e6f4] shadow-[0_24px_70px_rgba(40,28,82,.16)]'
      : 'rounded-[24px] border border-[#e7e0f2] bg-white p-3 shadow-[0_18px_50px_rgba(50,37,94,.09)]'"
  >
    <div v-if="showHeader"
      class="flex items-start justify-between gap-3"
      :class="immersive ? 'absolute inset-x-0 top-0 z-20 bg-gradient-to-b from-black/55 to-transparent p-4 text-white' : 'mb-3 px-1'"
    >
      <div class="min-w-0">
        <p class="truncate text-sm font-bold" :class="immersive ? 'text-white' : 'text-on-surface'">{{ title }}</p>
        <p class="mt-0.5 text-[11px] leading-5" :class="immersive ? 'text-white/75' : 'text-on-surface-variant'">{{ subtitle }}</p>
      </div>
      <span class="shrink-0 rounded-full px-2 py-1 text-[10px] font-semibold backdrop-blur" :class="immersive ? 'bg-black/30 text-white' : ready ? 'bg-emerald-50 text-emerald-700' : 'bg-[#f2eef9] text-primary'">
        {{ ready ? '已就绪' : statusLabel }}
      </span>
    </div>

    <div
      class="relative mx-auto overflow-hidden bg-[#ece9f6]"
      :class="immersive
        ? 'h-full min-h-[560px] w-full'
        : ['aspect-[9/16] w-full rounded-[18px]', compact ? 'max-w-[180px] sm:max-w-[210px] md:max-w-[230px]' : 'max-w-[230px] sm:max-w-[260px] md:max-w-[320px]']"
    >
      <iframe
        v-if="active"
        :id="iframeId"
        :src="iframeUrl"
        title="英语学习数字人"
        class="block h-full w-full border-0"
        allow="microphone; camera; midi; encrypted-media; autoplay"
        @load="handleIframeLoad"
      />

      <div v-else class="flex h-full flex-col items-center justify-center px-6 text-center">
        <div class="mb-4 grid h-16 w-16 place-items-center rounded-2xl bg-white text-3xl shadow-sm">🎙️</div>
        <p class="text-base font-bold text-on-surface">数字人英语对话</p>
        <p class="mt-2 max-w-xs text-xs leading-6 text-on-surface-variant">首次点击并允许麦克风后，整场对话会自动轮流说和听，不需要每句话点击录音。</p>
        <button v-if="!managed" type="button" class="mt-5 rounded-full bg-primary px-6 py-3 text-sm font-semibold text-white shadow-sm disabled:cursor-not-allowed disabled:opacity-40" :disabled="!configured" @click="handleStartClick">
          {{ configured ? startLabel : '数字人未配置' }}
        </button>
      </div>

      <button v-if="active && !managed" type="button" class="absolute right-3 top-16 z-20 grid h-9 w-9 place-items-center rounded-full bg-black/45 text-white backdrop-blur" title="结束数字人" aria-label="结束数字人" @click="stop('已结束')">
        <span class="material-symbols-outlined text-[18px]">close</span>
      </button>

      <button v-if="active && ready && !immersive" type="button" class="absolute bottom-2 left-2 rounded-full bg-white/90 px-3 py-2 text-[11px] font-semibold text-primary shadow backdrop-blur" @click="speak(narration)">
        <span class="inline-flex items-center gap-1"><span class="material-symbols-outlined text-[15px]">volume_up</span>再说一遍</span>
      </button>

      <div v-if="timeoutWarning && active" class="absolute inset-x-3 top-28 z-20 rounded-xl bg-amber-500 px-3 py-2 text-center text-[11px] font-semibold text-white shadow">数字人资源即将因空闲释放。</div>
    </div>

    <p v-if="errorMessage" class="absolute inset-x-3 bottom-3 z-30 rounded-xl bg-rose-50/95 px-3 py-2 text-xs leading-5 text-rose-700 shadow">{{ errorMessage }}</p>
  </section>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import DHIframe from '@bddh/starling-dhiframe'
import { BAIDU_XILING_ORIGIN, buildBaiduDigitalHumanUrl, getMicrophoneCapability, parseBaiduDigitalHumanEvent } from '@/integrations/digital-human/baiduXiling.js'
import { createPlaybackSettlement } from '@/integrations/digital-human/playbackSettlement.js'

const props = defineProps({
  title: { type: String, default: '数字人英语教练' },
  subtitle: { type: String, default: '负责引导和示范，评测仍由语镜完成' },
  startLabel: { type: String, default: '开始数字人引导' },
  narration: { type: String, default: '' },
  speakKey: { type: [String, Number], default: '' },
  compact: { type: Boolean, default: false },
  immersive: { type: Boolean, default: false },
  managed: { type: Boolean, default: false },
  showHeader: { type: Boolean, default: true },
})

const emit = defineEmits(['started', 'ready', 'speaking-started', 'speaking-finished', 'ended', 'error', 'spoken'])
const iframeId = `digital-human-${Math.random().toString(36).slice(2, 9)}`
const token = String(import.meta.env.VITE_BAIDU_DH_TOKEN || '').trim()
const figureId = String(import.meta.env.VITE_BAIDU_DH_FIGURE_ID || '1313713').trim()
const configured = computed(() => Boolean(token && figureId))
const active = ref(false)
const ready = ref(false)
const videoReady = ref(false)
const socketReady = ref(false)
const speaking = ref(false)
const timeoutWarning = ref(false)
const statusLabel = ref(configured.value ? '未启动' : '未配置')
const errorMessage = ref('')
let bridge = null
let pendingNarration = ''
let currentPlayback = null
let readyResolve = null
let readyReject = null
let readyPromise = null

const iframeUrl = computed(() => configured.value ? buildBaiduDigitalHumanUrl({
  token,
  figureId,
  ttsPerson: String(import.meta.env.VITE_BAIDU_DH_TTS_PERSON || 'LITE_Attractive_Girl').trim(),
  backgroundImageUrl: String(import.meta.env.VITE_BAIDU_DH_BACKGROUND_URL || '').trim(),
  showDebugger: String(import.meta.env.VITE_BAIDU_DH_DEBUGGER || 'false') === 'true',
}) : '')

async function start() {
  if (!configured.value) throw new Error('数字人未配置')
  if (active.value) return readyPromise || Promise.resolve()
  const microphone = getMicrophoneCapability()
  if (!microphone.available) throw new Error(microphone.message)
  errorMessage.value = ''
  pendingNarration = props.narration
  statusLabel.value = '连接中'
  active.value = true
  emit('started')
  readyPromise = new Promise((resolve, reject) => {
    readyResolve = resolve
    readyReject = reject
  })
  await nextTick()
  bridge = new DHIframe(iframeId)
  bridge.registerMessageReceived(handleProviderMessage)
  return readyPromise
}

function handleStartClick() {
  start().catch(error => {
    errorMessage.value = error?.message || '数字人启动失败，请稍后重试。'
  })
}

function handleIframeLoad() {
  statusLabel.value = '加载中'
  bridge?.playVideo(true)
}

function finishPlayback(result = 'finished') {
  if (!currentPlayback?.finish(result)) return
  currentPlayback = null
  speaking.value = false
  emit('speaking-finished', result)
}

function failPlayback(error) {
  if (!currentPlayback?.fail(error)) return
  currentPlayback = null
  speaking.value = false
  errorMessage.value = error.message || '数字人播报失败，请稍后重试。'
  emit('error', errorMessage.value)
}

function handleProviderMessage(event) {
  if (event?.origin !== BAIDU_XILING_ORIGIN) return
  const { type, content } = event.data || {}
  if (type === 'rtcState' && content?.action === 'remoteVideoConnected') videoReady.value = true
  if (type === 'wsState') socketReady.value = content?.readyState === 1
  if (!ready.value && videoReady.value && socketReady.value) {
    ready.value = true
    statusLabel.value = '已就绪'
    readyResolve?.()
    readyResolve = null
    readyReject = null
    emit('ready')
    if (pendingNarration) speak(pendingNarration).catch(() => {})
  }

  const message = parseBaiduDigitalHumanEvent(event)
  if (!message) return
  if (message.action === 'DISCONNECT_ALERT') timeoutWarning.value = true
  if (message.action === 'TIMEOUT_EXIT') stop('空闲超时，资源已释放')
  if (message.action === 'FINISHED') finishPlayback('finished')
  if (message.action === 'RENDER_INTERRUPTED') finishPlayback('interrupted')
  if (message.action === 'RENDER_ERROR') failPlayback(new Error('数字人播报失败，请稍后重试。'))
}

async function speak(value) {
  const text = String(value || '').replace(/\s+/g, ' ').trim().slice(0, 900)
  if (!text || !active.value) return 'interrupted'
  pendingNarration = text
  if (!ready.value && readyPromise) await readyPromise
  if (!bridge || !ready.value) return 'interrupted'

  if (currentPlayback) {
    bridge.textRender('<interrupt></interrupt>')
    finishPlayback('interrupted')
  }
  timeoutWarning.value = false
  speaking.value = true
  currentPlayback = createPlaybackSettlement()
  const playback = currentPlayback
  emit('speaking-started', text)
  bridge.textRender(text, (result = {}) => {
    if (result.action === 'FINISHED') finishPlayback('finished')
    if (result.action === 'RENDER_INTERRUPTED') finishPlayback('interrupted')
    if (result.action === 'RENDER_ERROR') failPlayback(new Error('数字人播报失败，请稍后重试。'))
  })
  emit('spoken', text)
  return playback.promise
}

function interrupt() {
  bridge?.textRender('<interrupt></interrupt>')
  finishPlayback('interrupted')
}

function stop(reason = '数字人已结束') {
  interrupt()
  if (bridge) {
    bridge.removeMessageReceived(handleProviderMessage)
    bridge = null
  }
  readyReject?.(new Error(reason))
  readyResolve = null
  readyReject = null
  readyPromise = null
  active.value = false
  ready.value = false
  videoReady.value = false
  socketReady.value = false
  speaking.value = false
  timeoutWarning.value = false
  statusLabel.value = reason
  emit('ended', reason)
}

watch(() => props.speakKey, (next, previous) => {
  if (next !== previous && props.narration) {
    pendingNarration = props.narration
    if (active.value) speak(props.narration).catch(() => {})
  }
})

onBeforeUnmount(() => stop('页面离开，资源已释放'))

defineExpose({ start, stop, speak, interrupt, active, ready })
</script>
