# Lexical Spark

> Story-driven AI English learning platform. Built strictly to UI design drafts (HTML in `../lexical_spark_*/`). No redesigns, no UI creativity — only fidelity.

## Stack

- **Vue 3** (Composition API, `<script setup>`)
- **Vite** + **TypeScript**
- **Vue Router 4** (lazy routes, layout meta)
- **Pinia** (7 stores: user / story / vocabulary / learn / settings / admin / reminder)
- **Element Plus** — base components only, never as page chrome
- **TailwindCSS** — colors and tokens come from `src/theme/index.ts`, do NOT hardcode hex
- **Axios** + mock routing (`ENABLE_MOCK = true` while no backend)
- **ECharts** — only for Profile growth/radar/heatmap visualizations

## Project principles

1. **100% UI fidelity.** Anything visual must come from one of the 15 HTML drafts in `../lexical_spark_*/code.html` (C-end) or `../lexical_spark_studio_*/code.html` (B-end / Studio).
2. **No design creativity.** Do not recolor, reposition, restructure, or "improve" anything. If unsure, ask the user.
3. **Component-first.** Every page is broken into small `.vue` components, organized under `src/components/{layout,learn,admin,ui,vocab,ai,data}`.
4. **One file = one concern.** No monolithic pages. A page imports its sub-components from a sibling `components/` folder.
5. **Tokens only.** Colors / spacing / radius come from `src/theme/index.ts`. Page-level CSS may only use Tailwind utility classes.
6. **Mock-first.** All API calls go through `src/services/`, which currently short-circuits to a mock router. When the Spring Boot backend is ready, flip `ENABLE_MOCK = false` and the same call sites work.

## Quick start

```bash
cd frontend/lexical_spark
npm install
npm run dev          # http://localhost:5173
npm run type-check   # tsc --noEmit
npm run build        # production bundle
```

## Directory map

