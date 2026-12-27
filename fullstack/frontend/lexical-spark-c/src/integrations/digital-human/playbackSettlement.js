export function createPlaybackSettlement() {
  let resolvePromise
  let rejectPromise
  let settled = false
  const promise = new Promise((resolve, reject) => {
    resolvePromise = resolve
    rejectPromise = reject
  })

  const finish = (result = 'finished') => {
    if (settled) return false
    settled = true
    resolvePromise(result)
    return true
  }

  const fail = (error) => {
    if (settled) return false
    settled = true
    rejectPromise(error instanceof Error ? error : new Error(String(error || '数字人播报失败')))
    return true
  }

  return {
    promise,
    finish,
    fail,
    interrupt: () => finish('interrupted'),
    get settled() { return settled },
  }
}
