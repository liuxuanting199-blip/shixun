export function getMobilePrimaryAction({ story, hasProgress }) {
  if (!story) return { label: '去选一篇故事', to: '/story-center' }
  return { label: hasProgress ? '继续学习' : '开始学习', to: `/story/${story.id}` }
}