```
frontend/lexical_spark/
├── DESIGN.md              ← UI design system spec (do not move / delete)
├── package.json           ← Vue 3 + Vite + Pinia + Element Plus + Tailwind + ECharts
├── vite.config.ts
├── tsconfig.json          ← strict, paths: { "@/*": ["src/*"] }
├── tsconfig.node.json
├── tailwind.config.js     ← brand/brand surface/spark/text/etc. from src/theme
├── postcss.config.js
├── index.html             ← Inter + Material Symbols CDN, root #app
├── public/
│   └── favicon.svg
└── src/
    ├── main.ts                     ← createApp + Pinia + Router + Element Plus
    ├── App.vue                     ← <router-view />
    ├── env.d.ts                    ← .vue type shim
    │
    ├── theme/
    │   └── index.ts                ← SINGLE SOURCE OF TRUTH for tokens
    │
    ├── router/
    │   └── index.ts                ← 17 routes (11 C-end + 3 errors + 1 diagnostic + 4 admin) - 1 fallback
    │
    ├── stores/
    │   ├── index.ts                ← re-exports all 7 stores
    │   ├── user.ts                 ← profile / settings / stats
    │   ├── story.ts                ← stories list + chapter cache
    │   ├── vocabulary.ts           ← notebook + SRS (mastery calc lives here)
    │   ├── learn.ts                ← runtime learning session per chapter
    │   ├── settings.ts             ← persistent UI prefs (localStorage)
    │   ├── admin.ts                ← Studio state
    │   └── reminder.ts             ← Today's-reminder modal state
    │
    ├── services/
    │   ├── http.ts                 ← axios + interceptors + mock-aware `api()`
    │   ├── mock.ts                 ← mock router + MOCK_NAMES enum
    │   └── index.ts                ← public exports
    │
    ├── types/
    │   ├── index.ts
    │   ├── user.ts                 ← UserProfile / CEFR / settings / stats / heatmap
    │   ├── story.ts                ← Story / Chapter / Paragraph / InteractiveWord / audio
    │   ├── vocabulary.ts           ← VocabItem / SRS review weights + mastery calc
    │   ├── learn.ts                ← LearnSession (reading/listening/speaking/writing)
    │   ├── admin.ts                ← AdminStoryRow / AdminUserRow / activity / stats
    │   └── reminder.ts             ← ReminderState
    │
    ├── layouts/
    │   ├── index.ts                ← re-exports
    │   ├── DefaultLayout.vue       ← TopNav + main + optional footer
    │   ├── LearnLayout.vue         ← LearnHeader + StepProgress + main
    │   ├── AdminLayout.vue         ← StudioNav + main
    │   ├── ErrorLayout.vue         ← centered full-bleed
    │   └── BlankLayout.vue         ← no chrome (Diagnostic)
    │
    ├── components/
    │   ├── layout/
    │   │   └── TopNav.vue          ← used by DefaultLayout (placeholder, fills per page)
    │   ├── learn/
    │   │   ├── LearnHeader.vue     ← sticky header for C1/C5/C6/C7
    │   │   └── StepProgress.vue    ← 4-step progress indicator
    │   ├── admin/
    │   │   └── StudioNav.vue       ← 4-tab Studio navigation
    │   └── ui/
    │       └── PagePlaceholder.vue ← temporary shell used by all views
    │
    ├── assets/
    │   └── styles/
    │       └── global.css          ← Tailwind directives + reset + scrollbar + focus ring
    │
    └── views/
        ├── errors/
        │   ├── NotFound.vue        ← 404
        │   ├── Empty.vue           ← Empty state
        │   └── Network.vue         ← Network error
        ├── c1-reading/Reading.vue
        ├── c2-dashboard/Dashboard.vue
        ├── c3-story-center/StoryCenter.vue
        ├── c4-notebook/Notebook.vue
        ├── c5-speaking/Speaking.vue
        ├── c6-listening/Listening.vue
        ├── c7-writing/Writing.vue
        ├── c8-profile/Profile.vue
        ├── c9-settings/Settings.vue
        ├── c-diagnostic/Diagnostic.vue   ← M01 ability diagnostic
        └── admin/
            ├── AdminDashboard.vue
            ├── AdminContent.vue          ← Story Studio list
            ├── AdminEditor.vue           ← Story Editor (Reading/Listening/Vocab/Speaking/Writing tabs)
            └── AdminUsers.vue
```

## Color tokens (single source of truth)

Defined in `src/theme/index.ts` and surfaced via `tailwind.config.js`:

| Token           | Value      | Usage                                  |
|-----------------|------------|----------------------------------------|
| `brand`         | `#5B6CFF`  | Primary brand (Login, CTA, links)      |
| `brand.hover`   | `#4A5BEE`  | Hover state                            |
| `brand.background` | `#F7F8FC` | Page canvas                          |
| `brand.surface` | `#FFFFFF`  | Cards / TopNav surface                 |
| `brand.border`  | `#ECECEC`  | 1px dividers                           |
| `text.primary`  | `#1F2937`  | Body text                              |
| `text.secondary`| `#6B7280`  | Labels, metadata                       |
| `text.tertiary` | `#9CA3AF`  | Disabled / placeholder                 |
| `spark`         | `#7857F8`  | AI features only                       |
| `spark.surface` | `#F5F3FF`  | AI card backgrounds                    |
| `semantic.success` | `#10B981` | Success / completion check          |
| `semantic.warning` | `#F59E0B` | Pending / draft                     |
| `semantic.error` | `#EF4444`  | Errors                                 |

Never write `#5B6CFF` directly. Always use `bg-brand`, `text-brand`, `border-brand-border`, etc.

## Layouts by route meta

| Layout          | Used by                                                   |
|-----------------|-----------------------------------------------------------|
| `default`       | Dashboard / Story Center / Notebook / Profile / Settings  |
| `learn`         | Reading / Listening / Speaking / Writing                  |
| `admin`         | All `/admin/*` routes (Studio)                            |
| `error`         | 404 / Empty / Network                                     |
| `blank`         | Diagnostic (M01)                                          |

