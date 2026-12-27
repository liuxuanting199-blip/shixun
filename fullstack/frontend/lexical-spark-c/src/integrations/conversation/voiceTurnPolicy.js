const DEFAULTS = Object.freeze({
  minimumSpeechThreshold: 0.025,
  silenceMs: 1200,
  noSpeechMs: 12000,
  maxDurationMs: 45000,
})

export function createVoiceTurnPolicy(options = {}) {
  const settings = { ...DEFAULTS, ...options }
  let startedAt = null
  let heardSpeech = false
  let silenceStartedAt = null
  let noiseFloor = 0.01

  const reset = () => {
    startedAt = null
    heardSpeech = false
    silenceStartedAt = null
    noiseFloor = 0.01
  }

  const observe = ({ now, volume }) => {
    const timestamp = Number(now)
    const level = Math.max(0, Number(volume) || 0)
    if (startedAt == null) startedAt = timestamp

    const elapsed = timestamp - startedAt
    if (elapsed >= settings.maxDurationMs) return 'max-duration'

    if (!heardSpeech) {
      noiseFloor = Math.min(0.03, noiseFloor * 0.9 + level * 0.1)
      const speechThreshold = Math.max(settings.minimumSpeechThreshold, noiseFloor * 2.8)
      if (level > speechThreshold) {
        heardSpeech = true
        silenceStartedAt = null
        return 'speech-start'
      }
      if (elapsed >= settings.noSpeechMs) return 'no-speech'
      return 'waiting'
    }

    const speechThreshold = Math.max(settings.minimumSpeechThreshold, noiseFloor * 2.8)
    if (level > speechThreshold) {
      silenceStartedAt = null
      return 'continue'
    }
    if (silenceStartedAt == null) silenceStartedAt = timestamp
    if (timestamp - silenceStartedAt >= settings.silenceMs) return 'speech-end'
    return 'continue'
  }

  return { observe, reset }
}

export const VOICE_TURN_DEFAULTS = DEFAULTS
