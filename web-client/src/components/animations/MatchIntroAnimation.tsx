import { useEffect, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { randomBackground } from '@/utils/background'
import { AvatarArt, hasAvatarArt } from '@/components/profile/AvatarArt'
import { initialOf } from '@/components/profile/avatars'
import styles from './MatchIntroAnimation.module.css'

type Phase = 'fadeIn' | 'slideIn' | 'hold' | 'fadeOut' | 'done'

/**
 * Full-screen intro shown when a match starts, before the mulligan screen: the landing art
 * full-bleed (the one place it isn't behind the interface) with the matchup in a glass band. Once the
 * band is up, a gold ring closes round the portrait of whoever goes first.
 */
export function MatchIntroAnimation() {
  const matchIntro = useGameStore((state) => state.matchIntro)
  const clearMatchIntro = useGameStore((state) => state.clearMatchIntro)
  const [phase, setPhase] = useState<Phase>('fadeIn')
  const introId = matchIntro?.seatIds?.join() ?? matchIntro?.opponentName

  useEffect(() => {
    if (!introId) return

    setPhase('fadeIn')

    const timers: ReturnType<typeof setTimeout>[] = []

    // Phase 1: Fade in the art (0-200ms)
    timers.push(setTimeout(() => setPhase('slideIn'), 200))
    // Phase 2: Bring up the matchup band (200-700ms)
    timers.push(setTimeout(() => setPhase('hold'), 700))
    // Phase 3: Hold while who goes first is shown and read (700-2500ms)
    timers.push(setTimeout(() => setPhase('fadeOut'), 2500))
    // Phase 4: Fade out (2500-3100ms)
    timers.push(setTimeout(() => {
      setPhase('done')
      clearMatchIntro()
    }, 3100))

    return () => { timers.forEach(clearTimeout) }
    // The starting player arrives while this runs, and must not start it over.
  }, [introId, clearMatchIntro])

  if (!matchIntro || phase === 'done') return null

  const isFadeOut = phase === 'fadeOut'
  const isVisible = phase === 'slideIn' || phase === 'hold' || phase === 'fadeOut'

  const settled = phase === 'hold' || phase === 'fadeOut'
  const starterId = settled ? matchIntro.startingPlayerId : undefined
  /** Whether this seat (0 is yours) goes first; undefined until that is shown. */
  const goesFirst = (seat: number) => (starterId ? matchIntro.seatIds?.[seat] === starterId : undefined)

  const backdropClass = [
    styles.backdrop,
    phase !== 'fadeIn' && !isFadeOut ? styles.backdropVisible : '',
    isFadeOut ? styles.backdropFadeOut : '',
  ].filter(Boolean).join(' ')

  const bandClass = [
    styles.band,
    isVisible && !isFadeOut ? styles.bandVisible : '',
    isFadeOut ? styles.bandFadeOut : '',
  ].filter(Boolean).join(' ')

  return (
    <div className={backdropClass}>
      <div className={styles.art} style={{ backgroundImage: `url(${randomBackground})` }} aria-hidden />
      <div className={styles.shade} aria-hidden />
      <div className={bandClass}>
        {/* Player (left): portrait on the outer edge, name toward the VS. */}
        <div className={`${styles.side} ${styles.sidePlayer}`}>
          <Portrait name={matchIntro.playerName} avatar={matchIntro.playerAvatar} first={goesFirst(0)} />
          <div className={styles.sideText}>
            <p className={styles.playerName}>{matchIntro.playerName}</p>
            <GoesFirst show={goesFirst(0)} you />
            {matchIntro.playerRecord && (
              <p className={styles.playerRecord}>{matchIntro.playerRecord}</p>
            )}
          </div>
        </div>

        {/* VS (center) */}
        <div className={styles.vs}>
          {matchIntro.round != null && (
            <p className={styles.roundLabel}>Round {matchIntro.round}</p>
          )}
          {matchIntro.matchGame != null && (
            <p className={styles.roundLabel}>{matchIntro.matchGame}</p>
          )}
          <p className={styles.vsText}>vs</p>
        </div>

        {/* Opponent (right) */}
        <div className={`${styles.side} ${styles.sideOpponent}`}>
          {matchIntro.opponentNames.length > 1 ? (
            // A pod: the opponents side by side, each a medallion with its name beneath — sized down
            // as the table fills so the row always fits its half of the band.
            <div className={styles.pod} data-count={Math.min(matchIntro.opponentNames.length, 5)}>
              {matchIntro.opponentNames.map((name, i) => (
                <div key={i} className={styles.podSeat}>
                  <Portrait name={name} avatar={matchIntro.opponentAvatars?.[i]} first={goesFirst(i + 1)} seat />
                  <p className={styles.podName} title={name}>{name}</p>
                  <GoesFirst show={goesFirst(i + 1)} />
                </div>
              ))}
            </div>
          ) : (
            <>
              <div className={styles.sideText}>
                <p className={styles.playerName}>{matchIntro.opponentName}</p>
                <GoesFirst show={goesFirst(1)} />
                {matchIntro.opponentRecord && (
                  <p className={styles.playerRecord}>{matchIntro.opponentRecord}</p>
                )}
              </div>
              <Portrait name={matchIntro.opponentName} avatar={matchIntro.opponentAvatars?.[0]} first={goesFirst(1)} />
            </>
          )}
        </div>
      </div>
    </div>
  )
}

function GoesFirst({ show = false, you = false }: { show: boolean | undefined; you?: boolean }) {
  return <p className={styles.goesFirst} data-show={show} aria-hidden={!show}>{you ? 'You go first' : 'Goes first'}</p>
}

/** A seat's account avatar, or its initial for guests and AI, so both sides of the VS stay balanced. */
function Portrait({ name, avatar, first, seat = false }: { name: string; avatar: string | null | undefined; first: boolean | undefined; seat?: boolean }) {
  const art = hasAvatarArt(avatar)
  return (
    <span className={seat ? styles.portraitSeat : styles.portrait} data-portrait={art} data-first={first} aria-hidden>
      {art ? <AvatarArt avatar={avatar} /> : initialOf(name)}
    </span>
  )
}
