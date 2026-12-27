export function createInitialDiagnosticState() {
  return {
    status: 'idle',
    completedTurns: 0,
    noSpeechCount: 0,
    prompt: '',
    transcript: '',
    activePlaybackId: null,
    error: '',
    retryTarget: null,
    shouldSaveResult: false,
    effects: [],
  }
}

const withEffects = (state, patch = {}, effects = []) => ({ ...state, ...patch, effects })

export function reduceDiagnosticConversation(state, event) {
  const current = state || createInitialDiagnosticState()
  switch (event?.type) {
    case 'START':
      if (current.status !== 'idle' && current.status !== 'paused' && current.status !== 'recoverable_error') {
        return withEffects(current)
      }
      return withEffects(current, { status: 'connecting', error: '', retryTarget: null }, [
        { type: 'prepare-recorder' },
        { type: 'start-digital-human' },
      ])
    case 'READY':
      if (current.status !== 'connecting') return withEffects(current)
      return withEffects(current, {
        status: 'speaking',
        prompt: event.prompt || current.prompt,
        activePlaybackId: event.playbackId,
      }, [{ type: 'speak', text: event.prompt || current.prompt, playbackId: event.playbackId }])
    case 'PLAYBACK_FINISHED':
      if (current.status !== 'speaking' || event.playbackId !== current.activePlaybackId) return withEffects(current)
      return withEffects(current, { status: 'arming', activePlaybackId: null }, [{ type: 'listen-after-delay', delayMs: 350 }])
    case 'LISTENING_STARTED':
      if (current.status !== 'arming') return withEffects(current)
      return withEffects(current, { status: 'listening', error: '' })
    case 'SPEECH_STARTED':
      if (current.status !== 'listening') return withEffects(current)
      return withEffects(current, { status: 'recording', noSpeechCount: 0 })
    case 'AUDIO_READY':
      if (current.status !== 'listening' && current.status !== 'recording') return withEffects(current)
      return withEffects(current, { status: 'transcribing' }, [{ type: 'transcribe-audio' }])
    case 'ASR_SUCCEEDED':
      if (current.status !== 'transcribing') return withEffects(current)
      return withEffects(current, { status: 'thinking', transcript: event.transcript || '' }, [
        { type: 'evaluate-turn', transcript: event.transcript || '' },
      ])
    case 'TURN_SUCCEEDED':
      if (current.status !== 'thinking') return withEffects(current)
      return withEffects(current, {
        status: 'speaking',
        completedTurns: current.completedTurns + 1,
        noSpeechCount: 0,
        prompt: event.reply || current.prompt,
        activePlaybackId: event.playbackId,
        error: '',
      }, [{ type: 'speak', text: event.reply || current.prompt, playbackId: event.playbackId }])
    case 'NO_SPEECH': {
      if (current.status !== 'listening' && current.status !== 'recording') return withEffects(current)
      const count = current.noSpeechCount + 1
      if (count >= 2) {
        return withEffects(current, { status: 'paused', noSpeechCount: count }, [{ type: 'dispose-recorder' }])
      }
      const reminder = 'I am listening. Take your time, and answer when you are ready.'
      return withEffects(current, {
        status: 'speaking',
        noSpeechCount: count,
        prompt: reminder,
        activePlaybackId: event.playbackId,
      }, [{ type: 'speak', text: reminder, playbackId: event.playbackId }])
    }
    case 'ASR_FAILED':
    case 'TURN_FAILED':
      return withEffects(current, {
        status: 'recoverable_error',
        error: event.message || '这次没有处理成功，请重试。',
        retryTarget: 'listen',
      }, [{ type: 'dispose-recorder' }])
    case 'PAUSE':
      if (current.status === 'paused' || current.status === 'ended') return withEffects(current)
      return withEffects(current, { status: 'paused' }, [
        { type: current.status === 'recording' ? 'discard-recording' : 'dispose-recorder' },
        { type: 'interrupt-playback' },
      ])
    case 'RESUME':
      if (current.status !== 'paused' && current.status !== 'recoverable_error') return withEffects(current)
      return withEffects(current, { status: 'connecting', error: '', retryTarget: null }, [
        { type: 'prepare-recorder' },
        { type: 'replay-prompt', text: current.prompt },
      ])
    case 'END':
      return withEffects(current, {
        status: 'ended',
        shouldSaveResult: current.completedTurns >= 3,
      }, [{ type: 'dispose-recorder' }, { type: 'stop-digital-human' }])
    case 'UNMOUNT':
      return withEffects(current, { status: 'ended' }, [
        { type: 'dispose-recorder' },
        { type: 'stop-digital-human' },
      ])
    default:
      return withEffects(current)
  }
}
