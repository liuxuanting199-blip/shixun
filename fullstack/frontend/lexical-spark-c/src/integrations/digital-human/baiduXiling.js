export const BAIDU_XILING_ORIGIN = 'https://open.xiling.baidu.com'

export function getMicrophoneCapability(browser = globalThis) {
  if (!browser?.isSecureContext) {
    return {
      available: false,
      message: '语音对话需要 HTTPS 安全连接。请在 HTTPS 站点或 localhost 上重试。',
    }
  }

  if (typeof browser?.navigator?.mediaDevices?.getUserMedia !== 'function') {
    return {
      available: false,
      message: '当前浏览器或 App 不支持麦克风。请使用最新版 Chrome、Edge 或授权后的 App。',
    }
  }

  return { available: true, message: '' }
}

const DEFAULTS = Object.freeze({
  initMode: 'noAudio',
  videoBg: '#F3F4FB',
  resolutionWidth: 1080,
  resolutionHeight: 1920,
  autoChromaKey: true,
  'cp-ttsSample': 16000,
  'cp-preAlertSec': 10,
  'cp-inactiveDisconnectSec': 60,
  'cp-positionV2': JSON.stringify({
    location: { top: 0, left: 0, width: 1080, height: 1920 },
  }),
})

export function buildBaiduDigitalHumanUrl(config = {}) {
  const token = String(config.token || '').trim()
  if (!token) throw new Error('Baidu Xiling token is required')

  const figureId = String(config.figureId || '').trim()
  if (!figureId) throw new Error('Baidu Xiling figureId is required')

  const params = new URLSearchParams()
  const values = {
    ...DEFAULTS,
    token,
    figureId,
    ttsPer: config.ttsPerson,
    backgroundImageUrl: config.backgroundImageUrl,
    showDebugger: Boolean(config.showDebugger),
  }
  Object.entries(values).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') params.set(key, String(value))
  })
  return `${BAIDU_XILING_ORIGIN}/cloud/realtime?${params.toString()}`
}

export function parseBaiduDigitalHumanEvent(event) {
  if (event?.origin !== BAIDU_XILING_ORIGIN || event?.data?.type !== 'msg') return null
  const content = event.data.content
  return content && typeof content.action === 'string' ? content : null
}
