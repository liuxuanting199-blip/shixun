/**
 * 浏览器原生 TTS（基于 Web Speech API）
 * 无需后端、无需 API Key，完全免费
 */
export function useTts() {
  const isSupported = typeof window !== 'undefined' && 'speechSynthesis' in window
  const isSpeaking = ref(false)
  const currentVoice = ref(null)
  const rate = ref(1.0)
  const error = ref('')
  let lastStartAt = 0

  const loadVoices = () => {
    if (!isSupported) return []
    const voices = window.speechSynthesis.getVoices()
    // 优先选择 en-US 语音
    const enVoices = voices.filter(v => v.lang.startsWith('en'))
    return enVoices.length ? enVoices : voices
  }

  const speak = (text, options = {}) => {
    if (!isSupported) {
      error.value = '当前浏览器不支持语音合成'
      return
    }
    if (!text) return
    // Desktop click/touch events can arrive twice in quick succession.  Keep a
    // short lock while also cancelling an existing utterance before playback.
    const now = Date.now()
    if (now - lastStartAt < 300) return
    lastStartAt = now

    // 取消之前的朗读
    window.speechSynthesis.cancel()

    const utter = new SpeechSynthesisUtterance(text)
    utter.lang = options.lang || 'en-US'
    utter.rate = options.rate ?? rate.value
    utter.pitch = options.pitch ?? 1.0
    utter.volume = options.volume ?? 1.0

    const voices = loadVoices()
    if (voices.length) {
      // 优先用 en-US voice
      const v = voices.find(v => v.lang === 'en-US') || voices[0]
      utter.voice = v
      currentVoice.value = v
    }

    utter.onstart = () => { isSpeaking.value = true }
    utter.onend = () => { isSpeaking.value = false }
    utter.onerror = (e) => {
      isSpeaking.value = false
      error.value = '朗读失败: ' + (e.error || '未知错误')
    }

    window.speechSynthesis.speak(utter)
  }

  const speakBySentence = async (sentences, options = {}) => {
    if (!isSupported) {
      error.value = '当前浏览器不支持语音合成'
      return
    }
    window.speechSynthesis.cancel()
    for (const s of sentences) {
      await new Promise((resolve) => {
        const utter = new SpeechSynthesisUtterance(s.text || s)
        utter.lang = options.lang || 'en-US'
        utter.rate = options.rate ?? rate.value
        utter.onend = resolve
        utter.onerror = resolve
        window.speechSynthesis.speak(utter)
      })
    }
  }

  const stop = () => {
    if (isSupported) window.speechSynthesis.cancel()
    isSpeaking.value = false
    lastStartAt = 0
  }

  const pause = () => { if (isSupported) window.speechSynthesis.pause() }
  const resume = () => { if (isSupported) window.speechSynthesis.resume() }

  return {
    isSupported,
    isSpeaking,
    rate,
    error,
    currentVoice,
    speak,
    speakBySentence,
    stop,
    pause,
    resume,
  }
}

/**
 * 浏览器原生 STT（基于 Web Speech API）
 * 注意：仅 Chrome / Edge 支持，Firefox / Safari 不支持
 */
export function useStt() {
  const isSupported = typeof window !== 'undefined' &&
    ('SpeechRecognition' in window || 'webkitSpeechRecognition' in window)
  const isListening = ref(false)
  const transcript = ref('')
  const interimTranscript = ref('')
  const error = ref('')

  let recognition = null

  const start = (options = {}) => {
    if (!isSupported) {
      error.value = '当前浏览器不支持语音识别（请使用 Chrome / Edge）'
      return
    }
    if (isListening.value) return

    const SR = window.SpeechRecognition || window.webkitSpeechRecognition
    recognition = new SR()
    recognition.lang = options.lang || 'en-US'
    recognition.interimResults = options.interimResults ?? true
    recognition.continuous = options.continuous ?? false

    recognition.onstart = () => {
      isListening.value = true
      transcript.value = ''
      interimTranscript.value = ''
      error.value = ''
    }

    recognition.onresult = (event) => {
      let final = ''
      let interim = ''
      for (let i = event.resultIndex; i < event.results.length; i++) {
        const t = event.results[i][0].transcript
        if (event.results[i].isFinal) final += t
        else interim += t
      }
      if (final) transcript.value += final
      interimTranscript.value = interim
    }

    recognition.onerror = (e) => {
      isListening.value = false
      error.value = '识别失败: ' + (e.error || '未知错误')
    }

    recognition.onend = () => {
      isListening.value = false
    }

    recognition.start()
  }

  const stop = () => {
    if (recognition && isListening.value) {
      recognition.stop()
    }
    isListening.value = false
  }

  return {
    isSupported,
    isListening,
    transcript,
    interimTranscript,
    error,
    start,
    stop,
  }
}

// 自动导入 Vue 的 ref 函数
import { ref } from 'vue'
