<template>
  <AppLayout>
    <main class="flex-grow w-full max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop py-8 md:py-12">
      <!-- Header -->
      <header class="text-center mb-10">
        <h1 class="font-h1 text-h1-mobile md:text-h1 text-on-surface mb-3">帮助中心</h1>
        <p class="font-body text-body text-on-surface-variant mb-6">有问题?先看看这里,大多数答案都已经准备好。</p>

        <!-- Search bar -->
        <div class="max-w-xl mx-auto">
          <div
            class="flex items-center bg-surface-container-lowest border border-outline-variant/40 rounded-2xl px-5 h-14 shadow-[0_2px_8px_rgba(0,0,0,0.04)] focus-within:border-primary focus-within:shadow-[0_0_0_3px_rgba(38,80,207,0.15)] transition-all"
          >
            <span class="material-symbols-outlined text-on-surface-variant mr-3 text-[22px]">search</span>
            <input
              v-model="searchText"
              type="text"
              class="flex-1 bg-transparent border-none focus:ring-0 text-body font-body text-on-surface placeholder:text-on-surface-variant p-0"
              placeholder="搜索常见问题..."
            />
            <button
              v-if="searchText"
              @click="searchText = ''"
              class="ml-2 w-8 h-8 rounded-full flex items-center justify-center hover:bg-surface-container text-on-surface-variant"
              aria-label="清除"
            >
              <span class="material-symbols-outlined text-[20px]">close</span>
            </button>
          </div>
        </div>
      </header>

      <!-- Category Tabs -->
      <div class="flex gap-2 overflow-x-auto hide-scrollbar mb-8 -mx-margin_mobile px-margin_mobile md:mx-0 md:px-0 md:justify-center">
        <button
          v-for="cat in categories"
          :key="cat.id"
          @click="activeCategory = cat.id"
          class="px-5 py-2.5 rounded-full font-label text-label whitespace-nowrap transition-all border"
          :class="
            activeCategory === cat.id
              ? 'bg-primary text-on-primary border-primary shadow-sm'
              : 'bg-surface-container-lowest text-on-surface-variant border-outline-variant/30 hover:bg-surface-container'
          "
        >
          {{ cat.label }}
        </button>
      </div>

      <!-- FAQ List -->
      <div class="max-w-3xl mx-auto">
        <div v-if="filteredFAQs.length === 0" class="text-center py-16">
          <span class="material-symbols-outlined text-[64px] text-on-surface-variant mb-3">search_off</span>
          <p class="font-h3 text-h3 text-on-surface mb-1">未找到相关问题</p>
          <p class="font-body text-body text-on-surface-variant">试试其他关键词，或联系当前实例的部署管理员。</p>
        </div>

        <div
          v-else
          class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] overflow-hidden"
        >
          <div
            v-for="(faq, idx) in filteredFAQs"
            :key="faq.id"
            :class="idx !== filteredFAQs.length - 1 ? 'border-b border-outline-variant/20' : ''"
          >
            <button
              @click="toggleFAQ(faq.id)"
              class="w-full flex items-center justify-between gap-4 p-5 md:p-6 text-left hover:bg-surface-bright transition-colors"
            >
              <div class="flex items-center gap-3 flex-1 min-w-0">
                <span
                  class="w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0 transition-colors"
                  :class="expandedId === faq.id ? 'bg-primary text-on-primary' : 'bg-primary-fixed text-primary'"
                >
                  <span class="material-symbols-outlined text-[18px]">help</span>
                </span>
                <span class="font-body text-body md:text-section-title font-medium text-on-surface">{{ faq.question }}</span>
              </div>
              <span
                class="material-symbols-outlined text-on-surface-variant flex-shrink-0 transition-transform duration-200"
                :class="expandedId === faq.id ? 'rotate-180' : ''"
              >expand_more</span>
            </button>

            <div
              class="overflow-hidden transition-all duration-300 ease-in-out"
              :class="expandedId === faq.id ? 'max-h-96' : 'max-h-0'"
            >
              <div class="px-5 md:px-6 pb-5 md:pb-6 pl-[60px] md:pl-[68px]">
                <p class="font-body text-body text-on-surface-variant leading-relaxed whitespace-pre-line">
                  {{ faq.answer }}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Contact Support -->
      <section class="max-w-3xl mx-auto mt-16">
        <div class="bg-gradient-to-br from-primary to-secondary rounded-[24px] p-8 md:p-10 text-white shadow-[0_8px_30px_rgba(38,80,207,0.2)]">
          <div class="text-center mb-8">
            <h2 class="font-h2 text-h2 mb-2">没找到答案?</h2>
            <p class="font-body text-body opacity-90">当前为本地开发版本，请联系实际部署本实例的维护者</p>
          </div>
          <div class="grid grid-cols-1 gap-4 max-w-sm mx-auto">
            <a
              v-for="channel in supportChannels"
              :key="channel.name"
              :href="channel.href"
              class="bg-white/10 backdrop-blur-sm hover:bg-white/20 transition-colors rounded-2xl p-5 flex flex-col items-center text-center"
            >
              <span class="material-symbols-outlined text-[28px] mb-2">{{ channel.icon }}</span>
              <p class="font-body text-body font-semibold">{{ channel.name }}</p>
              <p class="font-caption text-caption opacity-90 mt-1">{{ channel.desc }}</p>
            </a>
          </div>
        </div>
      </section>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'

