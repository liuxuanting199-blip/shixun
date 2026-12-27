import { readonly, ref } from 'vue'
import { createVoiceTurnPolicy } from '@/integrations/conversation/voiceTurnPolicy.js'
import { getMicrophoneCapability } from '@/integrations/digital-human/baiduXiling.js'

export function useVoiceTurnRecorder({
  onAudioReady = () => {},
  onNoSpeech = () => {},
  onError = () => {},
  onStateChange = () => {},
} = {}) {
  const state = ref('idle')
  const volume = ref(0)
  let stream = null
  let audioContext = null
  let analyser = null
  let recorder = null
  let animationFrame = 0
  let chunks = []
  let terminalReason = ''
  let speechDetected = false
  const policy = createVoiceTurnPolicy()

  const setState = (next) => {
    if (state.value === next) return
    state.value = next
    onStateChange(next)
  }

  const cancelAnalysis = () => {
    if (animationFrame) cancelAnimationFrame(animationFrame)
    animationFrame = 0
    analyser = null
    volume.value = 0
  }

  const releaseMedia = async () => {
    cancelAnalysis()
    stream?.getTracks().forEach(track => track.stop())
    stream = null
    if (audioContext) {
      try { await audioContext.close() } catch { /* already closed */ }
    }
    audioContext = null
  }

  const finishRecorder = (reason) => {
    if (terminalReason) return
    terminalReason = reason
    cancelAnalysis()
    if (recorder?.state === 'recording') recorder.stop()
  }

  const prepare = async () => {
    if (stream?.active) return
    try {
      const capability = getMicrophoneCapability()
      if (!capability.available) throw new Error(capability.message)
      stream = await navigator.mediaDevices.getUserMedia({
        audio: { echoCancellation: true, noiseSuppression: true, autoGainControl: true },
      })
      const AudioContextType = window.AudioContext || window.webkitAudioContext
      if (!AudioContextType) throw new Error('当前浏览器不支持音量检测')
      audioContext = new AudioContextType()
      setState('ready')
    } catch (error) {
      setState('error')
      onError(error)
      throw error
    }
  }

  const listen = async () => {
    if (!stream?.active) await prepare()
    if (recorder?.state === 'recording') return

    policy.reset()
    chunks = []
    terminalReason = ''
    speechDetected = false
    const preferredType = window.MediaRecorder?.isTypeSupported?.('audio/webm;codecs=opus')
      ? 'audio/webm;codecs=opus'
      : ''
    recorder = preferredType
      ? new MediaRecorder(stream, { mimeType: preferredType })
      : new MediaRecorder(stream)
    recorder.ondataavailable = event => { if (event.data?.size) chunks.push(event.data) }
    recorder.onerror = event => {
      const error = event?.error || new Error('录音失败')
      setState('error')
      onError(error)
      finishRecorder('error')
    }
    recorder.onstop = async () => {
      const reason = terminalReason || 'stopped'
      const blob = new Blob(chunks, { type: recorder?.mimeType || 'audio/webm' })
      recorder = null
      chunks = []
      if (reason === 'no-speech') {
        setState('ready')
        onNoSpeech()
        return
      }
      if ((reason === 'speech-end' || reason === 'max-duration') && speechDetected && blob.size > 0) {
        setState('ready')
        await onAudioReady(blob)
        return
      }
      if (reason !== 'error') setState('ready')
    }

    analyser = audioContext.createAnalyser()
    analyser.fftSize = 512
    audioContext.createMediaStreamSource(stream).connect(analyser)
    const samples = new Uint8Array(analyser.fftSize)
    setState('listening')
    recorder.start(250)

    const tick = (now) => {
      if (!analyser || recorder?.state !== 'recording') return
      analyser.getByteTimeDomainData(samples)
      let energy = 0
      for (const sample of samples) {
        const normalized = (sample - 128) / 128
        energy += normalized * normalized
      }
      volume.value = Math.sqrt(energy / samples.length)
      const outcome = policy.observe({ now, volume: volume.value })
      if (outcome === 'speech-start') {
        speechDetected = true
        setState('recording')
      }
      if (outcome === 'speech-end' || outcome === 'no-speech' || outcome === 'max-duration') {
        finishRecorder(outcome)
        return
      }
      animationFrame = requestAnimationFrame(tick)
    }
    animationFrame = requestAnimationFrame(tick)
  }

  const stop = async ({ discard = true } = {}) => {
    terminalReason = discard ? 'discarded' : (speechDetected ? 'speech-end' : 'no-speech')
    cancelAnalysis()
    if (recorder?.state === 'recording') recorder.stop()
    await releaseMedia()
    setState('idle')
  }

  const pause = async () => {
    await stop({ discard: true })
    setState('paused')
  }

  const dispose = async () => {
    await stop({ discard: true })
    recorder = null
  }

  return {
    state: readonly(state),
    volume: readonly(volume),
    prepare,
    listen,
    pause,
    stop,
    dispose,
  }
}
