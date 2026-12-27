<template>
  <div
    ref="rootRef"
    class="xiaojing"
    :class="[`is-${mood}`, { 'is-speaking': speaking, 'is-compact': compact }]"
    :style="orbStyle"
    role="img"
    :aria-label="label"
  >
    <span class="xiaojing-halo" aria-hidden="true"></span>
    <svg class="xiaojing-svg" viewBox="0 0 220 220" :width="size" :height="size" aria-hidden="true" focusable="false">
      <defs>
        <radialGradient id="xj-orb-gradient" cx="31%" cy="21%" r="82%">
          <stop offset="0%" stop-color="#cabdff" />
          <stop offset="53%" stop-color="#a58df2" />
          <stop offset="100%" stop-color="#8069d9" />
        </radialGradient>
      </defs>
      <ellipse class="xj-shadow" cx="110" cy="183" rx="49" ry="7" />

      <g class="xj-figure">
        <!-- 一体的小圆球：不再使用人偶身体，让任何尺寸下都保持可爱、干净的辨识度。 -->
        <circle class="xj-orb-base" cx="110" cy="105" r="62" />
        <circle class="xj-orb-light" cx="110" cy="105" r="59" />
        <circle class="xj-orb-rim" cx="110" cy="105" r="62" />
        <ellipse class="xj-orb-shine" cx="88" cy="77" rx="24" ry="17" />
        <ellipse class="xj-orb-blush" cx="74" cy="124" rx="12" ry="7" />
        <ellipse class="xj-orb-blush" cx="146" cy="124" rx="12" ry="7" />

        <path class="xj-star-tail" d="M155 55 Q169 40 181 43" />
        <path class="xj-star" d="M166 37 l3.5 7.3 8 .9 -5.9 5.6 1.6 8 -7.2 -3.9 -7.2 3.9 1.6 -8 -5.9 -5.6 8-.9 Z" />

        <g ref="eyeScaleRef" class="xj-eye-scale">
          <g ref="eyeMoveRef" class="xj-eye-move">
            <g class="xj-eye-blink">
              <ellipse class="xj-eye-white" cx="87" cy="102" rx="16" ry="18" />
              <ellipse class="xj-eye-white" cx="133" cy="102" rx="16" ry="18" />
              <g ref="pupilRef" class="xj-pupil">
                <circle class="xj-pupil-iris" cx="89" cy="105" r="9" />
                <circle class="xj-pupil-iris" cx="131" cy="105" r="9" />
                <circle class="xj-pupil-core" cx="89" cy="106" r="5.2" />
                <circle class="xj-pupil-core" cx="131" cy="106" r="5.2" />
                <circle class="xj-eye-glint" cx="85.8" cy="101.3" r="3.1" />
                <circle class="xj-eye-glint" cx="127.8" cy="101.3" r="3.1" />
              </g>
            </g>
          </g>
        </g>

        <path v-if="!speaking" class="xj-mouth" :d="mouthPath" />
        <ellipse v-else class="xj-mouth-open" cx="110" cy="135" rx="7" ry="4.5" />

        <g v-if="mood === 'thinking'" class="xj-thoughts">
          <circle cx="153" cy="74" r="3.2" />
          <circle cx="163" cy="62" r="2.2" />
        </g>
        <g v-if="mood === 'cheer'" class="xj-sparkles">
          <path d="M43 76 l2.4 5.1 5.7.6 -4.2 4 1.1 5.7 -5.1 -2.8 -5.1 2.8 1.1 -5.7 -4.2 -4 5.7-.6 Z" />
          <path d="M174 137 l1.8 3.8 4.2.5 -3.1 2.9.8 4.2 -3.7 -2 -3.7 2 .8 -4.2 -3.1 -2.9 4.2-.5 Z" />
        </g>
        <g v-if="mood === 'resting'" class="xj-zzz">
          <text x="152" y="79">z</text>
          <text x="164" y="66">z</text>
        </g>
      </g>
    </svg>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { calculateGaze } from './gaze.js'

const props = defineProps({
  size: { type: Number, default: 156 },
  state: { type: String, default: 'happy' },
  speaking: { type: Boolean, default: false },
  label: { type: String, default: '小镜正在陪你练习英语' },
  trackPointer: { type: Boolean, default: true },
  pointerRange: { type: Number, default: 1.45 },
})

