import test from 'node:test'
import assert from 'node:assert/strict'

import { createCredentialConfirmation } from '../src/integrations/auth/credentialConfirmation.js'
import { createDiagnosticOpening } from '../src/integrations/conversation/diagnosticPresentation.js'
import { shouldAutoListen } from '../src/integrations/conversation/interactionMode.js'

test('registration confirmation retains the exact credentials until the learner continues', () => {
  const confirmation = createCredentialConfirmation('learner_88', 'SafePass123')

  assert.deepEqual(confirmation, {
    username: 'learner_88',
    password: 'SafePass123',
    title: '先保存你的登录信息',
  })
})

test('diagnostic opening introduces Xiaojing in Chinese before an English question', () => {
  const opening = createDiagnosticOpening()

  assert.match(opening.display, /我是小镜/)
  assert.match(opening.display, /Hi! Imagine we have just met at a café\./)
})

test('only advanced mode starts listening without a learner click', () => {
  assert.equal(shouldAutoListen('guided'), false)
  assert.equal(shouldAutoListen('hands-free'), true)
})
