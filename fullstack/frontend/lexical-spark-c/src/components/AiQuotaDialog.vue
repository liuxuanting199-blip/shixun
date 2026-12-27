<template>
  <Teleport to="body">
    <Transition name="quota-dialog">
      <div v-if="visible" class="fixed inset-0 z-[10000] flex items-center justify-center bg-slate-950/25 p-4 backdrop-blur-[2px]" @click.self="$emit('close')">
        <section class="w-full max-w-[390px] rounded-[22px] border border-white/70 bg-white p-6 shadow-[0_22px_70px_rgba(40,32,92,.24)]" role="dialog" aria-modal="true" aria-labelledby="quota-title">
          <div class="flex items-start gap-4">
            <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-primary/10 text-primary"><span class="material-symbols-outlined text-[21px]">auto_awesome</span></div>
            <div class="min-w-0 flex-1">
              <h2 id="quota-title" class="text-[17px] font-semibold tracking-[-.01em] text-on-surface">AI 试用已用完</h2>
              <p class="mt-2 text-sm leading-6 text-on-surface-variant">{{ message }}</p>
            </div>
            <button class="-mr-1 -mt-1 rounded-full p-1 text-on-surface-variant transition-colors hover:bg-surface-container hover:text-on-surface" aria-label="关闭" @click="$emit('close')"><span class="material-symbols-outlined text-[19px]">close</span></button>
          </div>
          <div class="mt-5 flex items-center justify-end gap-2">
            <button class="h-9 rounded-full px-4 text-sm font-medium text-on-surface-variant transition-colors hover:bg-surface-container" @click="$emit('close')">暂不升级</button>
            <button class="h-9 rounded-full bg-primary px-4 text-sm font-semibold text-on-primary shadow-sm transition-all hover:-translate-y-px hover:shadow-md active:translate-y-0" @click="$emit('upgrade')">查看会员权益</button>
          </div>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
defineProps({ visible: Boolean, message: { type: String, default: '基础练习仍可继续使用；升级会员可解锁更多 AI 深度反馈。' } })
defineEmits(['close', 'upgrade'])
</script>

<style scoped>
.quota-dialog-enter-active, .quota-dialog-leave-active { transition: opacity .2s ease; }
.quota-dialog-enter-active section, .quota-dialog-leave-active section { transition: transform .24s cubic-bezier(.2,.8,.2,1), opacity .2s ease; }
.quota-dialog-enter-from, .quota-dialog-leave-to { opacity: 0; }
.quota-dialog-enter-from section, .quota-dialog-leave-to section { opacity: 0; transform: translateY(10px) scale(.98); }
</style>
