import { useEffect } from 'react'
import { useGameStore } from '@/store/gameStore'
import { AbilityText } from '@/components/ui/ManaSymbols'

/** How long the notice stays up: long enough to read a short line, short enough never to queue. */
const NOTICE_MS = 4000

/**
 * "Answered for you · Flametongue Kavu: Targeted Flametongue Kavu" — a transient top-centre notice
 * after the client answered a question that had only one legal answer (see `autoAnswer.ts`).
 *
 * The question itself is never shown, so this is how the player learns it was asked and what the
 * answer was — "No Dragon card to reveal", "Fail to find". It doesn't block anything: it fades on
 * its own, and a click dismisses it early.
 */
export function AutoAnswerNotice() {
  const notice = useGameStore((s) => s.autoAnswerNotice)
  const dismiss = useGameStore((s) => s.dismissAutoAnswerNotice)

  useEffect(() => {
    if (!notice) return
    const timer = setTimeout(() => {
      if (useGameStore.getState().autoAnswerNotice?.key === notice.key) dismiss()
    }, NOTICE_MS)
    return () => clearTimeout(timer)
  }, [notice, dismiss])

  if (!notice) return null
  return (
    <div
      key={notice.key}
      role="status"
      aria-live="polite"
      onClick={dismiss}
      title="Only one answer was legal, so it was given for you. You can turn this off in Preferences."
      style={{
        pointerEvents: 'auto',
        display: 'inline-flex',
        alignItems: 'center',
        flexWrap: 'wrap',
        justifyContent: 'center',
        gap: '3px 8px',
        width: 'max-content',
        boxSizing: 'border-box',
        textAlign: 'center',
        overflowWrap: 'anywhere',
        maxWidth: 'min(640px, calc(100vw - 32px))',
        padding: '6px 14px',
        borderRadius: 16,
        border: '1px solid rgba(148, 163, 184, 0.55)',
        background: 'rgba(12, 12, 18, 0.92)',
        boxShadow: '0 0 14px rgba(148, 163, 184, 0.25)',
        color: '#e8ecf5',
        fontSize: 12,
        fontWeight: 600,
        letterSpacing: '0.02em',
        cursor: 'pointer',
        animation: 'autoAnswerNoticeIn 220ms ease-out',
      }}
    >
      <span style={{ color: '#94a3b8', fontWeight: 700, whiteSpace: 'nowrap' }}>Answered for you</span>
      {notice.sourceName && <span style={{ fontWeight: 800 }}>{notice.sourceName}</span>}
      <span style={{ overflow: 'hidden', display: '-webkit-box', WebkitLineClamp: 3, WebkitBoxOrient: 'vertical' }}><AbilityText text={notice.text} size={12} /></span>
      <style>{`
        @keyframes autoAnswerNoticeIn {
          from { opacity: 0; transform: translateY(-6px); }
          to { opacity: 1; transform: translateY(0); }
        }
      `}</style>
    </div>
  )
}
