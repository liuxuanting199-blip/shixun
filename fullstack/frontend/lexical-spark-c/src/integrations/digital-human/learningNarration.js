const normalizeSpeech = (value) => String(value || '').replace(/\s+/g, ' ').trim()

export function hasHanCharacters(value) {
  return /[\u3400-\u9fff]/.test(String(value || ''))
}

export function buildDiagnosticNarration(question = {}) {
  return [question.openingLine, question.passage, question.question]
    .map(normalizeSpeech)
    .filter(Boolean)
    .join(' ')
    .slice(0, 900)
}

export function buildDiagnosticFeedbackNarration(answer = {}) {
  const parts = []
  const suggestion = normalizeSpeech(answer.englishSuggestion)
  if ((answer.detectedLanguage === 'zh' || answer.detectedLanguage === 'mixed') && suggestion) {
    parts.push(`你可以这样用英语说：${suggestion}`)
  }
  if (answer.coachReply) parts.push(normalizeSpeech(answer.coachReply))
  if (Number.isFinite(Number(answer.communicationScore))) {
    parts.push(`这次表达得分 ${Math.round(Number(answer.communicationScore))} 分。`)
  }
  return parts.join(' ').slice(0, 700)
}

export function buildStoryConversationOpening({ storyTitle, chapterTitle, storyContext } = {}) {
  const story = normalizeSpeech(storyTitle) || 'this story'
  const chapter = normalizeSpeech(chapterTitle)
  const context = normalizeSpeech(storyContext).slice(0, 320)
  const location = chapter ? ` In ${chapter},` : ''
  return `Let us practise a conversation from ${story}.${location} ${context} What would you say next?`
    .replace(/\s+/g, ' ')
    .trim()
}
