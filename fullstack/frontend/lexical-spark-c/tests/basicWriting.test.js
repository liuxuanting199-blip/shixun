import { test } from 'node:test'
import assert from 'node:assert/strict'
import { checkWritingLocally } from '../src/utils/basicWriting.js'

test('short writing is described without inventing a quality score', () => {
  const result = checkWritingLocally('I love books.', 'B1')
  assert.equal(result.stats.wordCount, 3)
  assert.equal(result.targetWordCount, 150)
  assert.equal(result.scores, undefined)
  assert.match(result.issues.join(' '), /低于/)
})

test('local checks identify observable punctuation and connector signals', () => {
  const result = checkWritingLocally('i go school because it fun', 'A2')
  assert.equal(result.targetWordCount, 80)
  assert.equal(result.checks.startsWithCapital, false)
  assert.equal(result.checks.endsWithSentencePunctuation, false)
  assert.equal(result.checks.hasConnector, true)
})

test('rejects empty and oversized submissions', () => {
  assert.throws(() => checkWritingLocally('  '))
  assert.throws(() => checkWritingLocally('x'.repeat(12001)))
})

test('reports actionable observations and passages from the submitted text', () => {
  const result = checkWritingLocally('i like the the books . Because reading is fun.\n\nI also read every day.', 'A2')
  assert.equal(result.stats.paragraphs, 2)
  assert.equal(result.stats.sentenceCount, 3)
  assert.ok(result.stats.connectors.includes('because'))
  assert.ok(result.findings.some(item => item.type === '相邻重复词' && item.original.includes('the the')))
  assert.ok(result.findings.some(item => item.type === '小写的 I' && item.original.includes('i like')))
  assert.ok(result.findings.some(item => item.type === '标点前空格'))
})

test('provides sentence statistics and flags long sentences without treating them as errors', () => {
  const result = checkWritingLocally(`${Array(31).fill('word').join(' ')}. A short sentence.`, 'B1')
  assert.equal(result.stats.longestSentenceWords, 31)
  assert.equal(result.stats.averageSentenceWords, 17)
  assert.ok(result.findings.some(item => item.type === '较长句子' && item.tip.includes('不一定有错')))
})

test('quoted questions joined by or remain part of the surrounding sentence', () => {
  const text = 'He only asked, “Why?” or “What if?” or “Who said so?”\n\nAt first, people did not like it.'
  const result = checkWritingLocally(text, 'A2')
  assert.equal(result.stats.sentenceCount, 2)
  assert.equal(result.findings.filter(item => item.type === '句首大小写').length, 0)
})

test('still flags a genuine lowercase sentence after a full stop', () => {
  const result = checkWritingLocally('The door opened.\n\nsomeone entered.', 'A2')
  assert.ok(result.findings.some(item => item.type === '句首大小写' && item.original.startsWith('someone')))
})


test('the question-planter passage has no false capitalization prompts', () => {
  const text = `There was a man who did not plant trees. He planted questions.

Every day, he left a question with someone. He did not give answers. He only asked, “Why?” or “What if?” or “Who said so?”

At first, people did not like it. Questions without answers are like small stones in a shoe. They are uncomfortable. But slowly, the questions began to grow. One question made someone think. That person asked another question. Then another person began to ask questions too.

The man never built a house or wrote a book. No one remembered his name. But the questions stayed. They grew into ideas. They grew into new questions.

A tree gives shade for many years. A question gives something too: it makes people look up and think again. The man who planted questions knew one simple thing. Answers can make people stop thinking. A good question can make them start again.`
  const result = checkWritingLocally(text, 'A2')
  assert.equal(result.stats.wordCount, 152)
  assert.equal(result.stats.sentenceCount, 22)
  assert.equal(result.findings.filter(item => item.type === '句首大小写').length, 0)
})
