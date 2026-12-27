<template>
  <AppLayout>
    <AiQuotaDialog :visible="showQuotaDialog" :message="quotaMessage" @close="showQuotaDialog = false" @upgrade="router.push('/membership')" />
    <div v-if="loading" class="flex items-center justify-center min-h-[60vh]">
      <div class="text-on-surface-variant">加载中...</div>
    </div>

    <div v-else class="writing-page">
      <header class="flex items-center justify-between mb-6">
        <div class="flex items-center gap-3">
          <button
            class="w-10 h-10 rounded-full flex items-center justify-center hover:bg-surface-container"
            @click="goBack"
          >
            <span class="material-symbols-outlined">arrow_back</span>
          </button>
          <div>
            <h1 class="font-h2 text-h2 text-on-surface">写作工坊</h1>
            <p class="font-caption text-caption text-on-surface-variant">
              基础检查在浏览器本地完成，AI 深度评测提供内容与语言反馈
            </p>
          </div>
        </div>
      </header>

      <section v-if="basicResult && aiResult" class="mb-6 rounded-[24px] bg-surface-container-lowest p-6 shadow-sm" aria-live="polite">
        <h2 class="font-h3 text-h3 text-on-surface">基础检查与 AI 深度评测对比</h2>
        <p v-if="basicText !== aiText" class="mt-3 text-sm text-error">两次提交的作文内容不同，无法直接对比。请对同一版本分别运行两种评测。</p>
        <template v-else>
          <p class="mt-2 text-sm text-on-surface-variant">两项结果基于同一篇作文，但检查方式不同，不能直接比较分数。</p>
          <p v-if="text !== basicText" class="mt-2 text-sm text-primary">编辑区已修改，以下对比对应之前提交的版本。</p>
          <div class="mt-4 grid grid-cols-1 md:grid-cols-2 gap-3 text-sm">
            <div class="rounded-[12px] bg-surface p-4"><strong>基础检查 · 规则统计</strong><p class="mt-2">英文词数 {{ basicResult.stats?.wordCount ?? 0 }}，句数 {{ basicResult.stats?.sentenceCount ?? 0 }}，等级建议 {{ basicResult.targetWordCount }} 词。</p><p class="mt-2 text-on-surface-variant">不判断语法、切题和内容质量，不提供作文分数。</p></div>
            <div class="rounded-[12px] bg-primary-fixed/20 p-4"><strong>AI 深度评测 · 内容与语言</strong><p class="mt-2">总分 {{ aiResult.scores?.total ?? '—' }}/100</p><p class="mt-2 text-on-surface-variant whitespace-pre-wrap">{{ aiResult.summary || '暂无总结' }}</p></div>
          </div>
        </template>
      </section>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div>
          <section v-if="chapter" class="bg-surface-container-lowest rounded-[24px] p-6 sm:p-8 shadow-sm mb-4">
            <div class="flex items-center gap-2 mb-3">
              <span class="material-symbols-outlined text-primary">menu_book</span>
              <span class="font-label text-label text-on-surface-variant">{{ chapter.title }}</span>
            </div>
            <h2 class="font-h3 text-h3 text-on-surface mb-3">写作题目</h2>
            <div class="bg-primary-fixed/30 rounded-[12px] p-4 text-on-surface">
              <p class="font-body text-body">
                {{ learnerPrompt }}
              </p>
            </div>
          </section>

          <section class="bg-surface-container-lowest rounded-[24px] p-6 sm:p-8 shadow-sm">
            <div class="flex items-center justify-between mb-3">
              <h3 class="font-h3 text-h3 text-on-surface">你的写作</h3>
              <span class="font-caption text-caption text-on-surface-variant">
                {{ wordCount }} 词 · {{ charCount }} 字符
              </span>
            </div>
            <textarea
              v-model="text"
              class="w-full h-64 p-4 rounded-[12px] bg-surface border border-outline-variant outline-none focus:border-primary focus:ring-2 focus:ring-primary/20 resize-none font-body text-body"
              placeholder="Start writing here... 用英语写下你的想法。"
            ></textarea>
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-2 mt-4">
              <button
                @click="submitBasicEvaluation"
                :disabled="!text.trim() || evaluating || basicEvaluating"
                class="h-12 rounded-[12px] bg-primary text-on-primary font-medium transition-all hover:opacity-90 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                <span class="material-symbols-outlined">fact_check</span>
                {{ basicEvaluating ? '基础检查中...' : '基础检查（不使用 AI）' }}
              </button>
              <button
                @click="submitEvaluation"
                :disabled="!text.trim() || evaluating || basicEvaluating"
                class="h-12 rounded-[12px] border border-primary text-primary font-medium transition-all hover:bg-primary-fixed/30 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                <span class="material-symbols-outlined">auto_awesome</span>
                {{ evaluating ? 'AI 评测中...' : 'AI 深度评分（可选）' }}
              </button>
            </div>
            <button :disabled="evaluating || basicEvaluating" @click="text = ''; result = null; resultText = ''; basicResult = null; aiResult = null; basicText = ''; aiText = ''; streamRaw = ''" class="mt-3 text-sm text-on-surface-variant hover:text-primary">清空作文</button>
          </section>
        </div>

        <div>
          <!-- 评测加载中 -->
          <section v-if="evaluating" class="bg-surface-container-lowest rounded-[24px] p-6 sm:p-8 shadow-sm">
            <div class="text-center text-on-surface-variant py-8">
              <div class="w-12 h-12 border-3 border-primary border-t-transparent rounded-full animate-spin mx-auto mb-4"></div>
              <p class="font-body text-body">AI 正在流式评测...</p>
              <p v-if="streamPreview" class="mt-5 text-left whitespace-pre-wrap leading-7 text-on-surface bg-surface rounded-[12px] p-4">
                {{ streamPreview }}<span class="stream-caret">▋</span>
              </p>
            </div>
          </section>

          <section v-else-if="result?.assessmentType === 'basic_rule_based'" class="bg-surface-container-lowest rounded-[24px] p-6 sm:p-8 shadow-sm space-y-5" aria-live="polite">
            <h3 class="font-h3 text-h3 text-on-surface">基础写作检查</h3>
            <p class="text-sm leading-7 text-on-surface-variant">{{ result.summary }}</p>
            <p v-if="resultText !== text" class="text-sm text-primary">作文已修改，以下结果对应上次提交的内容，请重新检查。</p>
            <div class="grid grid-cols-2 gap-3 text-sm">
              <div class="bg-surface rounded-[12px] p-3">英文词数：<strong>{{ result.stats?.wordCount ?? 0 }}</strong></div>
              <div class="bg-surface rounded-[12px] p-3">句数：<strong>{{ result.stats?.sentenceCount ?? 0 }}</strong></div>
              <div class="bg-surface rounded-[12px] p-3">不同词数：<strong>{{ result.stats?.uniqueWords ?? 0 }}</strong></div>
              <div class="bg-surface rounded-[12px] p-3">等级建议词数：<strong>{{ result.targetWordCount }}</strong></div>
              <div class="bg-surface rounded-[12px] p-3">段落数：<strong>{{ result.stats?.paragraphs ?? 0 }}</strong></div>
              <div class="bg-surface rounded-[12px] p-3">平均每句词数：<strong>{{ result.stats?.averageSentenceWords ?? 0 }}</strong></div>
              <div class="bg-surface rounded-[12px] p-3">最长句词数：<strong>{{ result.stats?.longestSentenceWords ?? 0 }}</strong></div>
              <div class="bg-surface rounded-[12px] p-3">连接词出现：<strong>{{ result.stats?.connectorCount ?? 0 }}</strong> 次</div>
            </div>
            <p v-if="result.stats?.connectors?.length" class="text-sm text-on-surface-variant">检测到的连接词：{{ result.stats.connectors.join('、') }}。出现次数不代表逻辑质量。</p>
            <div v-if="result.findings?.length">
              <h4 class="font-semibold mb-2">具体检查提示</h4>
              <ul class="space-y-3 text-sm">
                <li v-for="(finding, idx) in result.findings" :key="idx" class="rounded-[12px] bg-surface p-3">
                  <strong>{{ finding.type }}</strong><p class="mt-1 whitespace-pre-wrap break-words text-on-surface">{{ finding.original }}</p><p class="mt-1 text-on-surface-variant">{{ finding.tip }}</p>
                </li>
              </ul>
              <p v-if="result.findingsTotal > result.findings.length" class="mt-2 text-xs text-on-surface-variant">共 {{ result.findingsTotal }} 条提示，当前展示前 {{ result.findings.length }} 条。</p>
            </div>
            <p v-else class="text-sm text-on-surface-variant">未发现本地规则覆盖的明显书写问题；这不代表文章没有语法或内容问题。</p>
            <div v-if="result.issues?.length"><h4 class="font-semibold mb-2">可以检查的地方</h4><ul class="list-disc pl-5 space-y-1 text-sm text-on-surface-variant"><li v-for="(issue, idx) in result.issues" :key="idx">{{ issue }}</li></ul></div>
            <div v-if="result.suggestions?.length"><h4 class="font-semibold mb-2">下一步建议</h4><ul class="list-disc pl-5 space-y-1 text-sm text-on-surface-variant"><li v-for="(suggestion, idx) in result.suggestions" :key="idx">{{ suggestion }}</li></ul></div>
          </section>

          <!-- 无结果 -->
          <section v-else-if="!result || !result.scores" class="bg-surface-container-lowest rounded-[24px] p-6 sm:p-8 shadow-sm">
            <div class="text-center text-on-surface-variant py-12">
              <span class="material-symbols-outlined text-6xl text-outline-variant">rate_review</span>
              <p class="mt-4 font-body text-body">先进行基础检查；需要语法、切题程度与表达建议时，可选择 AI 深度评测。</p>

            </div>
          </section>

          <!-- 评测结果 -->
          <section v-else class="bg-surface-container-lowest rounded-[24px] p-6 sm:p-8 shadow-sm space-y-6">
            <p v-if="resultText !== text" class="text-sm text-primary">作文已修改，以下结果对应上次提交的内容，请重新评测。</p>
            <div class="text-center">
              <div class="font-display text-display text-primary mb-1">
                {{ result.scores.total || result.total || 0 }}
              </div>
              <div class="font-caption text-caption text-on-surface-variant">总分 100</div>
              <div class="mt-3 inline-flex items-center gap-2 px-4 py-2 rounded-full bg-primary-fixed text-on-primary-fixed">
                <span class="font-bold">CEFR {{ result.cefrLevel || 'B1' }}</span>
              </div>
            </div>

            <div v-if="result.summary" class="bg-primary-fixed/20 rounded-[12px] p-4 text-sm leading-7 text-on-surface">
              {{ result.summary }}
            </div>

            <div>
              <h4 class="font-label text-label text-on-surface mb-3">分项评分</h4>
              <div class="space-y-3">
                <div>
                  <div class="flex items-center justify-between mb-1">
                    <span class="font-caption text-caption text-on-surface-variant">语法准确度</span>
                    <span class="font-label text-label text-on-surface font-bold">{{ result.scores.grammar }}/100</span>
                  </div>
                  <div class="w-full h-2 bg-surface-variant rounded-full overflow-hidden">
                    <div class="h-full transition-all" :style="{ width: result.scores.grammar + '%', backgroundColor: '#22c55e' }"></div>
                  </div>
                </div>
                <div>
                  <div class="flex items-center justify-between mb-1">
                    <span class="font-caption text-caption text-on-surface-variant">词汇丰富度</span>
                    <span class="font-label text-label text-on-surface font-bold">{{ result.scores.vocabulary }}/100</span>
                  </div>
                  <div class="w-full h-2 bg-surface-variant rounded-full overflow-hidden">
                    <div class="h-full transition-all" :style="{ width: result.scores.vocabulary + '%', backgroundColor: '#8879e1' }"></div>
                  </div>
                </div>
                <div>
                  <div class="flex items-center justify-between mb-1">
                    <span class="font-caption text-caption text-on-surface-variant">结构与连贯</span>
                    <span class="font-label text-label text-on-surface font-bold">{{ result.scores.coherence }}/100</span>
                  </div>
                  <div class="w-full h-2 bg-surface-variant rounded-full overflow-hidden">
                    <div class="h-full transition-all" :style="{ width: result.scores.coherence + '%', backgroundColor: '#a855f7' }"></div>
                  </div>
                </div>
                <div>
                  <div class="flex items-center justify-between mb-1">
                    <span class="font-caption text-caption text-on-surface-variant">任务完成度</span>
                    <span class="font-label text-label text-on-surface font-bold">{{ result.scores.taskAchievement }}/100</span>
                  </div>
                  <div class="w-full h-2 bg-surface-variant rounded-full overflow-hidden">
                    <div class="h-full transition-all" :style="{ width: result.scores.taskAchievement + '%', backgroundColor: '#f59e0b' }"></div>
                  </div>
                </div>
              </div>
            </div>

            <div class="grid grid-cols-2 gap-3 text-sm">
              <div class="bg-surface rounded-[12px] p-3">
                <div class="font-caption text-caption text-on-surface-variant">词数</div>
                <div class="font-h3 text-h3 text-on-surface">{{ result.stats?.wordCount ?? 0 }}</div>
              </div>
              <div class="bg-surface rounded-[12px] p-3">
                <div class="font-caption text-caption text-on-surface-variant">句数</div>
                <div class="font-h3 text-h3 text-on-surface">{{ result.stats?.sentenceCount ?? 0 }}</div>
              </div>
              <div class="bg-surface rounded-[12px] p-3">
                <div class="font-caption text-caption text-on-surface-variant">独特词</div>
                <div class="font-h3 text-h3 text-on-surface">{{ result.stats?.uniqueWords ?? 0 }}</div>
              </div>
              <div class="bg-surface rounded-[12px] p-3">
                <div class="font-caption text-caption text-on-surface-variant">TTR 比例</div>
                <div class="font-h3 text-h3 text-on-surface">{{ result.stats?.typeTokenRatio ?? 0 }}%</div>
              </div>
            </div>

            <div v-if="result.issues && result.issues.length > 0">
              <h4 class="font-label text-label text-on-surface mb-2">⚠️ 发现的问题</h4>
              <ul class="space-y-1 text-sm text-on-surface-variant">
                <li v-for="(issue, idx) in result.issues" :key="idx" class="flex items-start gap-2">
                  <span class="material-symbols-outlined text-error text-[18px] mt-0.5">error</span>
                  {{ issue }}
                </li>
              </ul>
            </div>

            <div v-if="result.suggestions && result.suggestions.length > 0">
              <h4 class="font-label text-label text-on-surface mb-2">💡 改进建议</h4>
              <ul class="space-y-1 text-sm text-on-surface-variant">
                <li v-for="(s, idx) in result.suggestions" :key="idx" class="flex items-start gap-2">
                  <span class="material-symbols-outlined text-primary text-[18px] mt-0.5">lightbulb</span>
                  {{ s }}
                </li>
              </ul>
            </div>

            <div v-if="result.improvedExample" class="border-t border-outline-variant pt-5">
              <h4 class="font-label text-label text-on-surface mb-2">原文与 AI 改写示例</h4>
              <p class="text-xs text-on-surface-variant mb-3">示例可能只改写原文的一部分，用于参考，不是标准答案。</p>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm">
                <div class="rounded-[12px] bg-surface p-3"><strong>提交的原文</strong><p class="mt-2 whitespace-pre-wrap break-words">{{ resultText }}</p></div>
                <div class="rounded-[12px] bg-primary-fixed/20 p-3"><strong>AI 改写示例</strong><p class="mt-2 whitespace-pre-wrap break-words">{{ result.improvedExample }}</p></div>
              </div>
            </div>
            <div class="text-xs text-on-surface-variant text-center pt-4 border-t border-outline-variant">
              {{ result.engine }} · {{ result.aiPowered ? 'AI 大模型驱动' : '基础规则评分，不消耗 AI 次数' }}
            </div>
          </section>
        </div>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useContent } from '@/composables/useContent'
