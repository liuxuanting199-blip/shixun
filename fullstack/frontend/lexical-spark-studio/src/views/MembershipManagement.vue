<template>
  <StudioLayout>
    <main class="studio-page pt-8 max-w-page_max_width mx-auto px-6 lg:px-10 pb-12">
      <header class="flex flex-col gap-5 md:flex-row md:items-end md:justify-between mb-8">
        <div>
          <p class="text-[11px] font-bold tracking-[.16em] text-accent">MEMBERSHIP OPERATIONS</p>
          <h1 class="mt-2 text-[30px] font-bold tracking-tight text-on-surface">会员与订单</h1>
          <p class="mt-1 text-on-surface-variant">管理会员有效期、开发环境订单与人工赠送记录。</p>
        </div>
        <button type="button" class="h-10 px-4 rounded-xl border border-outline-variant bg-white text-[13px] font-semibold text-on-surface transition-colors hover:bg-surface-container-low inline-flex items-center justify-center gap-2" @click="loadAll">
          <span class="material-symbols-outlined text-[18px]" :class="{ 'animate-spin': loading }">refresh</span>刷新数据
        </button>
      </header>

      <section class="grid grid-cols-2 lg:grid-cols-5 gap-4 mb-8">
        <article v-for="stat in overviewCards" :key="stat.label" class="rounded-[20px] border border-outline-variant/30 bg-white p-5 shadow-[0_8px_30px_rgba(52,39,111,0.05)]">
          <div class="w-10 h-10 rounded-xl flex items-center justify-center" :class="[stat.bg, stat.color]"><span class="material-symbols-outlined text-[20px]">{{ stat.icon }}</span></div>
          <strong class="mt-4 block text-[25px] leading-none tracking-tight text-on-surface">{{ stat.value }}</strong>
          <span class="mt-2 block text-[12px] text-on-surface-variant">{{ stat.label }}</span>
        </article>
      </section>

      <section class="rounded-[22px] border border-outline-variant/30 bg-white shadow-[0_8px_30px_rgba(52,39,111,0.05)] overflow-hidden">
        <div class="flex flex-col gap-4 border-b border-outline-variant/25 px-5 py-4 md:flex-row md:items-center md:justify-between">
          <div class="inline-flex w-fit rounded-xl bg-surface-container-low p-1">
            <button v-for="item in tabs" :key="item.key" type="button" class="h-8 rounded-lg px-3 text-[13px] font-semibold transition-all" :class="activeTab === item.key ? 'bg-white text-primary shadow-sm' : 'text-on-surface-variant hover:text-on-surface'" @click="switchTab(item.key)">{{ item.label }}</button>
          </div>
          <div v-if="activeTab === 'members'" class="relative w-full md:w-[280px]">
            <span class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-[18px] text-on-surface-variant">search</span>
            <input v-model.trim="keyword" class="h-10 w-full rounded-xl border border-outline-variant bg-surface px-10 pr-3 text-[13px] outline-none transition focus:border-primary focus:ring-4 focus:ring-primary/10" placeholder="用户名或邮箱" @keyup.enter="loadMembers" />
          </div>
          <div v-else class="inline-flex gap-1 rounded-xl bg-surface-container-low p-1">
            <button v-for="item in orderFilters" :key="item.key" type="button" class="h-8 rounded-lg px-3 text-[12px] font-semibold transition-all" :class="orderStatus === item.key ? 'bg-white text-primary shadow-sm' : 'text-on-surface-variant'" @click="orderStatus = item.key; orderPage = 1; loadOrders()">{{ item.label }}</button>
          </div>
        </div>

        <div v-if="notice" class="mx-5 mt-4 rounded-xl border px-4 py-3 text-[13px]" :class="notice.type === 'error' ? 'border-error/20 bg-error-container text-error' : 'border-tertiary/25 bg-tertiary-fixed text-on-tertiary-container'">{{ notice.text }}</div>
        <div v-if="loading" class="flex min-h-[280px] items-center justify-center gap-3 text-[13px] text-on-surface-variant"><span class="material-symbols-outlined animate-spin text-primary">progress_activity</span>正在加载会员数据…</div>

        <div v-else-if="activeTab === 'members'" class="overflow-x-auto">
          <table class="w-full min-w-[820px] text-left">
            <thead class="bg-surface-container-low/70 text-[11px] uppercase tracking-[.08em] text-on-surface-variant"><tr><th class="px-5 py-3 font-semibold">用户</th><th class="px-5 py-3 font-semibold">会员状态</th><th class="px-5 py-3 font-semibold">有效期</th><th class="px-5 py-3 font-semibold">最近权益来源</th><th class="px-5 py-3 text-right font-semibold">操作</th></tr></thead>
            <tbody class="divide-y divide-outline-variant/20">
              <tr v-for="member in memberRows" :key="member.id" class="transition-colors hover:bg-primary/5">
                <td class="px-5 py-4"><div class="flex items-center gap-3"><div class="flex h-9 w-9 items-center justify-center rounded-full bg-primary/10 text-[13px] font-bold text-primary">{{ (member.username || 'U').charAt(0).toUpperCase() }}</div><div><p class="font-semibold text-on-surface">{{ member.username || '未命名用户' }}</p><p class="mt-0.5 text-[12px] text-on-surface-variant">{{ member.email || '未绑定邮箱' }}</p></div></div></td>
                <td class="px-5 py-4"><span class="inline-flex rounded-full px-2.5 py-1 text-[11px] font-bold" :class="member.membershipActive ? 'bg-tertiary-fixed text-on-tertiary-container' : member.subscriptionType === 'premium' ? 'bg-warning-container text-warning' : 'bg-surface-container text-on-surface-variant'">{{ member.membershipActive ? '会员生效中' : member.subscriptionType === 'premium' ? '已到期' : '普通用户' }}</span></td>
                <td class="px-5 py-4 text-[13px] text-on-surface-variant">{{ member.subscriptionExpiresAt ? formatDateTime(member.subscriptionExpiresAt) : '—' }}</td>
                <td class="px-5 py-4 text-[13px] text-on-surface-variant">{{ planLabel(member.latestPlanCode) }}</td>
                <td class="px-5 py-4 text-right"><button type="button" class="h-9 rounded-lg border border-primary/20 px-3 text-[12px] font-semibold text-primary transition-colors hover:bg-primary hover:text-white" @click="openMemberAction(member)">{{ member.membershipActive ? '续期 / 调整' : '开通会员' }}</button></td>
              </tr>
              <tr v-if="memberRows.length === 0"><td colspan="5" class="px-5 py-16 text-center text-[13px] text-on-surface-variant">没有找到匹配用户</td></tr>
            </tbody>
          </table>
        </div>

        <div v-else class="overflow-x-auto">
          <table class="w-full min-w-[820px] text-left"><thead class="bg-surface-container-low/70 text-[11px] uppercase tracking-[.08em] text-on-surface-variant"><tr><th class="px-5 py-3 font-semibold">订单号</th><th class="px-5 py-3 font-semibold">用户</th><th class="px-5 py-3 font-semibold">套餐</th><th class="px-5 py-3 font-semibold">金额</th><th class="px-5 py-3 font-semibold">渠道</th><th class="px-5 py-3 font-semibold">状态</th><th class="px-5 py-3 font-semibold">创建时间</th></tr></thead><tbody class="divide-y divide-outline-variant/20"><tr v-for="order in orderRows" :key="order.id" class="transition-colors hover:bg-primary/5"><td class="px-5 py-4 font-mono text-[12px] text-on-surface">{{ order.orderNo }}</td><td class="px-5 py-4"><p class="font-semibold text-on-surface">{{ order.username }}</p><p class="text-[12px] text-on-surface-variant">{{ order.email || '—' }}</p></td><td class="px-5 py-4 text-[13px] text-on-surface-variant">{{ planLabel(order.planCode) }}</td><td class="px-5 py-4 font-semibold text-accent">¥{{ ((order.amountFen || 0) / 100).toFixed(2) }}</td><td class="px-5 py-4 text-[13px] text-on-surface-variant">{{ order.provider || 'mock' }}</td><td class="px-5 py-4"><span class="rounded-full px-2.5 py-1 text-[11px] font-bold" :class="order.status === 'PAID' ? 'bg-tertiary-fixed text-on-tertiary-container' : 'bg-warning-container text-warning'">{{ order.status === 'PAID' ? '已支付' : '待支付' }}</span></td><td class="px-5 py-4 text-[12px] text-on-surface-variant">{{ formatDateTime(order.createdAt) }}</td></tr><tr v-if="orderRows.length === 0"><td colspan="7" class="px-5 py-16 text-center text-[13px] text-on-surface-variant">暂无订单记录</td></tr></tbody></table>
        </div>

        <footer class="flex items-center justify-between border-t border-outline-variant/20 px-5 py-4 text-[13px] text-on-surface-variant"><span>共 {{ currentTotal }} 条记录</span><div class="flex items-center gap-2"><button type="button" class="h-8 rounded-lg border border-outline-variant px-3 disabled:opacity-40" :disabled="currentPage <= 1" @click="previousPage">上一页</button><span>第 {{ currentPage }} / {{ Math.max(1, currentTotalPages) }} 页</span><button type="button" class="h-8 rounded-lg border border-outline-variant px-3 disabled:opacity-40" :disabled="currentPage >= currentTotalPages" @click="nextPage">下一页</button></div></footer>
      </section>
      <p class="mt-4 text-[12px] leading-6 text-on-surface-variant">说明：当前支付流仅支持开发环境 mock 订单；后台“开通会员”会生成金额为 0 的后台赠送记录，不会发起扣款或伪造第三方支付结果。</p>
    </main>

    <Teleport to="body"><div v-if="selectedMember" class="fixed inset-0 z-[100] flex items-center justify-center bg-[#292440]/35 p-4 backdrop-blur-sm" @click.self="selectedMember = null"><section class="w-full max-w-[420px] rounded-[22px] border border-white/60 bg-white p-6 shadow-[0_24px_70px_rgba(41,36,64,0.22)]"><div class="flex items-start justify-between gap-4"><div><p class="text-[11px] font-bold tracking-[.14em] text-accent">MEMBERSHIP ACCESS</p><h2 class="mt-2 text-[20px] font-bold text-on-surface">{{ selectedMember.username }} 的会员权益</h2><p class="mt-1 text-[13px] text-on-surface-variant">仅调整站内会员有效期，不处理真实收款。</p></div><button type="button" class="rounded-full p-1 text-on-surface-variant hover:bg-surface-container" @click="selectedMember = null"><span class="material-symbols-outlined text-[20px]">close</span></button></div><label class="mt-6 block text-[13px] font-semibold text-on-surface">赠送 / 续期天数<select v-model.number="grantDays" class="mt-2 h-11 w-full rounded-xl border border-outline-variant bg-surface px-3 outline-none focus:border-primary"><option v-for="day in [7, 30, 90, 180, 365]" :key="day" :value="day">{{ day }} 天</option></select></label><div class="mt-6 flex gap-3"><button type="button" class="h-10 flex-1 rounded-xl bg-primary text-[13px] font-semibold text-white disabled:opacity-50" :disabled="saving" @click="updateMembership('grant')">{{ saving ? '保存中…' : `开通 / 延长 ${grantDays} 天` }}</button><button v-if="selectedMember.membershipActive" type="button" class="h-10 rounded-xl border border-error/30 px-4 text-[13px] font-semibold text-error hover:bg-error/5" :disabled="saving" @click="updateMembership('revoke')">取消会员</button></div></section></div></Teleport>
  </StudioLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import StudioLayout from '@/components/layout/StudioLayout.vue'
