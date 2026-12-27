import test from 'node:test'
import assert from 'node:assert/strict'

import { createVoiceTurnPolicy } from '../src/integrations/conversation/voiceTurnPolicy.js'

test('starts only after volume rises above the adaptive threshold', () => {
  const policy = createVoiceTurnPolicy()

  assert.equal(policy.observe({ now: 0, volume: 0.01 }), 'waiting')
  assert.equal(policy.observe({ now: 400, volume: 0.018 }), 'waiting')
  assert.equal(policy.observe({ now: 800, volume: 0.04 }), 'speech-start')
  assert.equal(policy.observe({ now: 900, volume: 0.04 }), 'continue')
})

test('ends after 1200ms silence following speech', () => {
  const policy = createVoiceTurnPolicy()

  policy.observe({ now: 0, volume: 0.01 })
  policy.observe({ now: 200, volume: 0.05 })
  assert.equal(policy.observe({ now: 500, volume: 0.005 }), 'continue')
  assert.equal(policy.observe({ now: 1699, volume: 0.005 }), 'continue')
  assert.equal(policy.observe({ now: 1700, volume: 0.005 }), 'speech-end')
})

test('reports no speech after 12000ms', () => {
  const policy = createVoiceTurnPolicy()

  assert.equal(policy.observe({ now: 1000, volume: 0.005 }), 'waiting')
  assert.equal(policy.observe({ now: 12999, volume: 0.005 }), 'waiting')
  assert.equal(policy.observe({ now: 13000, volume: 0.005 }), 'no-speech')
})

test('caps a turn at 45000ms', () => {
  const policy = createVoiceTurnPolicy()

  policy.observe({ now: 500, volume: 0.01 })
  policy.observe({ now: 700, volume: 0.05 })
  assert.equal(policy.observe({ now: 45499, volume: 0.05 }), 'continue')
  assert.equal(policy.observe({ now: 45500, volume: 0.05 }), 'max-duration')
})

test('reset starts a fresh waiting window', () => {
  const policy = createVoiceTurnPolicy()
  policy.observe({ now: 0, volume: 0.05 })
  policy.reset()

  assert.equal(policy.observe({ now: 20000, volume: 0.005 }), 'waiting')
})
