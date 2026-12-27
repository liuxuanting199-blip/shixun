import test from 'node:test'
import assert from 'node:assert/strict'
import { calculateGaze } from './gaze.js'

test('keeps eyes centered when the pointer is outside the companion activation radius', () => {
  const gaze = calculateGaze({
    pointerX: 520, pointerY: 100,
    centerX: 100, centerY: 100,
    activationRadius: 180,
  })

  assert.deepEqual(gaze, { active: false, x: 0, y: 0, scale: 1 })
})

test('moves eyes gently toward a nearby pointer without exceeding the safe gaze range', () => {
  const gaze = calculateGaze({
    pointerX: 145, pointerY: 120,
    centerX: 100, centerY: 100,
    activationRadius: 180,
  })

  assert.equal(gaze.active, true)
  assert.ok(gaze.x > 0 && gaze.x <= 3)
  assert.ok(gaze.y > 0 && gaze.y <= 2.4)
  assert.ok(gaze.scale > 1 && gaze.scale <= 1.04)
})
