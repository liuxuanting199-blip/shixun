import type { Chapter, TranscriptLine } from '@/types/story'

const DELAY = 200

export function fetchListeningChapter(chapterId: string): Promise<{ chapter: Chapter; transcript: TranscriptLine[] }> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      chapter: {
        id: chapterId,
        storyId: 'business-interview',
        order: 5,
        title: 'The First Interview',
        cefr: 'B1',
        paragraphs: [],
        interactiveWords: [],
        vocabularyIds: [],
        audio: {
          src: 'https://example.com/audio/chapter5.mp3',
          duration: 180,
          waveform: Array.from({ length: 60 }, (_, i) => Math.sin(i * 0.3) * 50 + 50)
        }
      } satisfies Chapter,
      transcript: [
        { id: 't1', text: 'Emily walked into the conference room, her heart pounding.', startTime: 0, endTime: 5, translation: 'Emily走进会议室，心跳加速。' },
        { id: 't2', text: 'This was her first real job interview.', startTime: 5, endTime: 8, translation: '这是她第一次真正的求职面试。' },
        { id: 't3', text: '"Good morning, Emily. Please take a seat," said the hiring manager.', startTime: 8, endTime: 14, translation: '"早上好，Emily。请坐，"招聘经理说。' },
        { id: 't4', text: '"Thank you for having me. I am very excited about this opportunity," Emily replied confidently.', startTime: 14, endTime: 22, translation: '"谢谢您给我这个机会。我对这个职位非常感兴趣，"Emily自信地回答。' }
      ] satisfies TranscriptLine[]
    }), DELAY)
  })
}