import { memberships } from '@/api'

const activeTab = ref('members'); const keyword = ref(''); const loading = ref(false); const notice = ref(null)
const memberRows = ref([]); const orderRows = ref([]); const memberPage = ref(1); const orderPage = ref(1)
const memberTotal = ref(0); const orderTotal = ref(0); const memberTotalPages = ref(1); const orderTotalPages = ref(1)
const orderStatus = ref('all'); const overview = ref({ activeMembers: 0, expiredMembers: 0, paidOrders: 0, pendingOrders: 0, revenueFen: 0 })
const selectedMember = ref(null); const grantDays = ref(30); const saving = ref(false)
const tabs = [{ key: 'members', label: '会员用户' }, { key: 'orders', label: '订单记录' }]
const orderFilters = [{ key: 'all', label: '全部' }, { key: 'PAID', label: '已支付' }, { key: 'PENDING', label: '待支付' }]
const overviewCards = computed(() => [{ label: '生效会员', value: overview.value.activeMembers || 0, icon: 'workspace_premium', bg: 'bg-accent-container', color: 'text-accent' }, { label: '已到期会员', value: overview.value.expiredMembers || 0, icon: 'schedule', bg: 'bg-warning-container', color: 'text-warning' }, { label: '已支付订单', value: overview.value.paidOrders || 0, icon: 'receipt_long', bg: 'bg-tertiary-fixed', color: 'text-tertiary' }, { label: '待支付订单', value: overview.value.pendingOrders || 0, icon: 'pending_actions', bg: 'bg-primary-fixed', color: 'text-primary' }, { label: '订单金额', value: `¥${((overview.value.revenueFen || 0) / 100).toFixed(0)}`, icon: 'payments', bg: 'bg-rose-container', color: 'text-rose' }])
const currentPage = computed(() => activeTab.value === 'members' ? memberPage.value : orderPage.value)
const currentTotal = computed(() => activeTab.value === 'members' ? memberTotal.value : orderTotal.value)
const currentTotalPages = computed(() => activeTab.value === 'members' ? memberTotalPages.value : orderTotalPages.value)
const formatDateTime = (value) => value ? new Date(value).toLocaleString('zh-CN', { hour12: false }).replaceAll('/', '-') : '—'
const planLabel = (code) => ({ monthly: '月卡', quarterly: '季卡' }[code] || (code?.startsWith('admin_grant_') ? `后台赠送 · ${code.replace('admin_grant_', '')}` : code || '—'))
const showNotice = (text, type = 'success') => { notice.value = { text, type }; window.setTimeout(() => { notice.value = null }, 3600) }
const loadOverview = async () => { overview.value = await memberships.overview() }
const loadMembers = async () => { loading.value = true; try { const data = await memberships.users({ page: memberPage.value, pageSize: 20, keyword: keyword.value || undefined }); memberRows.value = data?.list || []; memberTotal.value = data?.total || 0; memberTotalPages.value = data?.totalPages || 1 } catch (error) { showNotice(error.message || '会员用户加载失败', 'error') } finally { loading.value = false } }
const loadOrders = async () => { loading.value = true; try { const data = await memberships.orders({ page: orderPage.value, pageSize: 20, status: orderStatus.value }); orderRows.value = data?.list || []; orderTotal.value = data?.total || 0; orderTotalPages.value = data?.totalPages || 1 } catch (error) { showNotice(error.message || '订单记录加载失败', 'error') } finally { loading.value = false } }
const loadAll = async () => { try { await loadOverview(); if (activeTab.value === 'members') await loadMembers(); else await loadOrders() } catch (error) { showNotice(error.message || '数据刷新失败', 'error') } }
const switchTab = (tab) => { activeTab.value = tab; if (tab === 'orders') loadOrders(); else loadMembers() }
const previousPage = () => { if (currentPage.value <= 1) return; if (activeTab.value === 'members') { memberPage.value--; loadMembers() } else { orderPage.value--; loadOrders() } }
const nextPage = () => { if (currentPage.value >= currentTotalPages.value) return; if (activeTab.value === 'members') { memberPage.value++; loadMembers() } else { orderPage.value++; loadOrders() } }
const openMemberAction = (member) => { selectedMember.value = member; grantDays.value = 30 }
const updateMembership = async (action) => { if (!selectedMember.value || saving.value) return; if (action === 'revoke' && !window.confirm(`确认取消 ${selectedMember.value.username} 的会员权益？`)) return; saving.value = true; try { await memberships.update(selectedMember.value.id, { action, days: grantDays.value }); selectedMember.value = null; showNotice(action === 'grant' ? '会员权益已更新，并记录为后台赠送。' : '会员权益已取消。'); await loadAll() } catch (error) { showNotice(error.message || '会员操作失败', 'error') } finally { saving.value = false } }
onMounted(loadAll)
</script>

<style scoped>
.studio-page { background: radial-gradient(circle at 94% 2%, rgba(185,130,45,.11), transparent 19rem); }
</style>
