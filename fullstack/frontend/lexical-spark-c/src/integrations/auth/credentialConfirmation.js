export function createCredentialConfirmation(username, password) {
  return {
    username: String(username || ''),
    password: String(password || ''),
    title: '先保存你的登录信息',
  }
}
