import test from 'node:test'
import assert from 'node:assert/strict'
import viteConfig from '../vite.config.js'

test('development server forwards the shared admin portal to Studio', () => {
  const config = typeof viteConfig === 'function' ? viteConfig({ command: 'serve', mode: 'development' }) : viteConfig

  assert.equal(config.server.proxy['/admin'].target, 'http://localhost:5174')
  assert.equal(config.server.strictPort, true)
})
