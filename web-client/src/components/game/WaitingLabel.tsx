import { useEffect, useState } from 'react'

/** Priority passes back and forth many times a turn; only a real wait is worth announcing. */
const WAIT_BEFORE_NAMING_MS = 600

/**
 * What the Pass button says while it can't be pressed: who the game is waiting for, once that has
 * lasted long enough to wonder about, and a dimmed "Pass" otherwise.
 */
export function WaitingLabel({ waitingFor, compact }: { waitingFor: string | null; compact: boolean }) {
  const isWaiting = waitingFor !== null
  const [shown, setShown] = useState(false)
  useEffect(() => {
    if (!isWaiting) return
    const timer = setTimeout(() => setShown(true), WAIT_BEFORE_NAMING_MS)
    return () => {
      clearTimeout(timer)
      setShown(false)
    }
  }, [isWaiting])

  if (!shown || waitingFor === null) return <>Pass</>
  return (
    <span
      role="status"
      title={`Waiting for ${waitingFor}`}
      style={{ color: '#c9cfdc', fontWeight: 500, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}
    >
      {compact ? 'Waiting…' : `Waiting for ${waitingFor}…`}
    </span>
  )
}
