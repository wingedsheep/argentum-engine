import { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react'
import { useGameStore, type DrawnFromCard, type RandomCardDraw, type RandomPickShow } from '@/store/gameStore.ts'
import { selectGameState } from '@/store/selectors.ts'
import type { EntityId } from '@/types'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { CARD_BACK_IMAGE_URL, getCardImageUrl } from '@/utils/cardImages.ts'
import { whereIs, type MoveDestination } from '../zoneMoves/planZoneMoves'
import { destinationRect } from '../zoneMoves/playZoneMoves'
import { DEAL_MS, NEXT_CARD_MS, SETTLE_MS, layOutCards, planSweep, spreadOut, type PickTiming, type Spot, type Stop } from './plan'
import styles from './CardDrawView.module.css'

const FLY_MS = 380
const FLIP_MS = 420
/** A drawn card is held up at least this tall, screen permitting. */
const READABLE_HEIGHT = 290
const GLIDE = 'cubic-bezier(0.25, 0.7, 0.2, 1)'

const at = (spot: Spot, scale = 1, turn = 0) =>
  `translate(${spot.x}px, ${spot.y}px) translate(-50%, -50%) rotate(${turn}deg) scale(${scale})`

const faceUrl = (face: DrawnFromCard) =>
  face.name === null && face.imageUri === null ? CARD_BACK_IMAGE_URL : getCardImageUrl(face.name ?? '', face.imageUri)

const ZONES: Partial<Record<string, MoveDestination>> = { Hand: 'hand', Graveyard: 'graveyard', Exile: 'exile' }

/** The middle of the hand or pile [draw] takes its cards from. */
function originOf(draw: RandomCardDraw, fallback: Spot): Spot {
  const to = ZONES[draw.zone]
  const rect = to ? destinationRect({ cardId: '' as EntityId, ownerId: draw.playerId, to }) : null
  return rect ? { x: rect.left + rect.width / 2, y: rect.top + rect.height / 2 } : fallback
}

/** The highlight's path over the cards: a sweep to the first drawn card, then straight on to the others. */
function pathOver(spots: readonly Spot[], draw: RandomCardDraw, sweepMs: number): Stop[] {
  const [first, ...others] = draw.drawn
  return [
    ...planSweep(spots, first!.index, sweepMs),
    ...others.map((d, i) => ({ index: d.index, at: sweepMs + i * NEXT_CARD_MS })),
  ]
}

/**
 * Cards drawn at random out of a hand or pile, shown: they are laid out on the table, face down for
 * whoever can't see them, a highlight runs over them and lands on the drawn one, which turns over and
 * then goes where the game sends it. Every time here counts from the start of this draw, so skipping
 * ahead is setting one clock.
 */
export function CardDrawView({ draw, timing, began, skipped, phase }: {
  draw: RandomCardDraw
  timing: PickTiming
  began: React.RefObject<number | null>
  skipped: boolean
  phase: RandomPickShow['phase']
}) {
  const stage = useRef<HTMLDivElement>(null)
  const cards = useRef<(HTMLDivElement | null)[]>([])
  const frame = useRef<HTMLDivElement>(null)
  const caption = useRef<HTMLDivElement>(null)
  const [scene] = useState(() => {
    const viewport = { w: window.innerWidth, h: window.innerHeight }
    const table = layOutCards(draw.cards.length, viewport)
    return { viewport, ...table, origin: originOf(draw, { x: viewport.w / 2, y: viewport.h / 2 }) }
  })
  const drawnAt = useMemo(() => new Map(draw.drawn.map((d) => [d.index, d])), [draw])

  /** Where each drawn card is held up: larger, and wholly on screen. */
  const held = useMemo(() => {
    const scale = Math.max(1.12, Math.min(READABLE_HEIGHT / scene.height, 2.2, draw.drawn.length > 1 ? 1.35 : 2.2))
    const size = { w: scene.width * scale, h: scene.height * scale }
    const spots = spreadOut(draw.drawn.map((d) => scene.spots[d.index]!), size, scene.viewport)
    return { scale, at: new Map(draw.drawn.map((d, i) => [d.index, spots[i]!])) }
  }, [scene, draw])

  useLayoutEffect(() => {
    const still = prefersReducedMotion()
    const lands = timing.landsAt - timing.start
    const run = (el: Element | null | undefined, frames: Keyframe[], delay: number, duration: number, easing = GLIDE) =>
      el?.animate(frames, { delay, duration, easing, fill: 'both' })
    const light = (el: Element | null | undefined, name: string) => el?.querySelector(`[data-part="${name}"]`)
    const deal = still ? 0 : DEAL_MS
    const stops = pathOver(scene.spots, draw, timing.sweepMs)
    const sweepEnds = lands - deal
    // When the highlight comes to each drawn card for good; the last stop on it, if it passed before.
    const found = new Map(draw.drawn.map((d) => [d.index, deal + Math.max(...stops.filter((s) => s.index === d.index).map((s) => s.at))]))

    if (stage.current) run(light(stage.current, 'dim'), [{ opacity: 0 }, { opacity: 1 }], 0, 260, 'ease-out')
    const ripple = Math.min(16, 180 / scene.spots.length)
    scene.spots.forEach((spot, i) => {
      const el = cards.current[i]
      if (!still) {
        const lean = ((i * 47) % 13) - 6
        run(el, [
          { transform: at(scene.origin, 0.45, lean * 2), opacity: 0 },
          { opacity: 1, offset: 0.35 },
          { transform: at(spot), opacity: 1 },
        ], i * ripple, DEAL_MS - 180 + 60)
      }
      const drawn = drawnAt.get(i)
      const face = light(el, 'face')
      if (!drawn) {
        run(face, [{ opacity: 1, filter: 'saturate(1)' }, { opacity: 0.28, filter: 'saturate(0.3)' }], lands, 300, 'ease-out')
      } else {
        const to = at(held.at.get(i)!, held.scale)
        // `replace` over the deal animation: later in the list, and only once it has started.
        el?.animate([{ transform: at(spot) }, { transform: to }], { delay: lands, duration: still ? 1 : FLIP_MS, easing: GLIDE, fill: 'forwards' })
        const turns = draw.cards[i]!.name === null && drawn.face.name !== null
        if (turns) {
          if (!still) {
            // The light would outline a card that is edge-on for a moment.
            light(el, 'glow')?.animate([{ opacity: 1 }, { opacity: 0, offset: 0.25 }, { opacity: 0, offset: 0.7 }, { opacity: 1 }], { delay: lands, duration: FLIP_MS + 80 })
          }
          run(light(el, 'turn'), still
            ? [{ transform: 'rotateY(180deg)' }, { transform: 'rotateY(0deg)' }]
            : [{ transform: 'rotateY(180deg)' }, { transform: 'rotateY(84deg)', offset: 0.5 }, { transform: 'rotateY(0deg)' }],
          lands, still ? 1 : FLIP_MS, 'cubic-bezier(0.4, 0, 0.3, 1)')
        }
        run(light(el, 'glow'), [{ opacity: 0 }, { opacity: 1 }], found.get(i) ?? lands, 180, 'ease-out')
        if (!still) {
          run(light(el, 'shine'), [{ transform: 'translateX(-100%)', opacity: 1 }, { transform: 'translateX(100%)', opacity: 1 }], lands + FLIP_MS * 0.7, 520, 'ease-in-out')
        }
      }
      // A little of the light stays behind on each card the highlight leaves.
      const heat = light(el, 'heat')
      if (!still) {
        for (const [s, stop] of stops.entries()) {
          if (stop.index !== i) continue
          const leaves = stops[s + 1]?.at ?? sweepEnds
          heat?.animate([{ opacity: 0 }, { opacity: 0.9, offset: 0.15 }, { opacity: 0 }], {
            delay: deal + stop.at, duration: Math.max(80, leaves - stop.at) + 260, easing: 'ease-out',
          })
        }
      }
    })

    // The frame rests on a card until the next one is due, then glides over.
    if (!still && sweepEnds > 0) {
      const path: Keyframe[] = [{ transform: at(scene.spots[stops[0]!.index]!), offset: 0, easing: 'linear' }]
      for (let s = 1; s < stops.length; s++) {
        const { index, at: when } = stops[s]!
        const travel = s === stops.length - 1 ? SETTLE_MS : Math.min(170, (stops[s + 1]!.at - when))
        path.push({ transform: at(scene.spots[stops[s - 1]!.index]!), offset: Math.min(1, when / sweepEnds), easing: 'cubic-bezier(0.5, 0, 0.3, 1)' })
        path.push({ transform: at(scene.spots[index]!), offset: Math.min(1, (when + travel) / sweepEnds), easing: 'linear' })
      }
      path.push({ transform: path[path.length - 1]!.transform!, offset: 1 })
      run(frame.current, path, deal, sweepEnds, 'linear')
      frame.current?.animate([{ opacity: 0 }, { opacity: 1 }], { delay: deal - 120, duration: 160, fill: 'both' })
      frame.current?.animate([{ opacity: 1 }, { opacity: 0 }], { delay: lands, duration: 160, fill: 'forwards' })
    }
    run(caption.current, still ? [{ opacity: 0 }, { opacity: 1 }] : [{ opacity: 0, translate: '0 8px' }, { opacity: 1, translate: '0 0' }], lands + 120, 260)
  }, [scene, draw, drawnAt, timing, held])

  // One clock for all of it, also when this draw starts late or the player skips to the landing.
  useLayoutEffect(() => {
    const elapsed = began.current === null ? 0 : performance.now() - began.current - timing.start
    if (elapsed < 30) return
    stage.current?.getAnimations({ subtree: true }).forEach((a) => { a.currentTime = elapsed })
  }, [skipped, began, timing])

  // The game has moved on: each drawn card leaves for wherever it is now.
  const released = phase === 'released'
  useEffect(() => {
    if (!released) return
    const still = prefersReducedMotion()
    const gameState = selectGameState(useGameStore.getState())
    for (const { index, cardId } of draw.drawn) {
      const el = cards.current[index]
      const to = cardId && gameState ? whereIs(gameState, cardId) : 'nowhere'
      const owner = (cardId && gameState?.cards[cardId]?.ownerId) || draw.playerId
      const rect = cardId ? destinationRect({ cardId, ownerId: owner, to }) : null
      if (!el) continue
      if (!rect || still) {
        el.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 300, fill: 'forwards' })
        continue
      }
      const end = { x: rect.left + rect.width / 2, y: rect.top + rect.height / 2 }
      el.animate([
        { transform: at(held.at.get(index)!, held.scale), opacity: 1 },
        { opacity: 1, offset: 0.7 },
        { transform: at(end, Math.min(rect.width / scene.width, 1)), opacity: 0 },
      ], { duration: FLY_MS, easing: 'cubic-bezier(0.45, 0, 0.3, 1)', fill: 'forwards' })
    }
  }, [released, draw, scene, held])

  const names = draw.drawn.map((d) => d.face.name ?? 'A card')
  const lowest = Math.max(...draw.drawn.map((d) => held.at.get(d.index)!.y)) + (scene.height * held.scale) / 2
  const size = { width: scene.width, height: scene.height }
  return (
    <div ref={stage} className={styles.stage} data-phase={phase} data-testid="random-cards">
      <div data-part="dim" className={styles.dim} />
      {draw.cards.map((card, i) => {
        const drawn = drawnAt.get(i)
        return (
          <div
            key={i}
            ref={(el) => { cards.current[i] = el }}
            className={styles.card}
            data-drawn={drawn !== undefined}
            style={{ ...size, transform: at(scene.spots[i]!) }}
          >
            <div data-part="glow" className={styles.glow} />
            <div data-part="face" className={styles.face}>
              {drawn && card.name === null && drawn.face.name !== null ? (
                <div data-part="turn" className={styles.turn}>
                  <img className={styles.front} src={faceUrl(drawn.face)} alt="" />
                  <img className={styles.back} src={CARD_BACK_IMAGE_URL} alt="" />
                </div>
              ) : <img src={faceUrl(card)} alt="" />}
            </div>
            <div data-part="heat" className={styles.heat} />
            {drawn && <div className={styles.shineClip}><div data-part="shine" className={styles.shine} /></div>}
          </div>
        )
      })}
      <div ref={frame} className={styles.frame} style={{ width: size.width + 10, height: size.height + 10 }} />
      <div ref={caption} className={styles.caption} role="status" style={{ top: Math.min(lowest + 14, scene.viewport.h - 70) }}>
        <div className={styles.plate}>
          {draw.sourceName && <span className={styles.source}>{draw.sourceName}</span>}
          <span className={styles.name}>{names.join(', ')}</span>
        </div>
      </div>
    </div>
  )
}
