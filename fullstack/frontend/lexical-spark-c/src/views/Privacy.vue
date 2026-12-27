<template>
  <AppLayout>
    <main class="flex-grow w-full">
      <!-- Hero -->
      <section class="relative overflow-hidden bg-gradient-to-br from-primary-fixed via-surface to-[#EDE9FE] pt-24 md:pt-32 pb-20 md:pb-24 px-margin_mobile md:px-margin_desktop">
        <div class="absolute top-10 right-10 w-72 h-72 bg-primary/20 rounded-full blur-3xl opacity-50"></div>
        <div class="absolute bottom-10 left-10 w-64 h-64 bg-secondary/20 rounded-full blur-3xl opacity-50"></div>

        <div class="max-w-content_max_width mx-auto relative z-10 text-center">
          <!-- Privacy Icon -->
          <div class="inline-flex w-20 h-20 rounded-3xl bg-gradient-to-br from-primary to-secondary items-center justify-center mb-6 shadow-[0_12px_32px_rgba(38,80,207,0.35)]">
            <span class="material-symbols-outlined text-white text-[44px]">lock</span>
          </div>

          <h1 class="font-h1 text-h1-mobile md:text-h1 text-on-surface mb-3">数据处理说明</h1>
          <p class="font-body text-body md:text-section-title text-on-surface-variant mb-6">本地开发版本说明 · 正式上线前需由运营主体完成法律审核</p>
          <span class="inline-block px-3 py-1.5 bg-surface-container-lowest border border-outline-variant/40 rounded-full font-label text-label text-on-surface-variant">
            最近更新：2026 年 10 月 18 日
          </span>
        </div>
      </section>

      <!-- Table of Contents -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="max-w-[800px] mx-auto bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-8 md:p-10">
          <div class="flex items-center gap-3 mb-6">
            <div class="w-10 h-10 rounded-xl bg-primary-fixed flex items-center justify-center">
              <span class="material-symbols-outlined text-primary text-[22px]">format_list_bulleted</span>
            </div>
            <h3 class="font-h3 text-h3 text-on-surface">目录</h3>
          </div>
          <ul class="space-y-3">
            <li v-for="item in sections" :key="item.id" class="flex items-baseline gap-3">
              <span class="font-label text-label text-primary w-6 flex-shrink-0">{{ String(item.index).padStart(2, '0') }}</span>
              <a
                :href="`#${item.id}`"
                class="font-body text-body text-on-surface-variant hover:text-primary transition-colors"
              >
                {{ item.title }}
              </a>
            </li>
          </ul>
        </div>
      </section>

      <!-- Document Content -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="max-w-[800px] mx-auto">
          <article
            v-for="item in sections"
            :id="item.id"
            :key="item.id"
            class="mt-12 pt-8 border-t border-outline-variant/20 first:mt-0 first:pt-0 first:border-t-0 scroll-mt-24"
          >
            <div class="flex items-baseline gap-3 mb-4">
              <span class="font-label text-label text-primary uppercase tracking-wider">{{ String(item.index).padStart(2, '0') }}</span>
              <h3 class="font-h3 text-h3 text-on-surface">{{ item.title }}</h3>
            </div>
            <div class="space-y-4">
              <p
                v-for="(para, idx) in item.paragraphs"
                :key="idx"
                class="font-body text-body text-on-surface-variant"
                style="line-height: 1.85"
              >
                {{ para }}
              </p>
            </div>
          </article>
        </div>
      </section>

      <!-- Contact Us -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-8 md:p-12 text-center relative overflow-hidden">
          <div class="absolute top-0 right-0 w-64 h-64 bg-primary-fixed rounded-full blur-3xl opacity-40"></div>
          <div class="relative z-10">
            <div class="inline-flex w-16 h-16 rounded-2xl bg-primary-fixed items-center justify-center mb-5">
              <span class="material-symbols-outlined text-primary text-[32px]">contact_support</span>
            </div>
            <h3 class="font-h2 text-h2 md:text-[32px] md:leading-tight text-on-surface mb-3">联系我们</h3>
            <p class="font-body text-body md:text-section-title text-on-surface-variant mb-8 max-w-xl mx-auto">
              当前是本地开发版本。如需行使数据权利或反馈问题，请联系实际部署和运营本实例的维护者。
            </p>
            <div class="inline-flex items-center gap-2 px-4 py-2 bg-surface-container-low rounded-xl border border-outline-variant/40">
              <span class="material-symbols-outlined text-[18px]">admin_panel_settings</span>
              <span class="font-label text-label text-on-surface-variant">联系部署管理员</span>
            </div>
          </div>
        </div>
      </section>

      <!-- Footer Info -->
      <footer class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-16 pb-12">
        <div class="border-t border-outline-variant/30 pt-8 text-center space-y-1">
          <p class="font-caption text-caption text-on-surface-variant">
            <router-link to="/dashboard" class="hover:text-primary">返回首页</router-link>
            <span class="mx-2">·</span>
            <router-link to="/about" class="hover:text-primary">关于项目</router-link>
            <span class="mx-2">·</span>
            <router-link to="/help" class="hover:text-primary">帮助中心</router-link>
          </p>
          <p class="font-caption text-caption text-on-surface-variant">本地开发版本 · 暂无备案信息</p>
          <p class="font-caption text-caption text-on-surface-variant">
            © 2026 Lexical Spark. All rights reserved.
          </p>
        </div>
      </footer>

      <!-- Floating Back to Top -->
      <button
        v-show="showTop"
        @click="scrollToTop"
        aria-label="回到顶部"
        class="fixed bottom-8 right-8 z-40 w-12 h-12 rounded-full bg-primary text-white shadow-[0_8px_24px_rgba(38,80,207,0.35)] flex items-center justify-center hover:bg-primary-fixed-dim transition-all"
      >
        <span class="material-symbols-outlined">arrow_upward</span>
      </button>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'

