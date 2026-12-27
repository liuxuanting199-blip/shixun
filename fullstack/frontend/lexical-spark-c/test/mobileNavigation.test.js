import test from 'node:test'
import assert from 'node:assert/strict'
import { mobileNavItems, isMobileNavActive } from '../src/utils/mobileNavigation.js'

test('mobile navigation exposes only today, stories, review and profile', () => {
  assert.deepEqual(
    mobileNavItems.map((item) => item.to),
    ['/dashboard', '/story-center', '/review', '/profile']
  )
})

test('mobile navigation keeps a detail route active under its parent section', () => {
  assert.equal(isMobileNavActive('/story/12', '/story-center'), true)
  assert.equal(isMobileNavActive('/dashboard', '/story-center'), false)
})