const searchText = ref('')
const activeCategory = ref('getting-started')
const expandedId = ref(null)

const categories = [
  { id: 'getting-started', label: '快速入门' },
  { id: 'learning', label: '学习功能' },
  { id: 'account', label: '账户问题' },
  { id: 'tech', label: '技术支持' },
  { id: 'feedback', label: '反馈建议' },
]

const faqData = {
  'getting-started': [
    { id: 'gs-1', question: '如何开始学习?', answer: '注册后先完成能力诊断和学习偏好设置，再从故事中心选择已发布内容。每章按照阅读、听力、口语、写作四步学习，完成记录会保存到账号。' },
    { id: 'gs-2', question: '如何选择合适的故事?', answer: '故事卡片会显示 CEFR 难度、分类和章节信息。建议先完成诊断，再选择接近当前等级的内容。平台不会在没有测评数据时伪造等级。' },
    { id: 'gs-3', question: 'CEFR 等级是什么意思?', answer: 'CEFR 是欧洲语言共同参考框架，通常分为 A1、A2、B1、B2、C1、C2 六级。平台内容和诊断结果会使用这一等级体系。' },
    { id: 'gs-4', question: '学习数据会同步吗?', answer: '会。登录后的学习进度、训练得分、生词本和个人目标保存在服务端数据库；更换设备后登录同一账号即可读取。' },
    { id: 'gs-5', question: '可以离线学习吗?', answer: '当前提供浏览器在线版本，尚未提供离线包或原生移动应用。' },
  ],
  learning: [
    { id: 'l-1', question: '听力训练如何使用?', answer: '听力支持 0.75x、1.0x、1.25x、1.5x。系统优先请求后端 AI 语音，服务不可用时会明确提示并降级为浏览器基础朗读。' },
    { id: 'l-2', question: '口语评分代表什么?', answer: '口语页会把录音发送给配置的语音识别服务，再比较识别文本与目标句的词语覆盖情况。分数适合做跟读练习反馈，不等同于标准化考试或专业语音学测评。' },
    { id: 'l-3', question: '写作批改包含什么?', answer: 'AI 会基于当前题目和 CEFR 等级，从篇幅、词汇、结构、流畅度等维度返回评分、问题说明和改进建议。模型不可用时页面会显示真实错误，不会生成假结果。' },
    { id: 'l-4', question: '生词本怎么用?', answer: '阅读时点击单词可查看音标、释义、近义词、例句和发音；词典存在匹配条目时可收藏到生词本，并进入复习队列。' },
    { id: 'l-5', question: 'AI 阅读问答会引用内容吗?', answer: '会。阅读问答通过当前故事和章节约束检索范围，并返回引用片段；没有足够依据时应明确说明，而不是补造正文。' },
    { id: 'l-6', question: '在哪里查看真实学习进度?', answer: '个人中心会读取服务端记录，展示累计时长、活跃日期、已学章节、能力数据和已完成故事；管理端用户详情读取同一数据源。' },
  ],
  account: [
    { id: 'a-1', question: '注册需要哪些信息?', answer: '当前使用用户名和不少于 8 位的密码注册，邮箱为可选字段。密码只以 BCrypt 哈希保存。' },
    { id: 'a-2', question: '普通用户和会员有什么区别?', answer: '普通用户拥有基础学习和有限 AI 额度；会员可获得更高的阅读问答、语音、口语和写作额度。实际额度由服务端会员配置返回。' },
    { id: 'a-3', question: '忘记密码怎么办?', answer: '当前版本尚未接入邮件重置流程，请联系你部署实例的管理员处理。不要向任何人发送数据库密码或 AI API Key。' },
    { id: 'a-4', question: '如何导出学习数据?', answer: '在个人中心使用“导出学习数据”，浏览器会生成包含个人概览和生词本的 JSON 文件。' },
    { id: 'a-5', question: '如何退出登录?', answer: '从个人菜单执行退出登录即可清除当前浏览器中的访问令牌；服务器端数据不会被删除。' },
  ],
  tech: [
    { id: 't-1', question: '录音没有声音怎么办?', answer: '请检查浏览器麦克风权限、系统输入设备和 HTTPS 环境。录音依赖 MediaRecorder，建议使用最新版 Chrome 或 Edge。' },
    { id: 't-2', question: 'AI 功能不可用怎么办?', answer: '确认 Java 后端、Python RAG 服务、Milvus、Elasticsearch 均健康，并在服务器环境变量中配置模型地址和密钥。密钥不得写入前端或提交到 Git。' },
    { id: 't-3', question: '数据存储在哪里?', answer: '位置取决于部署者的 Docker、MySQL 和对象存储配置。平台本身不声称固定云厂商或地区；上线前应在隐私政策中写明实际存储位置和处理方。' },
    { id: 't-4', question: '进度没有更新怎么办?', answer: '先确认仍处于登录状态，再检查 /api/v1/learning/activity 请求是否成功。网络失败不会用本地假数据覆盖服务端记录。' },
    { id: 't-5', question: 'API 文档在哪里?', answer: '部署实例可通过 /api/swagger-ui.html 查看接口说明。生产环境如需限制文档访问，应由运维配置网关访问策略。' },
  ],
  feedback: [
    { id: 'f-1', question: '如何提交 Bug?', answer: '请向当前部署实例的维护者提供复现步骤、页面地址、浏览器版本和脱敏后的错误信息。不要在截图或日志中包含令牌、密码和 API Key。' },
    { id: 'f-2', question: '如何提出内容纠错?', answer: '请同时提供故事、章节、原句、建议修改和可核验来源。管理员审核后可更新内容版本并重新建立 RAG 索引。' },
  ],
}

const filteredFAQs = computed(() => {
  const list = faqData[activeCategory.value] || []
  if (!searchText.value.trim()) return list
  const q = searchText.value.trim().toLowerCase()
  return list.filter(
    (faq) => faq.question.toLowerCase().includes(q) || faq.answer.toLowerCase().includes(q)
  )
})

const supportChannels = [
  { name: '部署管理员', desc: '由实际运营者补充有效联系方式', icon: 'admin_panel_settings', href: '/about' },
]

function toggleFAQ(id) {
  expandedId.value = expandedId.value === id ? null : id
}
</script>