const showTop = ref(false)

const handleScroll = () => {
  showTop.value = window.scrollY > 400
}

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
})

const sections = [
  {
    id: 'section-1',
    index: 1,
    title: '引言',
    paragraphs: [
      '本页面说明当前本地开发版本实际处理的数据，不代表已经由正式运营主体发布的法律文件。项目对外上线前，运营者必须结合部署地区、云服务商、模型提供商和收费方式完成法律审核。',
      '使用服务不应被视为对非必要个人信息处理的概括同意。需要单独同意的功能，应在正式上线前增加清晰的授权与撤回机制。',
    ],
  },
  {
    id: 'section-2',
    index: 2,
    title: '我们收集的信息',
    paragraphs: [
      '当前版本处理用户名、可选邮箱、密码哈希、头像及学习偏好；还会保存章节进度、训练得分、学习时长、生词本、诊断结果、收藏和通知状态。',
      '口语功能会在你主动录音后把音频发送到所配置的语音识别服务；写作文本和阅读问题会发送到所配置的 AI 服务。当前版本未接入手机号、支付、发票或第三方登录。',
      '服务运行所产生的 IP、请求时间和错误信息可能出现在服务器或反向代理日志中，具体保存范围与期限由实际部署者配置。',
    ],
  },
  {
    id: 'section-3',
    index: 3,
    title: '信息使用方式',
    paragraphs: [
      '这些数据用于注册登录、展示学习内容、记录进度、安排词汇复习、生成个人学习概览，以及在用户主动请求时提供 AI 阅读问答、语音、口语和写作反馈。',
      'AI 评分只用于学习辅助，不应作为考试、招聘、升学或其他对用户产生重大影响的自动化决策依据。',
    ],
  },
  {
    id: 'section-4',
    index: 4,
    title: '信息共享与披露',
    paragraphs: [
      '为完成 AI 功能，相关文本、音频和必要上下文会发送给 `.env` 中配置的模型服务商。实际运营者必须在上线政策中公布服务商名称、处理目的、数据类型、保存规则和可能的跨境情况。',
      'MySQL、Elasticsearch、Milvus、对象存储和日志所在位置由部署者决定。项目代码不会自动把业务数据出售给广告平台。',
    ],
  },
  {
    id: 'section-5',
    index: 5,
    title: '你的权利与选择',
    paragraphs: [
      '当前个人中心支持查看和修改部分资料，并导出个人概览与生词本 JSON。生词本条目可由用户自行删除。',
      '当前版本尚未提供自助注销、完整数据删除和邮件找回密码流程；在这些能力上线前，应由实际部署管理员处理相关请求并记录结果。',
    ],
  },
  {
    id: 'section-6',
    index: 6,
    title: '数据安全',
    paragraphs: [
      '当前代码使用 BCrypt 保存密码哈希、JWT 鉴权、用户与管理员角色隔离、服务间令牌、上传文件签名检查、环境变量密钥和最小化接口返回字段。真实密钥与上传目录已从 Git 排除。',
      'HTTPS、静态数据加密、备份、监控、审计和安全事件响应取决于实际生产部署。未完成这些配置前，不应宣称具备特定加密等级、全天候安全运营或第三方认证。',
      '任何系统都无法保证绝对安全。部署者应保持依赖更新，限制数据库和基础设施端口，并定期演练备份恢复和密钥轮换。',
    ],
  },
  {
    id: 'section-7',
    index: 7,
    title: 'Cookie 与类似技术',
    paragraphs: [
      '当前前端主要使用 LocalStorage 保存登录令牌、当前用户基本信息和少量界面状态。清除浏览器站点数据会退出登录，但不会删除服务器上的学习记录。',
      '当前代码未集成广告追踪或跨站营销 SDK。若运营者日后增加统计、广告或第三方脚本，必须同步更新本说明并提供必要的同意管理。',
    ],
  },
  {
    id: 'section-8',
    index: 8,
    title: '未成年人保护',
    paragraphs: [
      '当前版本尚未实现年龄核验、监护人同意、青少年模式或未成年人付费控制，不应在未完成相应产品与合规机制前面向未成年人商业运营。',
      '若测试阶段由未成年人使用，应由监护人和部署管理员共同确认范围，并避免上传不必要的真实身份、声音或其他敏感信息。',
    ],
  },
  {
    id: 'section-9',
    index: 9,
    title: '跨境数据传输',
    paragraphs: [
      '项目没有固定云厂商或数据中心。业务数据库位置由部署者决定，AI 文本、音频和向量请求的处理地点由所选模型服务商决定。',
      '如果实际配置会造成跨境传输，运营者应在启用前完成适用的告知、单独同意、影响评估或其他法定程序，并提供可替代或关闭 AI 功能的方案。',
    ],
  },
  {
    id: 'section-10',
    index: 10,
    title: '政策变更',
    paragraphs: [
      '本说明会随实现调整并更新页面日期。正式运营后，涉及处理目的、数据类型、服务商或用户权利的重大变化应通过显著方式通知用户，并在需要时重新取得同意。',
      '正式法律文本、历史版本和生效方式应由实际运营主体确定并保存。',
    ],
  },
  {
    id: 'section-11',
    index: 11,
    title: '联系我们',
    paragraphs: [
      '本地开发版本没有虚构客服电话、办公地址或个人信息保护负责人。请联系实际部署本实例的管理员。',
      '正式上线前，运营主体必须在此补充真实名称、注册地址、有效联系方式、个人信息保护联系人和法定响应期限。',
    ],
  },
]
</script>
