<template>
  <AppLayout>
    <main class="diagnostic-shell">
      <section class="stage-wrap">
        <DigitalHumanCoach ref="digitalHuman" class="diagnostic-avatar-stage" immersive managed :show-header="false" title="小镜 · 英语水平对话评测"
          subtitle="自然聊天 · 自动倾听 · 基于识别文本给出反馈" :narration="''" @error="recover" />
        <header class="stage-header">
          <button aria-label="返回" @click="endSession"><span class="material-symbols-outlined">arrow_back</span></button>
          <div><b>{{ sceneLabel }}</b><small>已完成 {{ state.completedTurns }} 轮 · {{ statusLabel }}</small></div>
          <button aria-label="暂停或继续" @click="togglePause"><span class="material-symbols-outlined">{{ state.status === 'paused' ? 'play_arrow' : 'pause' }}</span></button>
        </header>
        <div class="dialogue-layer">
          <div class="bubbles">
            <div v-if="coachText" class="bubble coach"><small>小镜</small>{{ coachText }}</div>
            <div v-if="userText" class="bubble user"><small>你</small>{{ userText }}</div>
            <div v-if="feedback" class="bubble feedback"><small>本轮提示</small>{{ feedback }}
              <p v-if="suggestion">你可以这样用英语说：<b>{{ suggestion }}</b></p>
            </div>
          </div>
          <div class="status"><span class="material-symbols-outlined">{{ statusIcon }}</span>
            <div v-if="listeningState" class="meter"><i v-for="n in 12" :key="n" :style="{height: barHeight(n)}" /></div>
            <button v-if="state.status === 'arming' && interactionMode === 'guided'" type="button" class="guided-listen" @click="beginGuidedListening"><span class="material-symbols-outlined text-[18px]">mic</span>点击开始回答</button>
            <b v-else>{{ statusHint }}</b>
          </div>
          <details class="fallback"><summary>麦克风有问题？展开文字回答</summary><div><textarea v-model.trim="draft" maxlength="600" rows="2" placeholder="英文或中文都可以"/><button :disabled="!draft || busy" @click="sendText"><span class="material-symbols-outlined">arrow_upward</span></button></div></details>
        </div>
        <div v-if="state.status === 'idle'" class="overlay"><div class="card"><span class="material-symbols-outlined hero">record_voice_over</span><h1>和小镜自然聊几分钟</h1><p>你可以看完小镜的消息再点录音，也可以选择免手自动对话。</p><div class="mode-picker"><button type="button" :class="interactionMode === 'guided' ? 'selected' : ''" @click="interactionMode = 'guided'"><span class="material-symbols-outlined">touch_app</span><b>普通模式</b><small>每轮点一下再回答</small></button><button type="button" :class="interactionMode === 'hands-free' ? 'selected' : ''" @click="interactionMode = 'hands-free'"><span class="material-symbols-outlined">headset_mic</span><b>进阶模式</b><small>小镜说完自动收音</small></button></div><button :disabled="starting" @click="startSession"><span class="material-symbols-outlined">mic</span>{{ starting ? '正在连接…' : interactionMode === 'guided' ? '开始普通对话' : '开始免手对话' }}</button><small>评测基于语音识别后的文字，不是发音音素评分。</small></div></div>
        <div v-else-if="['paused','recoverable_error'].includes(state.status)" class="overlay"><div class="card"><span class="material-symbols-outlined hero">{{ state.status === 'paused' ? 'pause_circle' : 'error' }}</span><h2>{{ state.status === 'paused' ? '对话已暂停' : '这一轮没有处理成功' }}</h2><p>{{ state.error || '继续后，小镜会重新说当前问题。' }}</p><button @click="resumeSession"><span class="material-symbols-outlined">play_arrow</span>继续对话</button><button class="secondary" @click="endSession">结束本次评测</button></div></div>
      </section>
      <aside class="scores"><div v-for="item in scoreItems" :key="item.label"><span>{{ item.label }}</span><b>{{ item.value }}</b></div><p>小镜说话时不会录音，避免扬声器回声被识别。</p></aside>
    </main>
  </AppLayout>
</template>

