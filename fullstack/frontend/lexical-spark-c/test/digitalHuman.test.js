import test from 'node:test'
import assert from 'node:assert/strict'

import {
  BAIDU_XILING_ORIGIN,
  buildBaiduDigitalHumanUrl,
  getMicrophoneCapability,
  parseBaiduDigitalHumanEvent,
} from '../src/integrations/digital-human/baiduXiling.js'
import {
  buildDiagnosticFeedbackNarration,
  buildDiagnosticNarration,
  buildStoryConversationOpening,
  hasHanCharacters,
} from '../src/integrations/digital-human/learningNarration.js'
import { createPlaybackSettlement } from '../src/integrations/digital-human/playbackSettlement.js'

test('Baidu provider URL contains only browser token and render configuration', () => {
  const url = new URL(buildBaiduDigitalHumanUrl({
    token: 'trial-token',
    figureId: 1313713,
    ttsPerson: 'LITE_Attractive_Girl',
    showDebugger: false,
  }))

  assert.equal(url.origin, BAIDU_XILING_ORIGIN)
  assert.equal(url.searchParams.get('token'), 'trial-token')
  assert.equal(url.searchParams.get('figureId'), '1313713')
  assert.equal(url.searchParams.get('cp-inactiveDisconnectSec'), '60')
  assert.equal(url.searchParams.get('cp-preAlertSec'), '10')
  assert.equal(url.searchParams.has('appKey'), false)
})

test('Baidu provider rejects missing token and untrusted events', () => {
  assert.throws(() => buildBaiduDigitalHumanUrl({ figureId: 1313713 }), /token/i)
  assert.equal(parseBaiduDigitalHumanEvent({
    origin: 'https://malicious.example',
    data: { type: 'msg', content: { action: 'TIMEOUT_EXIT' } },
  }), null)
  assert.equal(parseBaiduDigitalHumanEvent({
    origin: BAIDU_XILING_ORIGIN,
    data: { type: 'msg', content: { action: 'TIMEOUT_EXIT' } },
  })?.action, 'TIMEOUT_EXIT')
})

test('microphone capability explains why an insecure page cannot start voice input', () => {
  const capability = getMicrophoneCapability({
    isSecureContext: false,
    navigator: { mediaDevices: { getUserMedia() {} } },
  })

  assert.equal(capability.available, false)
  assert.match(capability.message, /HTTPS/)
})

test('microphone capability accepts a secure browser with getUserMedia', () => {
  const capability = getMicrophoneCapability({
    isSecureContext: true,
    navigator: { mediaDevices: { getUserMedia() {} } },
  })

  assert.equal(capability.available, true)
  assert.equal(capability.message, '')
})

test('diagnostic narration combines the story scene and current question', () => {
  assert.equal(buildDiagnosticNarration({
    openingLine: 'Let us explore a café scene.',
    passage: 'What can I get started for you today?',
    question: 'What does the barista mean?',
  }), 'Let us explore a café scene. What can I get started for you today? What does the barista mean?')
})

test('Chinese diagnostic reply is coached with an English expression', () => {
  assert.equal(hasHanCharacters('我想点一杯拿铁'), true)
  assert.match(buildDiagnosticFeedbackNarration({
    detectedLanguage: 'zh',
    englishSuggestion: 'I would like a latte, please.',
    coachReply: '意思表达清楚了。',
    communicationScore: 76,
  }), /你可以这样用英语说：I would like a latte, please\./)
})

test('story conversation opening stays grounded in the selected story', () => {
  const opening = buildStoryConversationOpening({
    storyTitle: 'The Lost Key',
    chapterTitle: 'At the front desk',
    storyContext: 'Mia asks the receptionist for help.',
  })
  assert.match(opening, /The Lost Key/)
  assert.match(opening, /At the front desk/)
  assert.match(opening, /What would you say next/)
})

test('digital-human playback completion settles only once', async () => {
  const playback = createPlaybackSettlement()
  playback.finish('finished')
  playback.finish('interrupted')

  assert.equal(await playback.promise, 'finished')
  assert.equal(playback.settled, true)
})

test('digital-human playback errors reject once', async () => {
  const playback = createPlaybackSettlement()
  playback.fail(new Error('render failed'))
  playback.finish('finished')

  await assert.rejects(playback.promise, /render failed/)
})

test('stopping digital-human playback resolves it as interrupted', async () => {
  const playback = createPlaybackSettlement()
  playback.interrupt()

  assert.equal(await playback.promise, 'interrupted')
})
