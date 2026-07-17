import type { Chapter } from '@/types/story'

const DELAY = 200

export function fetchChapter(chapterId: string): Promise<Chapter> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      id: chapterId,
      storyId: 'business-interview',
      order: 5,
      title: 'The First Interview',
      cefr: 'B1',
      paragraphs: [
        {
          enText: 'Emily walked into the conference room, her heart pounding. This was her first real job interview, and she wanted to make a great impression.',
          zhText: 'Emily走进会议室，心跳加速。这是她第一次真正的求职面试，她想给对方留下好印象。',
          interactiveWordIds: ['w1', 'w2', 'w3']
        },
        {
          enText: '"Good morning, Emily. Please take a seat," said the hiring manager with a warm smile.',
          zhText: '"早上好，Emily。请坐，"招聘经理微笑着说。',
          interactiveWordIds: ['w4', 'w5']
        },
        {
          enText: '"Thank you for having me. I am very excited about this opportunity," Emily replied confidently.',
          zhText: '"谢谢您给我这个机会。我对这个职位非常感兴趣，"Emily自信地回答。',
          interactiveWordIds: ['w6', 'w7', 'w8']
        }
      ],
      interactiveWords: [
        { id: 'w1', word: 'conference room', range: { start: 18, end: 33 }, pos: 'noun', meaning: '会议室', phonetic: '/ˈkɒnfərəns ruːm/' },
        { id: 'w2', word: 'heart pounding', range: { start: 47, end: 60 }, pos: 'idiom', meaning: '心跳加速', phonetic: '/hɑːt ˈpaʊndɪŋ/' },
        { id: 'w3', word: 'impression', range: { start: 107, end: 118 }, pos: 'noun', meaning: '印象', phonetic: '/ɪmˈpreʃən/' },
        { id: 'w4', word: 'hiring manager', range: { start: 19, end: 33 }, pos: 'noun', meaning: '招聘经理', phonetic: '/ˈhaɪərɪŋ ˈmænɪdʒər/' },
        { id: 'w5', word: 'warm smile', range: { start: 42, end: 52 }, pos: 'noun', meaning: '温暖的微笑', phonetic: '/wɔːm smaɪl/' },
        { id: 'w6', word: 'opportunity', range: { start: 46, end: 59 }, pos: 'noun', meaning: '机会', phonetic: '/ˌɒpəˈtjuːnəti/' },
        { id: 'w7', word: 'confidently', range: { start: 69, end: 81 }, pos: 'adv', meaning: '自信地', phonetic: '/ˈkɒnfɪdəntli/' },
        { id: 'w8', word: 'reply', range: { start: 85, end: 90 }, pos: 'verb', meaning: '回答', phonetic: '/rɪˈplaɪ/' }
      ],
      vocabularyIds: ['v1', 'v2', 'v3'],
      audio: {
        src: 'https://example.com/audio/chapter5.mp3',
        duration: 180,
        waveform: Array.from({ length: 60 }, (_, i) => Math.sin(i * 0.3) * 50 + 50)
      }
    } satisfies Chapter), DELAY)
  })
}
