const IMMERSIVE_ROUTE_PREFIXES = Object.freeze([
  '/reading/',
  '/listening/',
  '/speaking/',
  '/writing/',
  '/digital-human',
  '/story-create',
  '/ai-story/',
])

export function isImmersiveLearningRoute(path = '') {
  const value = String(path)
  return IMMERSIVE_ROUTE_PREFIXES.some((prefix) => value.startsWith(prefix))
}
