import test from 'node:test'
import assert from 'node:assert/strict'
import { getReviewPrimaryAction } from '../src/utils/mobilePriorityContent.js'

test('review gives empty and non-empty queues an unambiguous next action', () => {
  assert.deepEqual(getReviewPrimaryAction(0), { label: '去故事中心', to: '/story-center' })
  assert.deepEqual(getReviewPrimaryAction(10), { label: '开始复习', to: null })
})

