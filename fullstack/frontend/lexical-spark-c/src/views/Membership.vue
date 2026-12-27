<template>
  <AppLayout>
    <main class="mx-auto w-full max-w-[1120px] px-5 py-10 md:px-10">
      <header class="rounded-[28px] bg-gradient-to-br from-[#51458e] to-[#796bd8] p-8 text-white md:p-12">
        <p class="text-xs font-bold tracking-[.16em] text-white/70">SPARK MEMBERSHIP</p>
        <h1 class="mt-3 text-3xl font-semibold">把反馈变成下一步进步</h1>
        <p class="mt-3 max-w-2xl leading-7 text-white/80">基础学习始终免费。会员可获得更多 AI 深度反馈和练习额度。</p>
      </header>
      <p class="mt-6 rounded-2xl border border-accent/25 bg-accent-fixed p-4 text-sm text-on-surface">
        测试支付：不会收取费用，也不会跳转支付宝或微信。仅用于演示会员开通流程。
      </p>
      <section class="mt-8 grid gap-5 md:grid-cols-2">
        <article v-for="plan in plans" :key="plan.code" class="rounded-3xl border border-outline-variant bg-surface-container-lowest p-7 shadow-sm">
          <h2 class="text-xl font-semibold text-on-surface">{{ plan.name }}</h2>
          <p class="mt-3 text-3xl font-bold text-accent">¥{{ (plan.amountFen / 100).toFixed(2) }}</p>
          <p class="mt-1 text-sm text-on-surface-variant">{{ plan.days }} 天会员权益 · 测试价格</p>
          <ul class="mt-6 space-y-3 text-sm text-on-surface-variant"><li>✓ 阅读、写作、口语 AI 深度反馈</li><li>✓ 更高评测额度</li></ul>
          <button class="mt-7 h-11 w-full rounded-xl bg-primary font-semibold text-on-primary disabled:opacity-50" :disabled="creating || paying" @click="createOrder(plan.code)">{{ creating ? '创建订单中…' : '选择此套餐' }}</button>
        </article>
      </section>
      <section v-if="order" class="mt-6 rounded-2xl border border-accent/25 bg-accent-fixed p-5 text-sm text-on-surface" aria-live="polite">
        <template v-if="order.status === 'PAID'">
          <p class="font-semibold">测试支付成功，会员已开通</p>
          <p class="mt-1">订单号：{{ order.orderNo }}</p>
          <p v-if="order.subscriptionExpiresAt" class="mt-1">会员有效期至：{{ formatDate(order.subscriptionExpiresAt) }}</p>
          <router-link to="/profile" class="mt-4 inline-block font-semibold text-primary underline">查看个人中心</router-link>
        </template>
        <template v-else>
          <p class="font-semibold">测试订单已创建：{{ order.orderNo }}</p>
          <p class="mt-1 text-on-surface-variant">确认后立即模拟开通，不会扣款。</p>
          <button class="mt-4 rounded-xl bg-accent px-4 py-2 font-semibold text-on-accent disabled:opacity-50" :disabled="paying" @click="completeMock">{{ paying ? '开通中…' : '确认测试支付并开通' }}</button>
        </template>
      </section>
      <p v-if="error" role="alert" class="mt-5 rounded-xl bg-error-container p-4 text-sm text-error">{{ error }}</p>
    </main>
  </AppLayout>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'
import { payments } from '@/api'

const plans = ref([])
const order = ref(null)
const creating = ref(false)
const paying = ref(false)
const error = ref('')
const formatDate = (value) => {
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString('zh-CN', { hour12: false })
}
onMounted(async () => {
  try { plans.value = await payments.plans() }
  catch (e) { error.value = e.message || '会员套餐暂不可用' }
})
const createOrder = async (planCode) => {
  if (creating.value || paying.value) return
  creating.value = true
  error.value = ''
  try { order.value = await payments.createOrder(planCode) }
  catch (e) { error.value = e.message || '创建订单失败' }
  finally { creating.value = false }
}
const completeMock = async () => {
  if (paying.value || !order.value || order.value.status === 'PAID') return
  paying.value = true
  error.value = ''
  try {
    const result = await payments.mockPay(order.value.orderNo)
    order.value = { ...order.value, ...result }
  } catch (e) { error.value = e.message || '测试支付失败，请重试' }
  finally { paying.value = false }
}
</script>
