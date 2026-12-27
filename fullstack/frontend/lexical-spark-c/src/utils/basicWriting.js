const ENGLISH_WORDS = /[A-Za-z]+(?:['’][A-Za-z]+)?/g
const CONNECTORS = /\b(?:because|however|therefore|although|for example|finally|first|then|also|but|and|so|since|while|in addition|as a result)\b/gi

function segmentSentences(text) {
  const segments = typeof Intl.Segmenter === 'function'
    ? [...new Intl.Segmenter('en', { granularity: 'sentence' }).segment(text)]
      .map(part => part.segment.trim()).filter(Boolean)
    : text.split(/(?<=[.!?]["”]?)\s+/).map(part => part.trim()).filter(Boolean)
  // A series such as “Why?” or “What if?” is one surrounding sentence.
  const merged = []
  for (const part of segments) {
    if (merged.length && /[.!?]["”’']$/.test(merged[merged.length - 1]) && /^(?:or|and)\s+["“‘']/i.test(part)) {
      merged[merged.length - 1] += ' ' + part
    } else {
      merged.push(part)
    }
  }
  return merged
}

export function checkWritingLocally(text, level = 'B1') {
  if (!text || !text.trim()) throw new Error('写作内容不能为空')
  if (text.length > 12000) throw new Error('写作内容不能超过 12000 个字符')
  const trimmed = text.trim()
  const words = trimmed.match(ENGLISH_WORDS) || []
  const uniqueWords = new Set(words.map(word => word.toLowerCase())).size
  const sentenceList = segmentSentences(trimmed)
  const sentenceLengths = sentenceList.map(sentence => (sentence.match(ENGLISH_WORDS) || []).length)
  const sentenceCount = sentenceList.length
  const paragraphs = trimmed.split(/(?:\r?\n\s*){2,}/).filter(p => p.trim()).length
  const connectorMatches = [...trimmed.matchAll(CONNECTORS)].map(match => match[0].toLowerCase())
  const connectors = [...new Set(connectorMatches)]
  const target = ({ A1: 80, A2: 80, B1: 150, B2: 150, C1: 220, C2: 220 })[String(level || 'B1').toUpperCase()] || 120
  const checks = {
    startsWithCapital: /^[A-Z]/.test(trimmed),
    endsWithSentencePunctuation: /[.!?]["'”’)]*$/.test(trimmed),
    reasonableSpacing: !trimmed.includes('  ') && !/\s+[,.!?]/.test(trimmed),
    hasConnector: connectorMatches.length > 0,
  }
  const findings = []
  const add = (type, original, tip) => findings.push({ type, original, tip })
  const excerpt = (match) => trimmed.slice(Math.max(0, match.index - 28), Math.min(trimmed.length, match.index + match[0].length + 28)).trim()
  for (const match of trimmed.matchAll(/\b([a-zA-Z]+)\s+\1\b/gi)) {
    add('相邻重复词', excerpt(match), `发现“${match[0]}”，可确认是否为有意重复。`)
  }
  for (const match of trimmed.matchAll(/\bi\b/g)) {
    add('小写的 I', excerpt(match), '如果这里表示“我”，通常应写成大写 I。')
  }
  for (const sentence of sentenceList) {
    const first = sentence.match(/^[\s"'“‘(]*([a-z])/)
    if (first) add('句首大小写', sentence.slice(0, 100), '检查句首字母是否需要大写。')
  }
  for (const match of trimmed.matchAll(/[ \t]+([,.!?])/g)) {
    add('标点前空格', excerpt(match), `通常应删除 ${match[1]} 前的空格。`)
  }
  const longSentences = sentenceList.map((sentence, index) => ({ sentence, length: sentenceLengths[index] }))
    .filter(item => item.length > 30)
  for (const item of longSentences) {
    add('较长句子', item.sentence.slice(0, 150), `约 ${item.length} 个英文词；可检查是否需要拆分，长句本身并不一定有错。`)
  }
  const issues = []
  const suggestions = []
  if (words.length < target) {
    issues.push(`当前约 ${words.length} 词，低于按等级估算的 ${target} 词建议。`)
    suggestions.push('可补充一个具体例子或原因；实际篇幅请以题目要求为准。')
  }
  if (sentenceCount < 3) suggestions.push('如果题目要求短文，可以尝试用观点、原因和例子展开。')
  if (words.length >= 100 && paragraphs === 1) suggestions.push('检测到一个段落；如果题目要求分段，可检查是否需要区分观点和例子。')
  if (!checks.hasConnector) suggestions.push('未检测到常见连接词；需要连接观点时可考虑 because、however 或 for example。')
  if (!checks.endsWithSentencePunctuation) issues.push('末尾未检测到英文句末标点，请检查是否需要补充。')
  if (findings.length) suggestions.push('可查看下方标出的原文和检查建议。')
  if (!suggestions.length) suggestions.push('对照题目检查是否回答了各项要求，并核对时态和表达。')
  return {
    targetWordCount: target, checks, issues, suggestions,
    findings: findings.slice(0, 20), findingsTotal: findings.length,
    stats: { wordCount: words.length, sentenceCount, uniqueWords, paragraphs,
      averageSentenceWords: sentenceCount ? Math.round(words.length / sentenceCount * 10) / 10 : 0,
      longestSentenceWords: Math.max(0, ...sentenceLengths),
      connectorCount: connectorMatches.length, connectors: connectors.slice(0, 12),
      typeTokenRatio: words.length ? Math.round(uniqueWords * 100 / words.length) : 0 },
    summary: '本地检查提供词句统计和书写提示；不评价语法、切题或文章质量，也不提供综合评分。建议词数按等级估算，请以题目要求为准。',
    engine: 'browser-writing-signals-v2', assessmentType: 'basic_rule_based', aiPowered: false,
  }
}
