import test from 'node:test'
import assert from 'node:assert/strict'
import { resolveUserLoginUrl } from '../src/lib/adminNavigation.js'

test('development admin exit returns to the user app login instead of the Studio login', () => {
  assert.equal(
    resolveUserLoginUrl({ isDevelopment: true, currentOrigin: 'http://localhost:5174' }),
    'http://localhost:5173/login'
  )
})

test('deployed admin exit stays on the shared site login', () => {
  assert.equal(
    resolveUserLoginUrl({ isDevelopment: false, currentOrigin: 'https://learn.example.com' }),
    'https://learn.example.com/login'
  )
})