Layout is bound via `meta.layout` in `src/router/index.ts`. Each view wraps its content in the matching `<XxxLayout>`.

## Page-by-page build order

Per the agreed build sequence:

1. **Dashboard**        — `views/c2-dashboard/` → sub-components in `components/dashboard/` (HeroBanner.vue, QuickAction.vue, StoryCard.vue, ProgressCard.vue, ...)
2. **Story Center**     — `views/c3-story-center/` → `components/story-center/` (ContinueCard.vue, FilterChip.vue, FeaturedHero.vue, ...)
3. **Reading**          — `views/c1-reading/` → `components/reading/` (ReadingCanvas.vue, VocabSidebar.vue, InteractiveWord.vue, ...)
4. **Listening**        — `views/c6-listening/` → `components/listening/` (WaveformPlayer.vue, TranscriptLine.vue, ...)
5. **Speaking**         — `views/c5-speaking/` → `components/speaking/` (DialogBubble.vue, RecordControl.vue, ScoreRing.vue, ...)
6. **Writing**          — `views/c7-writing/` → `components/writing/` (WritingEditor.vue, AIFeedbackCard.vue, ...)
7. **Vocabulary Notebook** — `views/c4-notebook/` → `components/vocab/` (VocabCard.vue, VocabStats.vue, ReviewPanel.vue, ...)
8. **Settings**         — `views/c9-settings/` → `components/settings/` (ProfileSection.vue, SwitchRow.vue, ApiKeyField.vue, ...)
9. **Profile**          — `views/c8-profile/` → ECharts RadarChart / Heatmap / GrowthChart
10. **Diagnostic (M01)** — `views/c-diagnostic/`
11. **Studio pages**    — `views/admin/` → AdminDashboard / AdminContent / AdminEditor / AdminUsers

After all pages ship:
- **Mock data** — fill in real shapes per service module
- **Animations** — micro-interactions on hover/click per UI draft
- **Dark mode** — if requested
- **Responsive** — 1024px / 768px / mobile breakpoints
- **Spring Boot API** — flip `ENABLE_MOCK = false`, fill real endpoints

## Routes overview

| Path                            | Name              | Layout   |
|---------------------------------|-------------------|----------|
| `/dashboard`                    | Dashboard         | default  |
| `/story-center`                 | StoryCenter       | default  |
| `/notebook`                     | Notebook          | default  |
| `/profile`                      | Profile           | default  |
| `/settings`                     | Settings          | default  |
| `/diagnostic`                   | Diagnostic        | blank    |
| `/learn/reading/:chapterId`     | Reading           | learn    |
| `/learn/listening/:chapterId`   | Listening         | learn    |
| `/learn/speaking/:chapterId`    | Speaking          | learn    |
| `/learn/writing/:chapterId`     | Writing           | learn    |
| `/admin/dashboard`              | AdminDashboard    | admin    |
| `/admin/content`                | AdminContent      | admin    |
| `/admin/editor/:storyId?`       | AdminEditor       | admin    |
| `/admin/users`                  | AdminUsers        | admin    |
| `/error/404`                    | Error404          | error    |
| `/error/empty`                  | ErrorEmpty        | error    |
| `/error/network`                | ErrorNetwork      | error    |

## Status

- ✅ Project skeleton ready (router, stores, layouts, theme, types, services)
- 🟡 All 17 views currently show `PagePlaceholder.vue`
- ⏳ First page to build: **Dashboard** — awaiting go-ahead

## Related docs

- `DESIGN.md` — full UI design system spec
- `../../../选题/语镜UI需求实现清单.md` — page + component + data model implementation matrix
- `../../../ui设计/stitch/lexical_spark_*/code.html` — UI drafts (single source of visual truth)
