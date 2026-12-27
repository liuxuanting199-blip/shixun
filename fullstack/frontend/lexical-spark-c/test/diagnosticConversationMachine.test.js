import test from 'node:test'
import assert from 'node:assert/strict'

import {
  createInitialDiagnosticState,
  reduceDiagnosticConversation,
} from '../src/integrations/conversation/diagnosticConversationMachine.js'

const step = (state, event) => reduceDiagnosticConversation(state, event)

test('normal turn loops from playback through recording and AI reply', () => {
  let state = step(createInitialDiagnosticState(), { type: 'START' })
  assert.equal(state.status, 'connecting')
  state = step(state, { type: 'READY', prompt: 'Hello', playbackId: 1 })
  assert.equal(state.status, 'speaking')
  state = step(state, { type: 'PLAYBACK_FINISHED', playbackId: 1 })
  assert.equal(state.status, 'arming')
  state = step(state, { type: 'LISTENING_STARTED' })
  state = step(state, { type: 'SPEECH_STARTED' })
  assert.equal(state.status, 'recording')
  state = step(state, { type: 'AUDIO_READY' })
  state = step(state, { type: 'ASR_SUCCEEDED', transcript: 'I like reading.' })
  state = step(state, { type: 'TURN_SUCCEEDED', reply: 'What do you read?', playbackId: 2 })
  assert.equal(state.status, 'speaking')
  assert.equal(state.completedTurns, 1)
  assert.equal(state.prompt, 'What do you read?')
})

test('duplicate playback finished event cannot arm two recorders', () => {
  let state = step(createInitialDiagnosticState(), { type: 'START' })
  state = step(state, { type: 'READY', prompt: 'Hello', playbackId: 4 })
  state = step(state, { type: 'PLAYBACK_FINISHED', playbackId: 4 })
  const duplicate = step(state, { type: 'PLAYBACK_FINISHED', playbackId: 4 })
  assert.equal(duplicate.status, 'arming')
  assert.deepEqual(duplicate.effects, [])
})

test('first no-speech turn reminds and second pauses', () => {
  let state = { ...createInitialDiagnosticState(), status: 'listening', prompt: 'Tell me more.' }
  state = step(state, { type: 'NO_SPEECH', playbackId: 2 })
  assert.equal(state.status, 'speaking')
  assert.equal(state.noSpeechCount, 1)
  state = step(state, { type: 'PLAYBACK_FINISHED', playbackId: 2 })
  state = step(state, { type: 'LISTENING_STARTED' })
  state = step(state, { type: 'NO_SPEECH' })
  assert.equal(state.status, 'paused')
  assert.equal(state.noSpeechCount, 2)
  assert.deepEqual(state.effects.map((effect) => effect.type), ['dispose-recorder'])
})

test('pause while recording discards unfinished audio', () => {
  const state = step({ ...createInitialDiagnosticState(), status: 'recording' }, { type: 'PAUSE' })
  assert.equal(state.status, 'paused')
  assert.deepEqual(state.effects.map((effect) => effect.type), ['discard-recording', 'interrupt-playback'])
})

test('ASR failure is recoverable and does not advance the turn', () => {
  const before = { ...createInitialDiagnosticState(), status: 'transcribing', completedTurns: 2 }
  const state = step(before, { type: 'ASR_FAILED', message: '识别失败' })
  assert.equal(state.status, 'recoverable_error')
  assert.equal(state.completedTurns, 2)
  assert.equal(state.retryTarget, 'listen')
})

test('ending below three turns does not save a CEFR result', () => {
  const state = step({ ...createInitialDiagnosticState(), status: 'listening', completedTurns: 2 }, { type: 'END' })
  assert.equal(state.status, 'ended')
  assert.equal(state.shouldSaveResult, false)
})

test('ending at three turns saves a partial result', () => {
  const state = step({ ...createInitialDiagnosticState(), status: 'listening', completedTurns: 3 }, { type: 'END' })
  assert.equal(state.status, 'ended')
  assert.equal(state.shouldSaveResult, true)
})

test('unmount always disposes recorder and digital human', () => {
  const state = step({ ...createInitialDiagnosticState(), status: 'thinking' }, { type: 'UNMOUNT' })
  assert.equal(state.status, 'ended')
  assert.deepEqual(state.effects.map((effect) => effect.type), ['dispose-recorder', 'stop-digital-human'])
})
