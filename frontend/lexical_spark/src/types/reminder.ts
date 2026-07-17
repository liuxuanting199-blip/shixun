/**
 * Reminder modal state — global, used by Dashboard trigger.
 * Inferred from C11 (Today's reminder Modal).
 */

export interface ReminderState {
  open: boolean
  illustration?: string
  title: string
  body: string
  recommended?: {
    chapterId: string
    title: string
    duration: number                      // minutes
  }
  primaryLabel?: string
  secondaryLabel?: string
}
