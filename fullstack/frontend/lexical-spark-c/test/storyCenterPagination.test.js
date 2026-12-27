import test from 'node:test'
import assert from 'node:assert/strict'
import { getVisibleMobileCount } from '../src/utils/storyCenterMobile.js'

test('mobile story list starts with three items after a category change', () => {
  assert.equal(getVisibleMobileCount({ action: 'reset', current: 9, total: 12 }), 3)
})

test('mobile story list adds three items without exceeding the filtered total', () => {
  assert.equal(getVisibleMobileCount({ action: 'more', current: 3, total: 12 }), 6)
  assert.equal(getVisibleMobileCount({ action: 'more', current: 3, total: 4 }), 4)
})
