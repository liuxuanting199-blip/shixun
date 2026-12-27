export function getVisibleMobileCount({ action, current, total }) {
  if (action === 'reset') return Math.min(3, total)
  if (action === 'more') return Math.min(current + 3, total)
  return Math.min(current, total)
}