const rootRef = ref(null)
const eyeScaleRef = ref(null)
const eyeMoveRef = ref(null)
const pupilRef = ref(null)

const MOODS = {
  happy: 'happy', encouraging: 'happy', default: 'happy',
  cheer: 'cheer', celebrating: 'cheer', thinking: 'thinking',
  curious: 'curious', listening: 'curious', sad: 'sad', resting: 'resting',
}
const mood = computed(() => MOODS[props.state] || 'happy')
const compact = computed(() => props.size < 96)
const orbStyle = computed(() => ({ '--orb-size': `${props.size}px` }))
const mouthPath = computed(() => {
  switch (mood.value) {
    case 'sad': return 'M100 137 Q110 128 120 137'
    case 'cheer': return 'M98 131 Q110 145 122 131'
    case 'thinking': return 'M105 135 Q110 139 115 135'
    case 'resting': return 'M104 136 H116'
    default: return 'M99 133 Q110 143 121 133'
  }
})

// 只在鼠标进入小镜自身附近时才改变眼神；页面远处移动不会唤醒动画。
const aim = { x: 0, y: 0, s: 1 }
const current = { x: 0, y: 0, s: 1 }
let raf = 0
let canTrack = false

function writeEyeScale() {
  eyeScaleRef.value?.setAttribute('transform', 'translate(110 102) scale(1) translate(-110 -102)')
}

function tick() {
  current.x += (aim.x - current.x) * 0.16
  current.y += (aim.y - current.y) * 0.16
  current.s += (aim.s - current.s) * 0.2
  eyeMoveRef.value?.setAttribute('transform', `translate(${current.x.toFixed(2)} ${current.y.toFixed(2)})`)
  pupilRef.value?.setAttribute('transform', `translate(${(current.x * 1.3).toFixed(2)} ${(current.y * 1.3).toFixed(2)})`)
  eyeScaleRef.value?.setAttribute('transform', `translate(110 102) scale(${current.s.toFixed(3)}) translate(-110 -102)`)
  const settled = Math.abs(aim.x - current.x) < 0.01 && Math.abs(aim.y - current.y) < 0.01 && Math.abs(aim.s - current.s) < 0.005
  raf = settled ? 0 : requestAnimationFrame(tick)
}

function startLoop() {
  if (!raf) raf = requestAnimationFrame(tick)
}

function resetGaze() {
  if (aim.x === 0 && aim.y === 0 && aim.s === 1 && !raf) return
  aim.x = 0
  aim.y = 0
  aim.s = 1
  startLoop()
}

function onPointerMove(event) {
  if (!canTrack || !rootRef.value) return
  const rect = rootRef.value.getBoundingClientRect()
  if (!rect.width || !rect.height) return
  const gaze = calculateGaze({
    pointerX: event.clientX,
    pointerY: event.clientY,
    centerX: rect.left + rect.width / 2,
    centerY: rect.top + rect.height * 0.47,
    activationRadius: Math.max(rect.width, rect.height) * props.pointerRange,
  })
  if (!gaze.active) return resetGaze()
  aim.x = gaze.x
  aim.y = gaze.y
  aim.s = gaze.scale
  startLoop()
}

function onMotionChange(event) {
  canTrack = props.trackPointer && !event.matches && (window.matchMedia?.('(hover: hover)')?.matches ?? true)
  if (!canTrack) resetGaze()
}

onMounted(() => {
  writeEyeScale()
  const reduce = window.matchMedia?.('(prefers-reduced-motion: reduce)')
  const hover = window.matchMedia?.('(hover: hover)')
  canTrack = props.trackPointer && !reduce?.matches && (hover?.matches ?? true)
  if (canTrack) window.addEventListener('pointermove', onPointerMove, { passive: true })
  reduce?.addEventListener?.('change', onMotionChange)
})

watch(() => props.trackPointer, () => {
  canTrack = props.trackPointer && !(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches) && (window.matchMedia?.('(hover: hover)')?.matches ?? true)
  if (!canTrack) resetGaze()
})

onBeforeUnmount(() => {
  if (raf) cancelAnimationFrame(raf)
  window.removeEventListener('pointermove', onPointerMove)
  window.matchMedia?.('(prefers-reduced-motion: reduce)')?.removeEventListener?.('change', onMotionChange)
})
</script>

