export const mobileNavItems = [
  { to: '/dashboard', label: '今天', icon: 'home' },
  { to: '/story-center', label: '故事', icon: 'auto_stories' },
  { to: '/review', label: '复习', icon: 'school' },
  { to: '/profile', label: '我的', icon: 'person' },
]

export function isMobileNavActive(currentPath, targetPath) {
  if (targetPath === '/story-center') {
    return currentPath === targetPath || currentPath.startsWith('/story/') || currentPath.startsWith('/reading/')
  }
  return currentPath === targetPath || currentPath.startsWith(`${targetPath}/`)
}
