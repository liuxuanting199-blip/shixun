export function resolveUserLoginUrl({ isDevelopment, currentOrigin, userAppUrl = '' }) {
  const appOrigin = userAppUrl.trim().replace(/\/$/, '') || (isDevelopment ? 'http://localhost:5173' : currentOrigin)
  return `${appOrigin}/login`
}