<style scoped>
.xiaojing { position: relative; width: var(--orb-size); height: var(--orb-size); isolation: isolate; }
.xiaojing-halo { position: absolute; inset: 4%; z-index: -1; border-radius: 50%; background: radial-gradient(circle, rgba(156,133,244,.28), rgba(232,225,255,.14) 50%, transparent 71%); filter: blur(7px); }
.xiaojing-svg { display: block; width: 100%; height: 100%; overflow: visible; }
.xj-shadow { fill: #d8d1ea; opacity: .48; transform-box: fill-box; transform-origin: center; animation: xj-shadow-breathe 4.6s ease-in-out infinite; }
.xj-orb-base { fill: #8d78e8; }
.xj-orb-light { fill: url('#xj-orb-gradient'); }
.xj-orb-rim { fill: none; stroke: rgba(255,255,255,.72); stroke-width: 3; }
.xj-orb-shine { fill: rgba(255,255,255,.2); transform: rotate(-22deg); transform-origin: center; }
.xj-orb-blush { fill: #f2a7c2; opacity: .56; }
.xj-star { fill: #ffd26b; filter: drop-shadow(0 2px 2px rgba(105,80,190,.18)); }
.xj-star-tail { fill: none; stroke: rgba(255,255,255,.84); stroke-width: 4; stroke-linecap: round; }
.xj-eye-white { fill: #fff; filter: drop-shadow(0 1px 1px rgba(64,47,118,.12)); }
.xj-pupil-iris { fill: #6650bc; }
.xj-pupil-core { fill: #342757; }
.xj-eye-glint { fill: #fff; }
.xj-mouth { fill: none; stroke: #49376f; stroke-width: 2.8; stroke-linecap: round; }
.xj-mouth-open { fill: #49376f; transform-box: fill-box; transform-origin: center; animation: xj-talk .42s ease-in-out infinite alternate; }
.xj-thoughts { fill: #7863d2; animation: xj-dots 1.6s ease-in-out infinite; }
.xj-sparkles { fill: #ffd26b; animation: xj-twinkle 1.8s ease-in-out infinite; }
.xj-zzz { font: 700 14px/1 Inter, 'PingFang SC', sans-serif; fill: #7560c8; opacity: .72; }
.xj-zzz text:last-child { font-size: 10px; opacity: .64; }
.xj-figure, .xj-eye-blink, .xj-thoughts, .xj-sparkles { transform-box: fill-box; transform-origin: center; }
.xj-figure { animation: xj-float 4.6s cubic-bezier(.42,0,.28,1) infinite; }
.xj-eye-blink { animation: xj-blink 5.6s infinite; }
.is-curious .xj-figure { animation: xj-tilt 3.2s ease-in-out infinite; }
.is-cheer .xj-figure { animation: xj-hop .72s cubic-bezier(.2,.8,.35,1) infinite alternate; }
.is-resting .xj-eye-blink { animation: none; transform: scaleY(.11); }
.is-resting .xj-eye-blink .xj-pupil, .is-resting .xj-eye-blink .xj-eye-glint { opacity: 0; }
.is-resting .xj-figure { animation: xj-float 6.4s ease-in-out infinite; }
@keyframes xj-float { 0%,100% { transform: translateY(0) } 50% { transform: translateY(-3.5px) } }
@keyframes xj-shadow-breathe { 0%,100% { transform: scale(1); opacity:.48 } 50% { transform: scale(.84); opacity:.34 } }
@keyframes xj-blink { 0%,45%,49%,100% { transform:scaleY(1) } 46.5% { transform:scaleY(.1) } }
@keyframes xj-tilt { 0%,100% { transform:rotate(0) translateY(0) } 50% { transform:rotate(-5deg) translate(2px,-2px) } }
@keyframes xj-hop { to { transform:translateY(-8px) } }
@keyframes xj-dots { 0%,100% { opacity:.35 } 50% { opacity:.92 } }
@keyframes xj-twinkle { 0%,100% { opacity:.55; transform:scale(.9) } 50% { opacity:1; transform:scale(1.08) } }
@keyframes xj-talk { to { transform:scaleY(.55) } }
@media (prefers-reduced-motion: reduce) { .xj-figure,.xj-eye-blink,.xj-shadow,.xj-thoughts,.xj-sparkles,.xj-mouth-open { animation:none; } }
</style>