import { writing as writingApi, learning as learningApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import AiQuotaDialog from '@/components/AiQuotaDialog.vue'
import { publishAssistantContext } from '@/utils/assistantContext'
import { checkWritingLocally } from '@/utils/basicWriting'

const route = useRoute()
const router = useRouter()
const { chapter, story, loading, fetchChapter, fetchStory } = useContent()
let learningStartedAt = Date.now()

const text = ref('')
const evaluating = ref(false)
const basicEvaluating = ref(false)
const result = ref(null)
const resultText = ref('')
const basicResult = ref(null)
const aiResult = ref(null)
const basicText = ref('')
const aiText = ref('')
const streamRaw = ref('')
const showQuotaDialog = ref(false)
const quotaMessage = ref('')

const streamPreview = computed(() => {
  const raw = streamRaw.value
  const marker = raw.match(/"summary"\s*:\s*"/)
  if (!marker || marker.index == null) return ''
  const start = marker.index + marker[0].length
  let value = ''
  let escaped = false
  for (const char of raw.slice(start)) {
    if (escaped) {
      value += char === 'n' ? '\n' : char
      escaped = false
    } else if (char === '\\') {
      escaped = true
    } else if (char === '"') {
      break
    } else {
      value += char
    }
  }
  return value
})

const wordCount = computed(() => text.value.trim().split(/\s+/).filter(Boolean).length)
const charCount = computed(() => text.value.length)
const suggestedWordCount = computed(() => {
  switch (story.value?.cefrLevel) {
    case 'A1':
    case 'A2': return 80
    case 'B1':
    case 'B2': return 150
    case 'C1':
    case 'C2': return 220
    default: return 120
  }
})
const learnerPrompt = computed(() => {
  if (chapter.value?.writingPrompt) return chapter.value.writingPrompt
  const title = chapter.value?.title || chapter.value?.titleCn || '本章节'
  return `请围绕本章节《${title}》的主题，用英文写一篇约 ${suggestedWordCount.value} 词的短文，表达你的观点、感受或相关经历。`
})


const loadData = async () => {
  const storyId = Number(route.params.storyId)
  const chapterId = Number(route.params.chapterId)
  if (storyId && chapterId) {
    await fetchStory(storyId)
    await fetchChapter(storyId, chapterId)
    if (chapter.value?.id) publishAssistantContext({
      mode: 'writing', storyId, chapterId: Number(chapter.value.id), chapterNumber: String(route.params.chapterId),
      activityHint: '用户正在围绕本章写作；可解释写作题目、结构、语法与表达。不要读取或复述用户未主动提交的作文草稿。',
    })
  }
}

onMounted(loadData)

const goBack = () => router.push('/story-center')
const goToReading = () => router.push(`/reading/${route.params.storyId}/${route.params.chapterId}`)
const goToListening = () => router.push(`/listening/${route.params.storyId}/${route.params.chapterId}`)
const goToSpeaking = () => router.push(`/speaking/${route.params.storyId}/${route.params.chapterId}`)

const recordWritingActivity = async (score) => {
  if (!story.value?.id || !chapter.value?.id || !Number.isFinite(score)) return
  const durationMinutes = Math.max(1, Math.round((Date.now() - learningStartedAt) / 60000))
  await learningApi.recordActivity({
    storyId: story.value.id,
    chapterId: chapter.value.id,
    activityType: 'writing',
    durationMinutes,
    score: Math.round(score),
    completed: true,
  }).catch(error => console.warn('[Learning] 写作进度保存失败', error))
  learningStartedAt = Date.now()
}

const submitBasicEvaluation = async () => {
  if (!text.value.trim()) return
  basicEvaluating.value = true
  const submitted = text.value
  try {
    const response = checkWritingLocally(submitted, story.value?.cefrLevel || 'B1')
    result.value = response
    resultText.value = submitted
    basicResult.value = response
    basicText.value = submitted
  } catch (e) {
    quotaMessage.value = e.message || '暂时无法完成基础评分，请稍后重试。'
    showQuotaDialog.value = true
  } finally {
    basicEvaluating.value = false
  }
}

/** AI is opt-in; a basic result remains available if the AI request fails. */
const submitEvaluation = async () => {
  if (!text.value.trim()) return
  evaluating.value = true
  streamRaw.value = ''
  const submitted = text.value
  try {
    const response = await writingApi.evaluateStream(
      submitted,
      learnerPrompt.value,
      story.value?.cefrLevel || 'B1',
      delta => { streamRaw.value += delta },
    )
    result.value = response
    resultText.value = submitted
    aiResult.value = response
    aiText.value = submitted
    await recordWritingActivity(Number(response?.scores?.total ?? response?.total))
  } catch (e) {
    console.error('评测失败:', e)
    if (e.status === 429 || String(e.message || '').includes('试用已用完') || String(e.message || '').includes('额度已用完')) {
      quotaMessage.value = '写作 AI 试用次数已用完。基础写作练习仍可继续，升级会员可获得更多深度评测。'
      showQuotaDialog.value = true
    } else {
      quotaMessage.value = e.message || '暂时无法完成 AI 评测，请稍后重试。'
      showQuotaDialog.value = true
    }
  } finally {
    evaluating.value = false
  }
}
</script>

<style scoped>
.writing-page {
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
.stream-caret {
  color: var(--color-primary, #6859cd);
  animation: blink 0.8s steps(1) infinite;
}
@keyframes blink {
  50% { opacity: 0; }
}
</style>