<script setup>
import { computed, onBeforeUnmount, ref } from 'vue'
import { onBeforeRouteLeave, useRouter } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'
import DigitalHumanCoach from '@/components/DigitalHumanCoach.vue'
import { diagnostic, speech } from '@/api'
import { useVoiceTurnRecorder } from '@/composables/useVoiceTurnRecorder.js'
import { createInitialDiagnosticState, reduceDiagnosticConversation } from '@/integrations/conversation/diagnosticConversationMachine.js'
import { createDiagnosticOpening } from '@/integrations/conversation/diagnosticPresentation.js'
import { shouldAutoListen } from '@/integrations/conversation/interactionMode.js'

const router = useRouter(), digitalHuman = ref(), state = ref(createInitialDiagnosticState())
const coachText = ref(''), userText = ref(''), feedback = ref(''), suggestion = ref(''), draft = ref('')
const scene = ref('daily_communication'), turn = ref(1), cefr = ref('A1'), scores = ref([])
const starting = ref(false), startedAt = Date.now()
const interactionMode = ref('guided')
const sessionId = crypto.randomUUID?.() || `diag_${Date.now()}_${Math.random().toString(36).slice(2)}`
const opening = createDiagnosticOpening()
let playbackId = 0, operationId = 0, pendingComplete = false, finishing = false, disposed = false
const move = event => (state.value = reduceDiagnosticConversation(state.value, event))

const recorder = useVoiceTurnRecorder({
  onAudioReady: processAudio,
  onNoSpeech: noSpeech,
  onError: error => recover(error?.message || '无法使用麦克风，请检查浏览器权限。'),
  onStateChange: value => { if (value === 'recording') move({ type: 'SPEECH_STARTED' }) },
})
const labels = { idle:'等待开始',connecting:'连接数字人',speaking:'小镜正在说',arming:'准备倾听',listening:'等待你开口',recording:'正在听你说',transcribing:'识别语音',thinking:'组织下一问',paused:'已暂停',recoverable_error:'可重试',ended:'已结束' }
const statusLabel = computed(() => labels[state.value.status] || '准备中')
const statusHint = computed(() => ({speaking:'请先听小镜说完',arming:interactionMode.value === 'guided' ? '点击后开始回答' : '正在打开麦克风…',listening:'请开始说话，说完会自动发送',recording:'我在听，说完停顿一下即可',transcribing:'正在识别你的回答…',thinking:'小镜正在理解并准备下一问…'}[state.value.status] || statusLabel.value))
const statusIcon = computed(() => ({speaking:'volume_up',arming:'hearing',listening:'hearing',recording:'graphic_eq',transcribing:'text_snippet',thinking:'auto_awesome'}[state.value.status] || 'radio_button_checked'))
const listeningState = computed(() => ['arming','listening','recording'].includes(state.value.status))
const busy = computed(() => ['connecting','speaking','transcribing','thinking'].includes(state.value.status))
const sceneLabel = computed(() => ({daily_communication:'日常沟通',comprehension:'情景理解',expression:'观点表达',grammar:'语法运用',vocabulary:'词汇运用'}[scene.value] || '英语对话评测'))
const averages = computed(() => {
  if (!scores.value.length) return [0,0,0,0]
  return [0,1,2,3].map(i => Math.round(scores.value.reduce((sum,row) => sum + row[i], 0) / scores.value.length))
})
const scoreItems = computed(() => ['当前估计','沟通','理解','语法','词汇'].map((label,i) => ({ label, value: state.value.completedTurns ? (i ? averages.value[i-1] : cefr.value) : '—' })))
const barHeight = n => `${Math.max(3, Math.round(20 * Math.min(1, recorder.volume.value * 10) * (.25 + Math.abs(Math.sin(n * .8)) * .75)))}px`

