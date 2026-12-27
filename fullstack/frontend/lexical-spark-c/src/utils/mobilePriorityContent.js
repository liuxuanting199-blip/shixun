export function getReviewPrimaryAction(cardCount) {
  return cardCount > 0
    ? { label: '开始复习', to: null }
    : { label: '去故事中心', to: '/story-center' }
}
