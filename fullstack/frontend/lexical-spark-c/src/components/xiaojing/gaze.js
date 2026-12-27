const MAX_X = 3
const MAX_Y = 2.4
const MAX_SCALE = 1.04

/**
 * Converts a pointer position into a small, bounded eye movement.
 * Outside the companion's own neighbourhood it intentionally returns the
 * resting pose, so a page full of companions does not stare at the cursor.
 */
export function calculateGaze({ pointerX, pointerY, centerX, centerY, activationRadius }) {
  const dx = pointerX - centerX
  const dy = pointerY - centerY
  const distance = Math.hypot(dx, dy)

  if (!Number.isFinite(distance) || activationRadius <= 0 || distance > activationRadius) {
    return { active: false, x: 0, y: 0, scale: 1 }
  }

  const directionX = distance > 0 ? dx / distance : 0
  const directionY = distance > 0 ? dy / distance : 0
  const closeness = 1 - distance / activationRadius
  const movement = 0.45 + closeness * 0.55

  return {
    active: true,
    x: directionX * MAX_X * movement,
    y: directionY * MAX_Y * movement,
    scale: 1 + closeness * (MAX_SCALE - 1),
  }
}
