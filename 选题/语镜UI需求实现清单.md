# 语镜 (Lexical Spark) UI 需求实现清单

> **文档定位**:面向 Vue 3 前端工程的需求实现清单(Implementation Ready)
> **基线来源**:15 页 Stitch AI 生成的设计稿(2026-07-17 版本)
> **上游文档**:
> - `语镜需求分析文档.md`(V3.0, 2026-07-15)— 继承产品定位、用户画像、技术架构
> - `语镜功能模块文档.md`(V3.0, 2026-07-15)— 继承 13 个模块的模块归属与 AI 依赖度
> - `语镜UI设计规范.md`(V5.0, 2026-07-15)— 继承色彩/字体/间距/圆角系统
> - `详细功能页面描述.md`(V1.0, 2026-07-15)— 继承 7 个核心页面的 Stitch 提示词
> **文档版本**:V6.0 | **更新日期**:2026-07-17
> **面向读者**:Vue 前端开发者、工程脚手架搭建者、技术 Leader

---

## 〇、与上游文档的关系

本清单不是替代现有 V3 / V5 文档,而是它们的**前端实施层落地版本**:

```
┌────────────────────────────────────────────────────────────┐
│  V3 需求分析  ─┐                                           │
│  V3 功能模块  ─┼─►  V6  本清单(本文件)  ─►  Vue 工程脚手架     │
│  V5 UI 规范   ─┘   (页面清单 + 组件清单 + 数据模型)            │
│                                                              │
└────────────────────────────────────────────────────────────┘
```

- ✅ **完全继承**:13 个模块(M00-M11)的归属、AI 依赖度矩阵、零 Token 学习路径、产品定位、用户画像、技术栈选型
- 🆕 **新增内容**:基于 15 页 Stitch HTML 反推的页面清单、组件复用清单、字段级数据模型推断、Vue 工程脚手架建议、与 V5 的差异点
- ⚠️ **标识为"待澄清"**:UI 中出现的部分命名/字段与 V5 文档不完全一致,需产品确认后修正

---

## 一、C 端 11 页页面清单(可直接作为 Vue Router 表)

> 来源:`ui设计/stitch/lexical_spark_1/` ~ `lexical_spark_11/`

| #  | 页面名             | Vue 路由                         | 模块    | AI 依赖 | 设计稿文件                       |
|----|------------------|-------------------------------|-------|------|----------------------------|
| C1 | 沉浸式阅读(章节)       | `/learn/reading/:chapterId`   | M02   | ❌ 零 AI | `lexical_spark_1/code.html` |
| C2 | 仪表盘(首页)          | `/dashboard`                  | M00   | 无    | `lexical_spark_2/code.html` |
| C3 | 故事中心(选书)         | `/story-center`               | M02   | ❌ 零 AI | `lexical_spark_3/code.html` |
| C4 | 生词本              | `/notebook`                   | M11   | 无    | `lexical_spark_4/code.html` |
| C5 | 口语工作室(角色扮演)      | `/learn/speaking/:chapterId`  | M03   | ⚪ 可选 | `lexical_spark_5/code.html` |
| C6 | 听力实验室            | `/learn/listening/:chapterId`  | M04   | ❌ 零 AI | `lexical_spark_6/code.html` |
| C7 | 写作工坊             | `/learn/writing/:chapterId`   | M05   | ⚪ 可选 | `lexical_spark_7/code.html` |
| C8 | 成长中心(个人中心)       | `/profile`                    | M00   | 无    | `lexical_spark_8/code.html` |
| C9 | 设置              | `/settings`                   | M00   | 无    | `lexical_spark_9/code.html` |
| C10 | 异常态合集(404/Empty/网络) | `/error/404` `/error/empty` `/error/network` 或统一为 `/<:state>` | M11   | 无    | `lexical_spark_10/code.html` |
| C11 | 今日学习提醒 Modal     | (全局 Modal,非独立路由)                | M00   | 无    | `lexical_spark_11/code.html` |

> 注:M01 能力诊断 与 M06+ B 端模块在本次 C 端 11 页中**未出现**(可能未生成或留待后续)。

---

## 二、B 端 4 页页面清单(Studio)

> 来源:`ui设计/stitch/lexical_spark_studio_1/` ~ `lexical_spark_studio_4/`

| #  | 页面名       | Vue 路由                    | 模块           | 设计稿文件                                  |
|----|------------|---------------------------|--------------|----------------------------------------|
| B1 | 内容库       | `/admin/content`          | M06 内容管理     | `lexical_spark_studio_1/code.html`     |
| B2 | 章节编辑器     | `/admin/editor/:storyId?` | M06+M07+M09   | `lexical_spark_studio_2/code.html`     |
| B3 | 用户管理      | `/admin/users`            | M08 用户 + M10 | `lexical_spark_studio_3/code.html`     |
| B4 | 控制面板(Admin首页) | `/admin/dashboard`        | M10 数据统计 + M06 | `lexical_spark_studio_4/code.html`     |

