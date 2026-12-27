import test from 'node:test'
import assert from 'node:assert/strict'
import { getMobilePrimaryAction } from '../src/utils/dashboardMobile.js'

test('a progressing story gives the mobile home a continue action', () => {
  assert.deepEqual(
    getMobilePrimaryAction({ story: { id: 8 }, hasProgress: true }),
    { label: '继续学习', to: '/story/8' }
  )
})

test('an empty or failed story list still gives the mobile home a start path', () => {
  assert.deepEqual(
    getMobilePrimaryAction({ story: null, hasProgress: false }),
    { label: '去选一篇故事', to: '/story-center' }
  )
})