async function startSession() {
  if (starting.value) return
  starting.value = true; move({type:'START'})
  try { await Promise.all([recorder.prepare(), digitalHuman.value.start()]); coachText.value = opening.display; const id=++playbackId; move({type:'READY',prompt:opening.spoken,playbackId:id}); await playThenListen(opening.spoken,id) }
  catch (e) { recover(e?.message || '无法启动对话。') } finally { starting.value=false }
}
async function playThenListen(text,id) {
  const op=++operationId
  try {
    const result=await digitalHuman.value.speak(text)
    if (disposed || op!==operationId || result==='interrupted') return
    move({type:'PLAYBACK_FINISHED',playbackId:id})
    if (pendingComplete) { pendingComplete=false; await finish(); return }
    await new Promise(r=>setTimeout(r,350))
    if (disposed || op!==operationId || state.value.status!=='arming') return
    if (shouldAutoListen(interactionMode.value)) await beginGuidedListening()
  } catch(e) { recover(e?.message || '数字人播报失败，请重试。') }
}
async function beginGuidedListening() {
  if (state.value.status !== 'arming') return
  try { await recorder.listen(); move({type:'LISTENING_STARTED'}) }
  catch (e) { recover(e?.message || '无法打开麦克风，请检查浏览器权限。') }
}
async function processAudio(blob) {
  move({type:'AUDIO_READY'})
  try { const result=await speech.sttRecognize(blob,'','auto'); const text=String(result?.transcript || result?.text || '').trim(); if(!text) throw new Error('没有识别到清晰的回答。'); move({type:'ASR_SUCCEEDED',transcript:text}); await evaluate(text) }
  catch(e) { move({type:'ASR_FAILED',message:friendly(e,'语音识别失败，请重试或用文字回答。')}); await recorder.dispose() }
}
async function evaluate(text) {
  const op=++operationId; userText.value=text
  try {
    const result=await diagnostic.conversationTurn({sessionId,sceneId:scene.value,turnInScene:turn.value,completedTurns:state.value.completedTurns,cefrHint:cefr.value,transcript:text})
    if(disposed || op!==operationId) return
    feedback.value=result?.feedback || ''; suggestion.value=result?.englishSuggestion || ''; coachText.value=result?.reply || 'Could you tell me more?'; cefr.value=result?.estimatedCefr || cefr.value
    scores.value.push([result?.communicationScore||0,result?.comprehensionScore||0,result?.grammarScore||0,result?.vocabularyScore||0])
    scene.value=result?.nextSceneId || scene.value; turn.value=result?.turnInScene || 1; pendingComplete=Boolean(result?.assessmentComplete)
    const id=++playbackId; move({type:'TURN_SUCCEEDED',reply:coachText.value,playbackId:id}); await playThenListen(coachText.value,id)
  } catch(e) { move({type:'TURN_FAILED',message:friendly(e,'小镜暂时无法生成下一轮问题。')}); await recorder.dispose() }
}
async function noSpeech() { const id=++playbackId; move({type:'NO_SPEECH',playbackId:id}); if(state.value.status==='paused') return recorder.dispose(); coachText.value=state.value.prompt; await playThenListen(coachText.value,id) }
async function sendText() { const text=draft.value.trim(); if(!text || busy.value)return; draft.value=''; operationId++; digitalHuman.value?.interrupt(); await recorder.dispose(); state.value={...state.value,status:'thinking',effects:[]}; await evaluate(text) }
async function togglePause() { if(['paused','recoverable_error'].includes(state.value.status)) return resumeSession(); operationId++; move({type:'PAUSE'}); digitalHuman.value?.interrupt(); await recorder.pause() }
async function resumeSession() { move({type:'RESUME'}); try { await recorder.prepare(); const prompt=state.value.prompt||opening.spoken; const id=++playbackId; move({type:'READY',prompt,playbackId:id}); await playThenListen(prompt,id) } catch(e){ recover(e?.message||'无法继续对话。') } }
function recover(message) { move({type:'TURN_FAILED',message:String(message)}) }
function friendly(e,fallback) { if(e?.status===500)return `${fallback}（服务端处理失败）`; if(e?.status===503)return 'AI 或语音服务暂时不可用，请稍后再试。'; return e?.message||fallback }
async function endSession() { if(finishing)return; if(state.value.completedTurns>=3)return finish(); await cleanup(); router.push('/dashboard') }
async function finish() {
  if(finishing)return; finishing=true; move({type:'END'}); operationId++; digitalHuman.value?.interrupt(); await recorder.dispose()
  const overall=Math.round(averages.value.reduce((a,b)=>a+b,0)/4)
  try { const result=await diagnostic.submit({correctCount:overall,totalCount:100,durationSeconds:Math.max(1,Math.round((Date.now()-startedAt)/1000))}); localStorage.removeItem('lexical_diagnostic_pending'); const old=JSON.parse(localStorage.getItem('lexical_user')||'{}'); localStorage.setItem('lexical_user',JSON.stringify({...old,cefrLevel:result?.cefrLevel||cefr.value,diagnosticCompleted:true})); await cleanup(); await router.push({name:'diagnostic-result',query:{level:result?.cefrLevel||cefr.value,correct:result?.correctCount??overall,total:result?.totalCount??100,accuracy:result?.accuracy??overall,seconds:Math.max(1,Math.round((Date.now()-startedAt)/1000)),sessionId:result?.sessionId||''}}) }
  catch(e){ finishing=false; state.value={...state.value,status:'recoverable_error',error:friendly(e,'保存结果失败，请重试。'),effects:[]} }
}
async function cleanup(){ operationId++; await recorder.dispose(); digitalHuman.value?.stop('对话已结束') }
onBeforeRouteLeave(cleanup)
onBeforeUnmount(()=>{ disposed=true; move({type:'UNMOUNT'}); cleanup() })
</script>

