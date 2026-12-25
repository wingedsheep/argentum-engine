import { useEffect, useState, useCallback } from 'react'
import { useGameStore, type CoinFlipAnimation } from '@/store/gameStore.ts'

const ANIMATION_DURATION = 2000 // ms total
const SCALE_IN_DURATION = 200
const HOLD_DURATION = 1400

/**
 * Single coin flip animation — shows the result centered on screen.
 */
function CoinFlipAnimationCard({
  animation,
  onComplete,
}: {
  animation: CoinFlipAnimation
  onComplete: () => void
}) {
  const [progress, setProgress] = useState(0)

  useEffect(() => {
    const startDelay = Math.max(0, animation.startTime - Date.now())

    const startAnimation = () => {
      const startTime = Date.now()

      const animate = () => {
        const elapsed = Date.now() - startTime
        const newProgress = Math.min(1, elapsed / ANIMATION_DURATION)
        setProgress(newProgress)

        if (newProgress < 1) {
          requestAnimationFrame(animate)
        } else {
          setTimeout(onComplete, 50)
        }
      }

      requestAnimationFrame(animate)
    }

    const timeoutId = setTimeout(startAnimation, startDelay)
    return () => clearTimeout(timeoutId)
  }, [animation.startTime, onComplete])

  // Phase-based animation
  const scaleInEnd = SCALE_IN_DURATION / ANIMATION_DURATION
  const holdEnd = (SCALE_IN_DURATION + HOLD_DURATION) / ANIMATION_DURATION

  let scale: number
  let opacity: number

  if (progress < scaleInEnd) {
    const t = progress / scaleInEnd
    const eased = 1 - Math.pow(1 - t, 3)
    scale = eased
    opacity = eased
  } else if (progress < holdEnd) {
    scale = 1
    opacity = 1
  } else {
    const t = (progress - holdEnd) / (1 - holdEnd)
    scale = 1
    opacity = 1 - t
  }

  const won = animation.won
  // Green is good for the viewer: an opponent losing their flip reads LOST, in green.
  const good = won === null ? null : animation.isOpponent ? !won : won
  const ignored = animation.ignored === true

  // An ignored coin is shown greyed out: it was really flipped, but nothing read its result, so it
  // must not read as a win or a loss the player actually got.
  const glowColor = ignored
    ? 'rgba(148, 163, 184, 0.35)'
    : good === null
      ? 'rgba(234, 179, 8, 0.5)'
      : good
        ? 'rgba(34, 197, 94, 0.5)'
        : 'rgba(239, 68, 68, 0.5)'
  const borderColor = ignored ? '#64748b' : good === null ? '#ca8a04' : good ? '#22c55e' : '#ef4444'
  const bgColor = ignored
    ? 'rgba(100, 116, 139, 0.12)'
    : good === null
      ? 'rgba(234, 179, 8, 0.15)'
      : good
        ? 'rgba(34, 197, 94, 0.15)'
        : 'rgba(239, 68, 68, 0.15)'
  const textColor = ignored ? '#94a3b8' : good === null ? '#facc15' : good ? '#4ade80' : '#f87171'
  const resultText = ignored || won === null ? (animation.heads ? 'HEADS' : 'TAILS') : won ? 'WON' : 'LOST'
  const label = ignored
    ? `${animation.sourceName} — Ignored`
    : won === null
      ? `${animation.sourceName} — Coin flip`
      : `${animation.sourceName} — ${animation.isOpponent ? 'Opponent’s coin' : 'Coin'} flip ${won ? 'won' : 'lost'}`

  // Fan a simultaneous batch out horizontally so two coins from one Krark's Thumb flip do not land
  // on top of each other. A lone coin keeps the centred position it has always had.
  const laneCount = animation.laneCount ?? 1
  const laneIndex = animation.laneIndex ?? 0
  // One coin per age counter can outgrow the screen, so a long row closes up and its coins shrink.
  const laneSpacing = Math.min(170, (window.innerWidth - 40) / laneCount)
  const coinSize = laneCount > 1 ? Math.min(120, laneSpacing - 8) : 120
  // Too narrow for a label per coin: they share one, on the middle coin.
  const sharedLabel = laneCount > 1 && laneSpacing < 100
  const showLabel = !sharedLabel || laneIndex === Math.floor((laneCount - 1) / 2)
  const laneOffset = (laneIndex - (laneCount - 1) / 2) * laneSpacing

  return (
    <div
      style={{
        position: 'fixed',
        left: '50%',
        top: '50%',
        transform: `translate(calc(-50% + ${laneOffset}px), -50%) scale(${scale})`,
        opacity: ignored ? opacity * 0.75 : opacity,
        zIndex: 'calc(var(--z-animation) + 2)' as unknown as number,
        pointerEvents: 'none',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        gap: 8,
      }}
    >
      {/* Glow background */}
      <div
        style={{
          position: 'absolute',
          inset: -30,
          borderRadius: '50%',
          background: `radial-gradient(ellipse at center, ${glowColor} 0%, transparent 70%)`,
          filter: 'blur(15px)',
        }}
      />

      {/* Coin circle */}
      <div
        style={{
          width: coinSize,
          height: coinSize,
          flexShrink: 0,
          borderRadius: '50%',
          border: `3px solid ${borderColor}`,
          backgroundColor: bgColor,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          boxShadow: `0 0 30px ${glowColor}, 0 8px 32px rgba(0, 0, 0, 0.8)`,
        }}
      >
        <span
          style={{
            color: textColor,
            fontSize: ((ignored || won === null ? 22 : 28) * coinSize) / 120,
            fontWeight: 800,
            fontFamily: 'Impact, sans-serif',
            letterSpacing: coinSize < 80 ? 0 : 2,
            textShadow: `0 0 10px ${glowColor}`,
          }}
        >
          {resultText}
        </span>
      </div>

      {/* Source label */}
      {showLabel && <div
        style={{
          backgroundColor: sharedLabel ? '#475569dd' : `${borderColor}dd`,
          color: '#fff',
          borderRadius: 4,
          fontSize: 13,
          fontWeight: 600,
          // In a row of coins the label wraps inside its own lane instead of running over the next one.
          whiteSpace: laneCount > 1 && !sharedLabel ? 'normal' : 'nowrap',
          maxWidth: laneCount > 1 && !sharedLabel ? laneSpacing - 10 : undefined,
          boxSizing: 'border-box',
          padding: '4px 12px',
          ...(sharedLabel ? { position: 'absolute' as const, top: '100%', marginTop: 8 } : {}),
          textAlign: 'center',
          boxShadow: '0 2px 8px rgba(0, 0, 0, 0.5)',
        }}
      >
        {sharedLabel ? `${animation.sourceName} — ${animation.isOpponent ? 'Opponent’s coin' : 'Coin'} flips` : label}
      </div>}
    </div>
  )
}

/**
 * Container for all active coin flip animations.
 */
export function CoinFlipAnimations() {
  const coinFlipAnimations = useGameStore((state) => state.coinFlipAnimations)
  const removeCoinFlipAnimation = useGameStore((state) => state.removeCoinFlipAnimation)

  const handleComplete = useCallback(
    (id: string) => {
      removeCoinFlipAnimation(id)
    },
    [removeCoinFlipAnimation]
  )

  if (coinFlipAnimations.length === 0) return null

  return (
    <>
      {coinFlipAnimations.map((animation) => (
        <CoinFlipAnimationCard
          key={animation.id}
          animation={animation}
          onComplete={() => handleComplete(animation.id)}
        />
      ))}
    </>
  )
}