> ⚠️ 重要差异:B4 控制面板使用了一套独立的 tailwind config(primary #2650cf + background #F7F8FC + glass-nav),与 B1-B3 的完整 Material 3 色板不同 — **建议前端统一以 B1-B3 风格为准,B4 改造对齐**。

---

## 三、C 端 路由总览(直接拷给 src/router/index.ts)

```ts
// 仅示意路由结构,具体组件 import 略
const routes = [
  // ===== 错误与异常态(全屏) =====
  { path: '/:state(404|empty|network)', component: () => import('@/views/c10/ErrorState.vue') },

  // ===== 学习闭环(沉浸阅读 → 听力 → 口语 → 写作) =====
  { path: '/learn/reading/:chapterId',  name: 'Reading',  component: () => import('@/views/c1/Reading.vue') },
  { path: '/learn/listening/:chapterId', name: 'Listening', component: () => import('@/views/c6/Listening.vue') },
  { path: '/learn/speaking/:chapterId',  name: 'Speaking',  component: () => import('@/views/c5/Speaking.vue') },
  { path: '/learn/writing/:chapterId',   name: 'Writing',   component: () => import('@/views/c7/Writing.vue') },

  // ===== 故事与词库 =====
  { path: '/story-center', name: 'StoryCenter', component: () => import('@/views/c3/StoryCenter.vue') },
  { path: '/notebook',     name: 'Notebook',     component: () => import('@/views/c4/Notebook.vue') },

  // ===== 个人相关 =====
  { path: '/',       name: 'Dashboard', component: () => import('@/views/c2/Dashboard.vue') }, // 仪表盘(首页)
  { path: '/profile', name: 'Profile',  component: () => import('@/views/c8/Profile.vue') },
  { path: '/settings', name: 'Settings', component: () => import('@/views/c9/Settings.vue') },

  // ===== B 端(Studio) =====
  { path: '/admin/dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue') },
  { path: '/admin/content',   name: 'AdminContent',   component: () => import('@/views/admin/Content.vue') },
  { path: '/admin/editor/:storyId?', name: 'AdminEditor', component: () => import('@/views/admin/Editor.vue'), props: true },
  { path: '/admin/users',     name: 'AdminUsers',     component: () => import('@/views/admin/Users.vue') },
]
```

> 全局 Modal(学习提醒):不占独立路由,在 C2 仪表盘挂载时根据 store 状态弹出。

---

## 四、可复用 UI 组件清单(按频次排序,均含 Props 推断)

### A. C 端高频复用组件(7 个)

| 组件名 | 出现页 | Props(推断) | 建议目录 | 备注 |
|-------|------|-----------|---------|------|
| **TopNavBar** | C2、C3、C8、C9 (4 页) | `{ brand: string, navItems: NavItem[], activeKey: string, showSearch?: boolean, userAvatar: string }` | `src/components/layout/TopNavBar.vue` | 4 页变体:含/不含搜索、含/不含 Tab 切换 |
| **ProgressStepper** | C1-C7(学习 4 页+入口 C2/C3) | `{ steps: string[], currentStep: number, mode: 'reading' \| 'listening' \| 'speaking' \| 'writing' }` | `src/components/learn/ProgressStepper.vue` | 固定 4 步:阅读→听力→口语→写作 |
| **ChapterHeader** | C1、C5、C6、C7 (4 页) | `{ chapterTitle: string, level: string, tag: string, duration: number }` | `src/components/learn/ChapterHeader.vue` | 完全复用:返回箭头 + 标题 + B1/商务/45分钟徽章 |
| **AIContainer** | C1、C2、C4、C5、C6、C7、C8、C11 | `{ variant: 'card' \| 'banner' \| 'full', title: string, icon?: string }` | `src/components/ai/AIContainer.vue` | 紫色 secondary-container 系 |
| **Footer** | C2、C3、C7、C8 (4 页) | `{ brand: string, links: FooterLink[] }` | `src/components/layout/Footer.vue` | Brand + 隐私/服务条款/帮助 + © 2024 |
| **StatTile** | C2、C4、C8 (8+ 张) | `{ icon: string, value: number \| string, label: string, trend?: '+12%', color?: string }` | `src/components/data/StatTile.vue` | Dashboard 多处复用 |
| **PrimaryButton** | 全 11 页 | `{ label: string, icon?: string, to?: RouteLocationRaw, onClick?: Function }` | `src/components/ui/PrimaryButton.vue` | 主 CTA 按钮 |

### B. C 端中等复用组件(8 个)

| 组件名 | 出现页 | Props(推断) |
|-------|------|-----------|
| **VocabularyCard** | C1(右栏)、C11(推荐卡) | `{ word: string, phonetic: string, pos: string, meaning: string, example?: string, audioUrl?: string }` |
| **StoryCoverCard** | C2、C3、C8 | `{ cover: string, title: string, subtitle: string, chaptersDone: number, totalChapters: number, cefr?: string, onClick?: Function }` |
| **WaveformPlayer** | C5、C6 | `{ bars: number[], activeIndex: number, currentTime: string, totalTime: string, onPlay: Function }` |
| **ProgressRing** | C2(72% 圆环)、C5(92 评分环) | `{ percentage: number, label?: string, color?: string, size?: number }` |
| **RadarChart** | C8 | `{ data: { reading: number, listening: number, writing: number, speaking: number, vocab: number } }` |
| **Heatmap** | C8 | `{ weeks: number, cells: ('empty' \| 'l1' \| 'l2' \| 'l3' \| 'l4')[] }` |
| **FilterChip** | C3(分类)、C4(分类) | `{ label: string, active: boolean, count?: number, onClick: Function }` |
| **ModalDialog** | C11 | `{ open: boolean, illustration?: string, title: string, body: string, primaryLabel: string, secondaryLabel?: string, onClose: Function }` |

### C. B 端高频复用组件(6 个)

| 组件名 | 出现页 | Props(推断) | 建议目录 |
|-------|------|-----------|---------|
| **StudioTopNavBar** | B1、B2、B3、B4 (全部) | `{ activeTab: 'dashboard' \| 'content' \| 'editor' \| 'users', adminAvatar: string }` | `src/components/admin/StudioTopNavBar.vue` |
| **StatCard(带涨跌)** | B3(抽屉内)、B4(主区 4 卡) | `{ icon: string, value: string, label: string, trend?: '+12%' \| 'stable' }` | `src/components/admin/StatCard.vue` |
| **CEFRBadge** | B1、B2、B3、B4 | `{ level: 'A1'\|'A2'\|'B1'\|'B2'\|'C1'\|'C2', variant?: 'top' \| 'inline' }` | `src/components/admin/CEFRBadge.vue` |
| **StatusBadge** | B1(草稿/已发布)、B4(待发布/已发布) | `{ status: 'draft' \| 'published' \| 'pending' }` | `src/components/admin/StatusBadge.vue` |
| **DataTable** | B2(词汇表)、B3(用户表) | `{ columns: Column[], data: Row[], onRowClick?: Function }` | `src/components/admin/DataTable.vue` |
| **AICard** | B2(AI 洞察/字幕)、B3(最近 AI 互动) | `{ type: 'subtitle' \| 'insight' \| 'interaction', title: string, body: string }` | `src/components/admin/AICard.vue` |

### D. 基础原子组件(通用,推荐自建或引入第三方)

- **Card**(圆角 24px,shadow 卡)
- **Switch**(apple-toggle 风格)
- **Avatar**(圆形 + hover 编辑)
- **SearchInput**(圆角 14px,前缀图标)
- **Tag/Pill**(8px 圆角,5 种颜色:primary/secondary/tertiary/warning/error)
- **EmptyState**(emoji 大图标 + 文案 + CTA)

---

## 五、按模块的需求清单(每页字段级)

### 5.1 M00 用户中心(C 端:仪表盘/成长中心/设置/Modal)

#### C2 仪表盘 `/dashboard`

- **数据字段(store 中推断)**:
  ```ts
  userProfile: { avatar, nickname: '李晓', streakDays: 12 }
  todayChapter: { title, currentStep: 'reading', progress: 72, status: 'inProgress' }
  stories: [{ id, title, type, cover, chaptersDone, totalChapters, cover: 渐变色 }]
  aiSuggestion: { body: string, ctaLabel, ctaTo }
  stats: { activeDays: 18, studyHours: 56, learnedChapters: 25, vocabSize: 3850 }
  journey: { current: 'B1', levels: ['A1','A2','B1','B2','C1'], progress: 72 }
  ```
- **布局**:顶部问候 + 2 个大按钮 → 12-grid Bento(左 8:今日章节 + 故事库 3 卡) → (右 4:AI 紫卡 + 4 统计格 + 学习旅程)
- **Vue 关注点**:
  - 路由进入即 fetch `user/dashboard.summary`
  - 学习旅程可点击直接跳到 `/story-center?cefr=B1`

#### C8 成长中心 `/profile`

- **数据字段**:
  ```ts
  userProfile: 同上
  stats: { chaptersRead, studyHours, vocabSize, level: 'B1.2' }
  radar: { vocabulary, grammar, listening, speaking, reading }  // 100 进制
  heatmap: { weeks: 40, days: 7, intensity: 0-4 }
  completedSeries: [{ id, title, cover, totalChapters, done: true }]
  engineConfig: { openaiKey, deepseekKey, asrModel, ttsVoice }
  ```
- **布局**:Profile Banner(头像+姓名+等级徽章+连续火焰+编辑) → 12-grid Bento(4 统计 / 雷达 / AI 紫卡) → 一致性热力图 → 已完成系列 → 我的生词本入口 → 引擎配置卡
- **Vue 关注点**:
  - 热力图建议用 SVG 或 `<canvas>` 渲染 280 个 cell
  - 引擎配置项提交时调 `user/settings.update` (PII 加敏感字段,不要写日志)

#### C9 设置 `/settings`

- **表单字段**(共 6 个分区):
  ```ts
  profile: { nickname, email, avatar }
  learning: {
    accent: 'us' | 'uk'           // 口音评测
    listeningSpeed: '0.75x' | '1.0x' | '1.25x' | '1.5x'
    dailyReminder: { enabled: boolean, time: '20:00' }
  }
  notifications: { email: boolean, push: boolean }
  aiAndTheme: {
    aiModel: 'deepseek-v3' | 'gpt-4o' | 'siliconflow'
    language: 'en' | 'zh'
    theme: 'light' | 'dark'
  }
  privacy: { publicProfile: boolean, anonymousRanking: boolean }
  account: { changePassword, logout }
  ```
- **Vue 关注点**:
  - 表单拆为 6 个独立 sub-form,共用 `<SectionCard>` 包装
  - 切换 AI 模型需弹二次确认(M09 AI 监控联动)
  - 用户输入 API Key 时前端做轻量脱敏(只显示末 4 位)

#### C11 今日学习提醒 Modal

- 非独立路由,**全局 Modal**,在 `<App.vue>` 或 `Dashboard.vue` 顶层监听 `reminder.open` store state
- **字段**: `{ illustrationUrl, title='今日学习提醒', body, recommendedChapter: { id, title, duration }, primaryLabel='开始学习', secondaryLabel='稍后再说' }`
- **Vue 关注点**: 用 `<Teleport to="body">` 挂载,关闭恢复 body 滚动

---

### 5.2 M02 剧情阅读(C1 沉浸阅读 / C3 故事中心)

#### C1 沉浸式阅读 `/learn/reading/:chapterId`

- **数据字段**:
  ```ts
  chapter: {
    id, title: '第05章：商务面试',
    cefr: 'B1', tag: '商务', duration: 45,            // 顶部徽章
    progress: 72,                                       // 进度条
    paragraphs: [{ html, interactiveWordIds: string[] }],  // 含可点词
    interactiveWords: [{                                 // 高亮词
      id, word, range: { start, end }, pos, meaning,
      phonetic, example
    }],
    aiInsight: { text: string }                         // 右侧 AI 洞察卡
  }
  ```
- **交互**:点击词 → JS `highlightWord()` 同步高亮右侧 vocab 卡片 + `scrollIntoView`
- **底部固定**: `阅读进度 72%` + `下一步：听力实验室` CTA (推进 step state)

#### C3 故事中心 `/story-center`

- **数据字段**:
  ```ts
  filters: { categories: ['全部','校园','商务','旅行','浪漫','科幻'], active: string }
  continueCard: { title: 'Coffee Shop Conversations', chapter: 3, progress: 65, steps: 5 }
  featuredCard: { title: 'The Business Interview', subtitle, cover, chapters: 12, duration: 45, cefr: 'B2', isFeatured: true }
  ```
- **布局**:Header → 6 chip 横向 → 12-grid Bento(左:继续学习 + Hero 大卡)
- **Vue 关注点**: chip 切换时只刷新左列"继续学习"卡片,不重载右列 hero

---

### 5.3 M03 口语(C5 角色扮演)

- **数据字段**:
  ```ts
  session: {
    chapterId, step: 'speaking',
    messages: [{
      from: 'ai' | 'user', avatar: string, text: string,
      transcript?: string, audioUrl?: string
    }],
    liveTranscript: string,        // 实时转写
    score: {
      total: 92, label: '优秀',
      pronunciation: 95, grammar: 88, vocabulary: 90, fluency: 94
    },
    coachTips: [{ type: 'success'|'info', title: string, body: string }]
  }
  ```
- **布局**:4 步进度 → 左 8 对话气泡流 + 实时转写卡 + 波形动画 + 大型 mic 按钮(88px) → 右 4 SVG 评分环 + 4 进度条 + AI 教练紫卡
- **交互**:mic 按钮 `等待录音 → 录音中(红色) → 评分加载 → 重新录制`，按下时 `animate-ping` 脉冲
- **Vue 关注点**:
  - 实时转写用 `MediaRecorder + SpeechRecognition` 或 WebSocket
  - 评分提交后立即显示到进度条动画(数字滚动 800ms)

---

### 5.4 M04 听力(C6 巴黎咖啡馆)

- **数据字段**:
  ```ts
  scene: { id, name: '巴黎咖啡馆', order: 4, totalDuration: 240 }
  audio: { src, currentTime: 84, totalTime: 240, speed: '1.0x', isPlaying: false }
  waveform: { bars: number[], activeIndex: number }     // 60 条
  transcript: [{ id, text, startTime, endTime, isActive: boolean }]
  aiCoachCard: { tip: string, ctaLabel: '发音练习' }
  expressions: [{ text, translation, audioUrl }]         // 常用表达
  ```
- **布局**:4 步进度(听力 active) → 左 8 Tabs(盲听/精听/听力原文/跟读) + 大型播放器(60 条波形) + 控制条(replay_10/play/forward_10/倍速) + 法语 transcript 滚动 → 右 4 AI 教练紫卡 + 3 表达卡
- **Vue 关注点**:
  - 波形 60 条 bar 用 `Array.from({length:60})` 生成,activeIndex 走计时器
  - 倍速切换用 `<audio>.playbackRate`
  - Tabs 切换对应步骤状态机切换

---

### 5.5 M05 写作(C7 写作工坊)

- **数据字段**:
  ```ts
  task: {
    chapter: '第05章', title: '写作工坊',
    prompt: '面试后写一封感谢信', targetWords: '120-180'
  }
  draft: { content: '', wordCount: 0 }
  aiFeedback: {
    total: 92,
    grammar: 95, vocabulary: 88, coherence: 94,
    rewrite: { before: string, after: string }       // 改写对比
  }
  celebration: { experienceGained: 120, vocabGained: 35, onNext: Function }
  resources: [{ title: '商务邮件模板', desc }]    // 右栏
  ```
- **布局**:4 步进度(写作 active) → 左 2/3 任务头 + textarea(500px,无焦点环) + 底栏(字数 + 分析草稿按钮) + AI 反馈卡(综合 + 三维度 + 改写对比) + 庆祝 banner(绿) → 右 1/3 aside 实用资源 3 项 + 提示图卡
- **Vue 关注点**:
  - textarea 字符实时统计用 `computed(() => draft.content.length)`
  - "分析草稿"按钮调用 `writing.aiReview()` → 返回后填充 aiFeedback

---

### 5.6 M11 公共服务(C4 生词本 / C10 异常态)

#### C4 生词本 `/notebook`

- **数据字段**:
  ```ts
  vocabList: [{
    id, word, cefr: 'C2', phonetic, pos, meaningZh,
    dateAdded: '2023-10-24', englishDef, example,
    source: { chapterTitle }
  }]   // 8 张展开卡
  filters: ['全部','阅读','听力','口语','写作']
  stats: { total: 1284, todayNew: 12, thisWeek: 86, mastery: 92 }
  dailyTarget: { progress: 80 }
  aiSuggestion: { body: string }
  ```
- **交互**:卡片 `click → classList.toggle('card-expanded')` 折叠展开,播放按钮 `volume_up → pause`
- **Vue 关注点**:
  - 折叠展开用 `<details>` 或 v-model 控制的 `isExpanded`
  - 卡片高度可展开,影响下方布局,需用 grid + fr 防止抖动

#### C10 异常态合集

- 三态合一页(JS `showState()` 切换),或拆 3 页共享一个布局壳
- **字段**:
  ```ts
  errorStates: {
    '404': { code: '404', title: '页面未找到', body: '抱歉...', primaryAction: '返回首页', secondaryAction: '探索故事' },
    'empty': { title: '暂无内容', body: '还没有收藏的故事', cta: '探索故事' },
    'network': { icon: 'wifi_off', title: '连接失败', body: '网络连接出现问题...', primary: '重试', secondary: '返回首页', statusDot: '正常' }
  }
  ```

---

### 5.7 B 端 M06 内容管理(B1 内容库 / B2 编辑器 / B4 待发布项)

#### B1 内容库 `/admin/content`

- **数据字段**:
  ```ts
  stories: [{
    id, title, subtitle, cefr: 'B2'|'A2'|'C1'|'B1',
    chapterCount, studyDuration, cover, updatedAt, status
  }]
  filters: ['全部','商务','校园','旅行','餐饮','酒店']
  pagination: { page, pageSize, total: 24 }
  ```
- **交互**:卡片 hover 浮层显示 [编辑 / 管理章节 / 预览 / 删除] 4 个按钮
- **Vue 关注点**:
  - 卡片 hover 浮层用 `:hover` 控制的 opacity 切换
  - 筛选 chip + 搜索 + 分页 三个状态需要 sync 进 query string

#### B2 编辑器 `/admin/editor/:storyId?`

- **三栏布局 + 5 Tabs** 是核心:
- **左栏(2/12)**:章节目录列表(01-05,可拖拽),点击切换当前编辑章节
- **中栏(7/12)**:故事元数据卡 + 5 Tabs(阅读/听力/词汇/口语/写作)
  - **元数据字段**: title, subtitle, cefrLevel, estimatedTime, tags[]
  - **阅读 Tab**: paragraphs: { enText, zhText }[], coreSentences: [{ en, culturalNote }]
  - **听力 Tab**: audioFile: { name, size, url }, subtitleFile: File | null, aiGenerateSubtitle: boolean
  - **词汇 Tab**: vocabulary: [{ word, phonetic, meaning, example }]
  - **口语 Tab**: aiRole: { name: 'Lyra 教授', prompt: string }, greetings: string, farewells: string
  - **写作 Tab**: tasks: [{ prompt, requirements: string[], aiPromptTemplates: string[] }]
- **右栏(3/12)**:故事设置(状态、作者、创建时间、最后修改) + AI 洞察卡
- **Vue 关注点**:
  - 5 Tabs 切换对应不同表单组件,用 `<component :is="currentTab">`
  - 拖拽排序用 `vue-draggable-plus` 或 `vuedraggable`
  - 自动保存:每 30s 或 Tab 切换前自动 PATCH

#### B4 控制面板 `/admin/dashboard`

- **布局**:欢迎区 → 4 统计卡(带涨跌徽章) → 快速操作 4 按钮 → 12-grid Bento(左:最近故事+待发布 / 右:最近动态时间线)
- **数据字段**:
  ```ts
  stats: { storyCount, chapterCount, publishedCount, draftCount }   // 带 +x% trend
  recentStories: [{ id, title, cefr, chapters, status }]
  pendingPublish: [{ id, title, modifiedBy, modifiedAgo }]
  activityFeed: [{ type: 'new'|'edit'|'publish'|'delete', actor, target, timeAgo }]
  ```
- **Vue 关注点**:
  - 时间线用 `<Timeline>` 组件,圆点颜色按 type
  - ⚠️ 此页用了独立 tailwind 配置(glass-nav, #F7F8FC),与 B1-B3 不一致,建议前端统一

---

### 5.8 B 端 M08 用户管理(B3)

- **主表格字段**:
  ```ts
  userTable: {
    columns: ['头像/昵称/邮箱','学习等级','已完成故事','章节数','学习时长','连续学习','最近登录'],
    rows: [{
      id, nickname, email, avatar,
      cefr: 'B2 Upper Int' | 'C1 Advanced' | 'A2 Elementary' | 'B1 Intermediate',
      completedStories, chapterCount, studyHours, streakDays, lastSeenAgo
    }],
    filters: { cefr, status: 'active'|'inactive'|'restricted' },
    pagination: { page, pageSize, total: 1284 }
  }
  ```
- **抽屉字段**(点击行展开,右侧 500px Drawer):
  ```ts
  userProfile: { avatar, nickname, badge: '高级计划', cefr, streakDays, ranking }
  radar: { 词汇, 语法, 听力, 口语, 阅读 }       // SVG 五维
  growth: { monthly: number }                   // 柱状图
  completedStories: [{ title, chapterInfo }]
  recentAIInteractions: [{ prompt, response }]
  drawerActions: ['通知', '禁用', '还原']
  ```

---

### 5.9 AI/降级 相关(V3 文档已明确 + UI 强化)

- C5 口语评分页:有紫色 AI 卡; **零 AI 模式**:UI 提示"评分模式待 AI 服务可用"
- C7 写作工坊:有 AI 反馈卡;零 AI 时替换为"参考答案对照"
- B2 编辑器:有 `bg-secondary` 紫色"自动生成字幕 (AI)"按钮
- B3 用户抽屉:有"最近 AI 互动"展示区
- C9 设置:有 AI 模型选择(DeepSeek v3 / OpenAI GPT-4o / SiliconFlow)
- C8 成长中心:有 API Key 配置(OpenAI / DeepSeek) — 推断与 M09 共享降级配置

---

## 六、数据模型推断(Pinia Store Shape)

> 以下为基于 UI 字段反推的 store shape,**非最终**,需产品确认。

### 6.1 userStore

```ts
export interface UserProfile {
  id: string
  nickname: string
  email: string
  avatar: string
  cefr: 'A1' | 'A2' | 'B1' | 'B2' | 'C1' | 'C2'
  cefrScore: number             // 如 B1.2
  streakDays: number
  joinedAt: string              // ISO
  plan: 'free' | 'premium'
}

export interface UserSettings {
  learning: {
    accent: 'us' | 'uk'
    listeningSpeed: '0.75x' | '1.0x' | '1.25x' | '1.5x'
    dailyReminder: { enabled: boolean, time: string }
  }
  notifications: { email: boolean; push: boolean }
  aiAndTheme: {
    aiModel: 'deepseek-v3' | 'gpt-4o' | 'siliconflow'
    language: 'en' | 'zh'
    theme: 'light' | 'dark'
  }
  privacy: { publicProfile: boolean; anonymousRanking: boolean }
  apiKeys: { openai?: string; deepseek?: string }   // 加密存储
  asrModel: 'whisper-1' | 'local-whisper'
  ttsVoice: 'alloy' | 'echo' | 'nova'
}

export interface UserStats {
  activeDays: number
  studyHours: number
  learnedChapters: number
  vocabSize: number
  radar: { vocabulary: number; grammar: number; listening: number; speaking: number; reading: number }
  heatmap: HeatmapCell[][]                 // 40 周 × 7 天
  recentActivity: ActivityItem[]
}
```

### 6.2 storyStore / chapterStore

```ts
export interface Story {
  id: string
  title: string
  subtitle?: string
  cover: string                       // 渐变色或图片 URL
  cefr: 'A1' | 'A2' | 'B1' | 'B2' | 'C1' | 'C2'
  tags: string[]                      // ['商务', 'B1', ...]
  estimatedTime: number               // 分钟
  totalChapters: number
  status: 'draft' | 'published' | 'pending'
  authorId: string
  updatedAt: string
  progress?: number                   // 0-100 (用户进度,可选)
}

export interface Chapter {
  id: string
  storyId: string
  order: number                       // 01, 02...
  title: string
  cefr: 'B1' | ...
  paragraphs: { enText: string; zhText?: string }[]
  interactiveWords: InteractiveWord[]
  audio?: { src: string; duration: number; waveform: number[] }
  transcript?: TranscriptLine[]
  vocabulary: VocabItem[]
  speakingConfig?: { aiRole: string; prompt: string; greetings: string; farewells: string }
  writingTasks?: WritingTask[]
}
```

### 6.3 vocabularyStore

```ts
export interface VocabItem {
  id: string
  word: string
  phonetic: string
  pos: string                         // noun, verb, adj...
  meaningZh: string
  englishDef: string
  example: string
  cefr: 'A1' | 'A2' | 'B1' | 'B2' | 'C1' | 'C2'
  sourceChapterId: string
  dateAdded: string                   // ISO
  isStarred: boolean
  masteryLevel: 0 | 1 | 2 | 3 | 4
  audioUrl?: string
}
```

### 6.4 learnStore(运行时学习会话状态)

```ts
export interface LearnSession {
  mode: 'reading' | 'listening' | 'speaking' | 'writing'
  chapterId: string
  currentStep: 1 | 2 | 3 | 4
  progress: number                    // 0-100
  speaking?: {
    liveTranscript: string
    audioBlob?: Blob
    score?: { total: number; pronunciation: number; grammar: number; vocabulary: number; fluency: number }
  }
  writing?: {
    draft: string
    wordCount: number
    feedback?: { total: number; grammar: number; vocabulary: number; coherence: number; rewrite?: { before: string; after: string } }
  }
  startedAt: string
  elapsedMs: number
}
```

### 6.5 adminStore(仅 B 端)

```ts
export interface AdminStats {
  storyCount: number; chapterCount: number
  publishedCount: number; draftCount: number
  trends: { stories: '+12%'; chapters: '+5%'; published: '+2'; drafts: 'stable' }
  recentStories: StoryLite[]
  pendingPublish: { id: string; title: string; modifiedBy: string; modifiedAgo: string }[]
  activityFeed: { type: string; actor: string; target: string; timeAgo: string }[]
}
```

### 6.6 reminderStore(全局 Modal)

```ts
export interface ReminderState {
  open: boolean
  illustration?: string
  title: string
  body: string
  recommended?: { chapterId: string; title: string; duration: number }
  primaryLabel?: string
  secondaryLabel?: string
}
```

---

## 七、Vue 工程脚手架建议

### 7.1 推荐目录结构

```
frontend/
├── index.html
├── package.json
├── vite.config.ts
├── tsconfig.json
├── tailwind.config.ts                  ← 从 ui设计/stitch 的 tailwind-config 复制
├── postcss.config.js
├── src/
│   ├── main.ts
│   ├── App.vue
│   ├── router/index.ts                  ← 见 §三 路由表
│   ├── api/
│   │   ├── auth.ts
│   │   ├── story.ts
│   │   ├── vocabulary.ts
│   │   ├── learn.ts                    ← 学习会话(评分/批改)
│   │   ├── user.ts
│   │   ├── stats.ts
│   │   └── admin.ts                    ← B 端
│   ├── stores/                          ← Pinia
│   │   ├── user.ts
│   │   ├── story.ts
│   │   ├── vocabulary.ts
│   │   ├── learn.ts
│   │   ├── reminder.ts
│   │   └── admin.ts
│   ├── components/
│   │   ├── layout/        # TopNavBar, Footer, StudioTopNavBar, SidebarLayout
│   │   ├── learn/         # ProgressStepper, ChapterHeader, WaveformPlayer, ProgressRing, RadarChart, Heatmap, SpeakingBubble, WritingEditor, ListeningTabs
│   │   ├── data/          # StatTile, Heatmap, RadarChart, ActivityTimeline
│   │   ├── admin/         # StatCard, CEFRBadge, StatusBadge, DataTable, AICard, Drawer, EditorTabs, StoryCoverCard, FilterChip
│   │   ├── vocab/         # VocabularyCard, VocabListItem
│   │   ├── ai/            # AIContainer, AIInsight, AIFeedback
│   │   └── ui/            # PrimaryButton, Card, Switch, Avatar, SearchInput, Tag, Modal, EmptyState
│   ├── views/
│   │   ├── c1/Reading.vue
│   │   ├── c2/Dashboard.vue
│   │   ├── c3/StoryCenter.vue
│   │   ├── c4/Notebook.vue
│   │   ├── c5/Speaking.vue
│   │   ├── c6/Listening.vue
│   │   ├── c7/Writing.vue
│   │   ├── c8/Profile.vue
│   │   ├── c9/Settings.vue
│   │   ├── c10/ErrorState.vue
│   │   └── admin/
│   │       ├── Dashboard.vue
│   │       ├── Content.vue
│   │       ├── Editor.vue
│   │       └── Users.vue
│   ├── mocks/                          ← 临时 mock,后端 ready 后删
│   │   ├── stories.ts
│   │   ├── chapters.ts
│   │   ├── vocabulary.ts
│   │   └── users.ts
│   ├── types/                          ← TS 类型,与 §六 对齐
│   │   ├── user.ts
│   │   ├── story.ts
│   │   ├── vocabulary.ts
│   │   ├── learn.ts
│   │   └── admin.ts
│   ├── assets/
│   ├── styles/
│   │   ├── tailwind.css
│   │   ├── tokens.scss                 ← 从 V5 设计规范提取 CSS Variables
│   │   └── animations.css
│   └── utils/
│       ├── format.ts                   ← 日期、时长、CEFR 标签
│       └── audio.ts                    ← WebAudio + 波形抽样
└── tests/
    └── unit/
```

### 7.2 依赖推荐(Vue 3 主流栈)

```json
{
  "dependencies": {
    "vue": "^3.4",
    "vue-router": "^4.3",
    "pinia": "^2.1",
    "@vueuse/core": "^10",
    "axios": "^1.6",
    "tailwindcss": "^3.4",
    "@headlessui/vue": "^1.7",         // 无样式 a11y 组件
    "@heroicons/vue": "^2.1",          // 备用图标
    "echarts": "^5.4",                  // 雷达/热力图/折线
    "wavesurfer.js": "^7",              // 波形可视化
    "vue-draggable-plus": "^0.5",       // B2 章节目录拖拽
    "nanoid": "^5"                      // id 生成
  }
}
```

### 7.3 样式 Token(从 V5 设计规范提 CSS Vars)

```css
:root {
  /* 颜色 - 与 Stitch tailwind-config 对齐 */
  --color-primary: #2650cf;
  --color-primary-fixed: #dce1ff;
  --color-primary-container: #456aea;
  --color-secondary: #5f3add;          /* AI 紫 */
  --color-secondary-container: #7857f8;
  --color-tertiary: #006b27;
  --color-surface: #fcf8fb;
  --color-surface-container: #f0edef;
  --color-on-surface: #1b1b1d;
  --color-outline-variant: #c4c5d6;

  /* 字体 */
  --font-sans: 'Inter', -apple-system, BlinkMacSystemFont, 'PingFang SC',
               'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;

  /* 圆角 */
  --r-card: 0.75rem;        /* 12px 主 */
  --r-card-lg: 1.25rem;     /* 20px 大卡 */
  --r-card-xl: 1.5rem;      /* 24px 容器卡 */

  /* 间距 */
  --s-1: 0.25rem;  --s-2: 0.5rem;  --s-3: 1rem;  --s-4: 1.5rem;  --s-6: 2.5rem;
}
```

### 7.4 路由守卫(粗略)

- `/learn/*` 路由:需要已登录 + 至少一次能力诊断完成
- `/admin/*` 路由:需要 admin role
- 未登录访问任何路由 → 重定向 `/?next=...`(可在登录后处理)

### 7.5 Mock 数据组织建议

- `src/mocks/stories.ts` 至少 4 条(覆盖 B2/A2/C1/B1 不同等级),用于 B1 内容库 + C3 故事中心
- `src/mocks/chapters.ts` 至少 1 章完整内容(对应 C1 / C5 / C6 / C7 同源)
- `src/mocks/vocabulary.ts` 8 词(C4 生词本数据)
- `src/mocks/users.ts` 4 用户(B3 用户表数据)

### 7.6 与后端对接约定

后端若为 SpringBoot + MySQL + Redis(V3 文档已锁定):
- API 基础路径:`/api/v1/*`
- 鉴权: JWT,放在 `Authorization: Bearer <token>`
- 错误统一格式: `{ code: number, message: string, data?: any }`
- 长任务(口语评分、写作批改): 异步 + 轮询,前端用 `setInterval(poll, 2s)`
- 大文件(音频上传):分片上传 `/api/v1/upload/chunk`

---

## 八、与 V5 文档的差异点(产品需确认)

> 以下为本次 UI 反推与 `语镜UI设计规范.md` (V5.0) 的差异,**建议产品确认后回填**。

### 8.1 内容差异

| 序号 | 差异点 | V5 描述 | UI 实际呈现 | 建议 |
|----|------|-------|---------|----|
| 1 | B 端独立色板 | V5 未提及 B4 独立配色 | B4 控制面板使用独立 tailwind(glass-nav + #F7F8FC + 64px),与 B1-B3 不一致 | **统一 B 端配色**,B4 改用 B1-B3 同款 |
| 2 | "商务" vs "B2 Upper Int" | V5 中文枚举 | C1/C3/B1/B4 英文 CEFR 标签混用 | 统一为双语 `<CEFRBadge :level="..." :showEn="true">` |
| 3 | 主色为 #5B6CFF 还是 #2650cf | V5 主色 #6C8EEF | UI 用 Tailwind primary #2650cf,而 C4/C9/C11 用了 brand-blue #5B6CFF | **统一为 #2650cf**,删除 brand-blue 别名 |
| 4 | 是否含 M01 能力诊断 | V5 列出能力诊断页 | UI 11 页**未生成**该页 | 需后续追加 B1 能力诊断页设计 |
| 5 | M02 听力 vs M04 听力 | V5 把听力独立成 M04 | UI 把听力放在 `/learn/listening/:chapterId` 与阅读同源(绑定剧情) | 沿用 V5 模块归属,但路由层级明确显示 |
| 6 | Tab Bar 4 项布局(C 端首页) | V5 指定底部 4 Tab (首页/听力/口语/我的) | UI 用顶部 3 Tab + 顶部 Logo(无底部 Tab) | **统一为顶部 3 Tab**(首页/故事中心/成长中心) |
| 7 | 引擎配置位置 | V5 仅在设置提到 | C8 成长中心底部**有**引擎配置卡,C9 设置页**有**AI 模型选择 | 把 API Key 合并到 C9 设置;C8 不显示 |

### 8.2 命名差异

| V5 命名 | UI 实际命名 | 建议 |
|-------|---------|----|
| 用户中心 / 个人中心 | "个人中心" / "成长中心" | 统一为"**成长中心**" |
| 故事中心 / 故事线 | "故事中心" / "故事库" | 统一为"**故事中心**" |
| 生词本 | "生词本" / "笔记本" | 统一为"**生词本**" |

### 8.3 UI 组件层 V5 未明确、UI 中已具体定义

- `<WaveformPlayer>`:60 条 bar + activeIndex 灰色化机制 → 可封装
- `<ProgressRing>`:SVG 圆环 + 中心数字 → 可封装
- `<Drawer>`:右侧 500px + ESC 关闭 → 可封装
- `<Modal>`:rounded-[24px] + 推荐卡 + 双 CTA → 可封装
- `<Heatmap>`:JS `document.write` 动态生成 cell → 建议改用 Vue 反应式

---

## 九、待澄清问题(Follow-up)

> 标 ❓ = 必须由产品/用户答复;⚠️ = 建议确认

### ❓ 必须澄清

1. **B4 控制面板是否对齐 B1-B3 配色**:目前完全不同的 tailwind 配置,前端如何选?
2. **是否补充 M01 能力诊断页设计**:UI 11 页中缺失
3. **API Key 存放在前端 localStorage 还是后端**:V5 文档与 UI 都提及,但未明确存储位置
4. **口语评分是否走前端 WebAudio + ASR 还是后端代理**:影响 WebSocket 是否需要
5. **异常态合集是单页切换还是 3 个路由**:UI 用 JS 切换,但作为 Vue Router 拆分更利于 SEO

### ⚠️ 建议确认

6. **品牌主色**:最终用 #2650cf 还是 #5B6CFF(Stitch 出现了两套)?
7. **底部 Tab Bar**:是否真的取消(UI 全部用顶部),还是 V5 的移动端 Tab 仍是未来规划?
8. **写作工坊的"line-through 改写对比"**:是 AI 自动产出还是用户手动写后比对?
9. **AI 模型下拉只列 3 家还是动态加载**:从 UI 看是静态 enum
10. **B 端首页应叫"控制面板"还是"Dashboard"**:UI 标题用"控制面板",但混用英文 DataTable/Heatmap
11. **生词本的 masteryLevel 字段**:UI 没显示,但状态栏有"92% 掌握",需确认如何计算

---

## 十、文件交付说明

### 本文档

- **路径**:`e:\claude-project\选题\语镜UI需求实现清单.md`
- **版本**:V6.0,2026-07-17
- **与现有 4 份文档关系**:并列存在,前端工程师主要参考本文档,**不修改**现有 4 份。

### 上游文档(未修改)

- `语镜需求分析文档.md`(V3.0) — 产品定位
- `语镜功能模块文档.md`(V3.0) — 13 模块 + AI 依赖度
- `语镜UI设计规范.md`(V5.0) — 设计系统
- `详细功能页面描述.md`(V1.0) — Stitch 提示词

### 不在本次范围(未动)

- `ui设计/stitch/` HTML 源稿
- `frontend/` 当前产物(HTML 静态稿)
- `需求PRD/选题/` 空目录(建议后续正式 PRD 落地到此)

---

> **文档结束**
>
> 本清单是语镜项目从"HTML 静态稿"向"Vue 3 前端工程"过渡的实施级文档。工程师据此可获得:15 页路由表、14+ 复用组件、6 大 Pinia store shape、Tailwind token、目录结构、依赖清单、待确认问题清单。建议作为 Sprint 0 启动会的输入文件。