<style scoped>
.diagnostic-shell{min-height:calc(100vh - 72px);padding:14px;background:radial-gradient(circle at 50% 18%,#fff 0,#f1eef9 48%,#eef7f5 100%)}.stage-wrap{position:relative;box-sizing:border-box;margin:auto;height:min(78vh,840px);min-height:600px;max-width:1180px;padding-top:74px}.diagnostic-avatar-stage{margin:auto;max-width:540px;height:100%}.stage-header{pointer-events:none;position:absolute;inset:0 0 auto;z-index:30;display:flex;align-items:center;justify-content:space-between;padding:13px 20px;color:#5f566c}.stage-header button{pointer-events:auto;display:grid;width:42px;height:42px;place-items:center;border-radius:50%;background:#fff;box-shadow:0 6px 18px #3f32651c}.stage-header div{border-radius:99px;background:#fff;padding:8px 18px;text-align:center;box-shadow:0 6px 18px #3f32651c}.stage-header b,.stage-header small{display:block;font-size:12px}.stage-header small{margin-top:2px;font-size:10px;opacity:.75}.dialogue-layer{pointer-events:none;position:absolute;inset:auto 0 0;z-index:30;display:flex;flex-direction:column;align-items:center;gap:9px;padding:120px 25px 28px;background:linear-gradient(transparent,#000b)}.bubbles{display:flex;width:min(100%,760px);max-height:31vh;flex-direction:column;gap:8px;overflow:hidden}.bubble{max-width:86%;border-radius:18px;padding:10px 14px;font-size:14px;line-height:1.55;box-shadow:0 12px 30px #140f3020;white-space:pre-line}.bubble small{display:block;margin-bottom:3px;color:#725fc4;font-weight:800}.coach{align-self:flex-start;background:#ffff;color:#292536;border-top-left-radius:5px}.user{align-self:flex-end;background:#5a4bb9f2;color:#fff;border-top-right-radius:5px}.user small{color:#ffffffaa}.feedback{background:#f5f2fcf5;color:#5b526b;font-size:12px}.feedback p{margin-top:7px;border-top:1px solid #ddd;padding-top:7px}.status{pointer-events:auto;display:flex;min-height:42px;width:min(100%,760px);align-items:center;justify-content:center;gap:10px;border-radius:99px;background:#100d20ad;padding:8px 15px;color:#fff;backdrop-filter:blur(12px)}.status b{font-size:12px}.guided-listen{display:flex;align-items:center;gap:6px;border-radius:99px;background:#fff;color:#51428d;padding:7px 14px;font-size:12px;font-weight:800}.meter{display:flex;height:20px;flex:1;align-items:flex-end;justify-content:center;gap:4px}.meter i{width:3px;border-radius:9px;background:#a998ff;transition:height 80ms}.fallback{pointer-events:auto;width:min(100%,760px);border-radius:16px;background:#ffff;box-shadow:0 12px 30px #0002}.fallback summary{cursor:pointer;padding:10px 14px;color:#655b73;font-size:12px;font-weight:650}.fallback>div{display:flex;gap:8px;padding:0 10px 10px}.fallback textarea{min-width:0;flex:1;resize:none;border-radius:12px;background:#f7f5fb;padding:9px;font-size:13px}.fallback button{display:grid;width:42px;place-items:center;border-radius:12px;background:#715dc4;color:#fff}.fallback button:disabled{opacity:.4}.overlay{position:absolute;inset:0;z-index:40;display:grid;place-items:center;border-radius:28px;background:#16112a8f;padding:20px;backdrop-filter:blur(6px)}.card{display:flex;width:min(92vw,430px);flex-direction:column;align-items:center;gap:12px;border-radius:26px;background:#ffff;padding:30px;text-align:center;box-shadow:0 28px 80px #140d3240}.hero{font-size:40px;color:#715dc4}.card h1,.card h2{font-size:22px;font-weight:800}.card p{font-size:13px;line-height:1.8;color:#6d6578}.card>button{display:flex;min-height:48px;width:100%;align-items:center;justify-content:center;gap:8px;border-radius:15px;background:#715dc4;color:#fff;font-weight:700}.mode-picker{display:grid;width:100%;grid-template-columns:1fr 1fr;gap:8px}.mode-picker button{display:flex;min-height:96px;flex-direction:column;align-items:flex-start;gap:4px;border:1px solid #e5def1;border-radius:16px;background:#faf9fd;padding:12px;text-align:left;color:#5f566c}.mode-picker button.selected{border-color:#7664ca;background:#f0ecff;color:#544492;box-shadow:inset 0 0 0 1px #7664ca}.mode-picker b{font-size:13px}.mode-picker small{color:inherit;font-size:10px}.card .secondary{background:#efecf7;color:#5e5273}.card small{font-size:10px;color:#92899d}.scores{margin:12px auto 0;display:flex;max-width:1180px;align-items:center;gap:8px;overflow-x:auto}.scores>div{display:flex;min-width:92px;justify-content:space-between;gap:10px;border-radius:14px;background:#fff;padding:10px 12px}.scores span,.scores p{font-size:11px;color:#746b80}.scores b{color:#6653bb}.scores p{margin-left:auto}@media(max-width:640px){.diagnostic-shell{padding:0}.stage-wrap{height:calc(100vh - 64px);min-height:620px;padding-top:0}.diagnostic-avatar-stage{max-width:none}.stage-wrap :deep(.digital-human-coach),.overlay{border-radius:0}.stage-header{padding:20px;color:#fff}.stage-header button{background:#0006;color:#fff;box-shadow:none}.stage-header div{background:#0005;color:#fff;box-shadow:none}.scores{display:none}.dialogue-layer{padding-inline:12px}.bubbles{max-height:35vh}}
@media (min-width: 768px) {
  .stage-wrap {
    display: grid;
    grid-template-columns: minmax(0, 315px) minmax(0, 1fr);
    align-items: start;
    gap: 24px;
    height: auto;
    min-height: 0;
    padding-top: 74px;
  }

  .diagnostic-avatar-stage {
    width: 100%;
    height: auto;
    aspect-ratio: 9 / 16;
    margin: 0;
  }

  .diagnostic-avatar-stage :deep(.digital-human-coach > div) {
    position: absolute;
    inset: 0;
  }

  .dialogue-layer {
    position: static;
    pointer-events: auto;
    min-width: 0;
    min-height: 560px;
    align-items: stretch;
    gap: 12px;
    padding: 20px;
    border: 1px solid #e5def1;
    border-radius: 28px;
    background: #faf9fd;
  }

  .bubbles {
    flex: 1;
    width: 100%;
    max-height: 440px;
    overflow: auto;
  }

  .status, .fallback {
    width: 100%;
    max-width: none;
  }

  .overlay {
    inset: 74px 0 0;
  }
}
</style>
