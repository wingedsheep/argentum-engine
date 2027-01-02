import { useEffect, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { randomBackground } from '@/utils/background'
import { AvatarArt, hasAvatarArt } from '@/components/profile/AvatarArt'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { initialOf } from '@/components/profile/avatars'
import { hopsToStarter } from './starterDraw'
import styles from './MatchIntroAnimation.module.css'

type Phase = 'fadeIn' | 'slideIn' | 'hold' | 'fadeOut' | 'done'

/**
 * Full-screen intro shown when a match starts, before the mulligan screen: the landing art
 * full-bleed (the one place it isn't behind the interface) with the matchup in a glass band.
 */
export function MatchIntroAnimation() {
  const matchIntro = useGameStore((state) => state.matchIntro)
  const clearMatchIntro = useGameStore((state) => state.clearMatchIntro)
  const [phase, setPhase] = useState<Phase>('fadeIn')
  const introId = matchIntro?.seatIds?.join() ?? matchIntro?.opponentName
  const startsAt = matchIntro?.startingPlayerId ? matchIntro.seatIds?.indexOf(matchIntro.startingPlayerId) ?? -1 : -1
  const draw = useStarterDraw(startsAt, matchIntro?.seatIds?.length ?? 0, matchIntro?.starterChosen ?? false, phase === 'hold' || phase === 'fadeOut')

  useEffect(() => {
    if (!introId) return

    setPhase('fadeIn')

    const timers: ReturnType<typeof setTimeout>[] = []

    // Phase 1: Fade in the art (0-200ms)
    timers.push(setTimeout(() => setPhase('slideIn'), 200))
    // Phase 2: Bring up the matchup band (200-700ms)
    timers.push(setTimeout(() => setPhase('hold'), 700))
    // Phase 3: Hold while who goes first is drawn and read (700-3100ms)
    timers.push(setTimeout(() => setPhase('fadeOut'), 3100))
    // Phase 4: Fade out (3100-3700ms)
    timers.push(setTimeout(() => {
      setPhase('done')
      clearMatchIntro()
    }, 3700))

    return () => { timers.forEach(clearTimeout) }
    // The starting player arrives while this runs, and must not start it over.
  }, [introId, clearMatchIntro])

  if (!matchIntro || phase === 'done') return null

  const isFadeOut = phase === 'fadeOut'
  const isVisible = phase === 'slideIn' || phase === 'hold' || phase === 'fadeOut'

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
          <Portrait name={matchIntro.playerName} avatar={matchIntro.playerAvatar} light={draw(0)} />
          <div className={styles.sideText}>
            <p className={styles.playerName}>{matchIntro.playerName}</p>
            <GoesFirst show={draw(0) === 'first'} />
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
                  <Portrait name={name} avatar={matchIntro.opponentAvatars?.[i]} light={draw(i + 1)} seat />
                  <p className={styles.podName} title={name}>{name}</p>
                  <GoesFirst show={draw(i + 1) === 'first'} />
                </div>
              ))}
            </div>
          ) : (
            <>
              <div className={styles.sideText}>
                <p className={styles.playerName}>{matchIntro.opponentName}</p>
                <GoesFirst show={draw(1) === 'first'} />
                {matchIntro.opponentRecord && (
                  <p className={styles.playerRecord}>{matchIntro.opponentRecord}</p>
                )}
              </div>
              <Portrait name={matchIntro.opponentName} avatar={matchIntro.opponentAvatars?.[0]} light={draw(1)} />
            </>
          )}
        </div>
      </div>
    </div>
  )
}

/** What a portrait shows of the draw for first player: the light passing by, or staying. */
type Light = 'passing' | 'first' | 'waiting' | undefined

/** Runs a light round the portraits until it stops at whoever goes first. */
function useStarterDraw(starter: number, seats: number, chosen: boolean, ready: boolean): (seat: number) => Light {
  const [lit, setLit] = useState<{ seat: number; done: boolean } | null>(null)
  useEffect(() => {
    if (starter < 0 || seats < 2) { setLit(null); return }
    if (!ready) return
    // Nothing is drawn when a player chose who starts, as the loser of the last game does.
    if (chosen || prefersReducedMotion()) { setLit({ seat: starter, done: true }); return }
    const hops = hopsToStarter(starter, seats)
    const timers = hops.map(({ seat, at }, i) => setTimeout(() => setLit({ seat, done: i === hops.length - 1 }), at))
    return () => timers.forEach(clearTimeout)
  }, [starter, seats, chosen, ready])
  return (seat) => (!lit ? undefined : lit.seat === seat ? (lit.done ? 'first' : 'passing') : lit.done ? 'waiting' : undefined)
}

function GoesFirst({ show }: { show: boolean }) {
  return <p className={styles.goesFirst} data-show={show} aria-hidden={!show}>Goes first</p>
}

/** A seat's account avatar, or its initial for guests and AI, so both sides of the VS stay balanced. */
function Portrait({ name, avatar, light, seat = false }: { name: string; avatar: string | null | undefined; light: Light; seat?: boolean }) {
  const art = hasAvatarArt(avatar)
  return (
    <span className={seat ? styles.portraitSeat : styles.portrait} data-portrait={art} data-light={light} aria-hidden>
      {art ? <AvatarArt avatar={avatar} /> : initialOf(name)}
    </span>
  )
}
