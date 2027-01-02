import { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react'
import { useGameStore, type RandomPick, type RandomPickShow } from '@/store/gameStore.ts'
import { selectGameState } from '@/store/selectors.ts'
import type { EntityId } from '@/types'
import { targetAnchorElement } from '@/utils/cardAnchor.ts'
import { INTRO_MS, SETTLE_MS, planSweep, type PickTiming, type Stop } from './plan'
import { isCardDraw } from '@/store/slices/handlers/randomPickGate'
import { CardDrawView } from './CardDrawView'
import styles from './RandomPick.module.css'

interface Box {
  x: number
  y: number
  w: number
  h: number
  r: number
}

/** Space between a card and the frame around it. */
const FRAME_GAP = 4
/** How quickly a target the highlight left cools down. */
const TRAIL_MS = 210
const CAPTION_WIDTH = 260
const CAPTION_HEIGHT = 58

const clamp = (v: number, lo: number, hi: number) => Math.max(lo, Math.min(hi, v))
const mix = (a: number, b: number, t: number) => a + (b - a) * t
const easeInOut = (t: number) => (t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2)
const easeOut = (t: number) => 1 - Math.pow(1 - t, 3)

const mixBox = (a: Box, b: Box, t: number): Box => ({
  x: mix(a.x, b.x, t),
  y: mix(a.y, b.y, t),
  w: mix(a.w, b.w, t),
  h: mix(a.h, b.h, t),
  r: mix(a.r, b.r, t),
})

const grow = (box: Box, by: number): Box => ({
  x: box.x - by, y: box.y - by, w: box.w + by * 2, h: box.h + by * 2, r: box.r + by,
})

const center = (box: Box) => ({ x: box.x + box.w / 2, y: box.y + box.h / 2 })

function measure(element: Element): Box {
  const rect = element.getBoundingClientRect()
  const radius = getComputedStyle(element).borderTopLeftRadius
  const shortest = Math.min(rect.width, rect.height)
  const r = radius.endsWith('%') ? (shortest * parseFloat(radius)) / 100 : parseFloat(radius) || 0
  return { x: rect.left, y: rect.top, w: rect.width, h: rect.height, r: Math.min(r, shortest / 2) }
}

function place(element: HTMLElement | null, box: Box) {
  if (!element) return
  element.style.transform = `translate(${box.x}px, ${box.y}px)`
  element.style.width = `${box.w}px`
  element.style.height = `${box.h}px`
  element.style.borderRadius = `${box.r}px`
}

/** The same arc a targeting arrow draws, so the arrow that replaces this one is already in place. */
function arc(from: { x: number; y: number }, to: { x: number; y: number }): string {
  const lift = Math.min(Math.hypot(to.x - from.x, to.y - from.y) * 0.2, 60)
  return `M ${from.x} ${from.y} Q ${(from.x + to.x) / 2} ${(from.y + to.y) / 2 - lift} ${to.x} ${to.y}`
}

/**
 * "Chosen at random", shown: the board dims around everything that could be picked, a highlight runs
 * over those targets, slows down, and lands on the one the game picked. The pick is already made
 * when this starts; the update with its consequences is held back until the landing.
 *
 * A click or any key goes straight to the landing.
 */
export function RandomPickAnimation() {
  const show = useGameStore((s) => s.randomPickShow)
  return show ? <RandomPickStage key={show.id} show={show} /> : null
}

function RandomPickStage({ show }: { show: RandomPickShow }) {
  const { picks, timings, phase, skip } = show
  const [index, setIndex] = useState(0)
  const [skipped, setSkipped] = useState(false)
  /** When the show began; skipping moves it into the past. */
  const began = useRef<number | null>(null)
  const last = timings[timings.length - 1]!
  const released = phase === 'released'

  useEffect(() => {
    began.current ??= performance.now()
    const elapsed = performance.now() - began.current
    const timers = timings.slice(index + 1, index + 2).map((next) =>
      setTimeout(() => setIndex(index + 1), Math.max(0, next.start - elapsed)))
    return () => timers.forEach(clearTimeout)
  }, [index, timings])

  useEffect(() => {
    if (released) return
    const toLanding = () => {
      const now = performance.now()
      if (began.current === null || now - began.current >= last.landsAt) return
      began.current = now - last.landsAt
      setIndex(picks.length - 1)
      setSkipped(true)
      skip()
    }
    // The board underneath is about to change, so a key meant for it (pass, confirm) must not reach
    // it. Typing in chat still works.
    const onKey = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLElement && e.target.closest('input, textarea, [contenteditable="true"]')) return
      if (e.metaKey || e.ctrlKey || e.altKey) return
      e.preventDefault()
      e.stopImmediatePropagation()
      toLanding()
    }
    window.addEventListener('keydown', onKey, true)
    window.addEventListener('pointerdown', toLanding, true)
    return () => {
      window.removeEventListener('keydown', onKey, true)
      window.removeEventListener('pointerdown', toLanding, true)
    }
  }, [released, last, picks.length, skip])

  const pick = picks[index]!
  if (isCardDraw(pick)) {
    return (
      <CardDrawView key={index} draw={pick} timing={timings[index]!} began={began} skipped={skipped} phase={phase} />
    )
  }
  return (
    <div className={styles.stage} data-phase={phase} data-testid="random-pick">
      <Sweep
        key={index}
        pick={pick}
        timing={timings[index]!}
        intro={index === 0 ? INTRO_MS : 0}
        began={began}
      />
    </div>
  )
}

function Sweep({ pick, timing, intro, began }: {
  pick: RandomPick
  timing: PickTiming
  intro: number
  began: React.RefObject<number | null>
}) {
  const [viewport, setViewport] = useState({ w: window.innerWidth, h: window.innerHeight })
  useEffect(() => {
    const onResize = () => setViewport({ w: window.innerWidth, h: window.innerHeight })
    window.addEventListener('resize', onResize)
    return () => window.removeEventListener('resize', onResize)
  }, [])

  // Read once per viewport, not per state: this is the board as it was before the pick, and it stays
  // put until the update is released.
  const scene = useMemo(() => {
    const gameState = selectGameState(useGameStore.getState())
    const anchor = (id: EntityId) => targetAnchorElement(id, gameState)
    // Several candidates can share one anchor: everything on a board that isn't on screen is its
    // controller's badge.
    const elements = [...new Set(pick.candidateIds.map(anchor).filter((el): el is Element => el !== null))]
    const chosenElement = anchor(pick.chosenId)
    const source = pick.sourceId ? anchor(pick.sourceId) : null
    return {
      boxes: elements.map(measure),
      chosen: Math.max(0, chosenElement ? elements.indexOf(chosenElement) : 0),
      source: source ? measure(source) : null,
    }
    // `viewport` isn't read, but a resize moves everything.
  }, [pick, viewport])

  // Planned once: a resize moves the targets, not the order they are visited in.
  const stopsRef = useRef<Stop[] | null>(null)
  stopsRef.current ??= planSweep(scene.boxes.map(center), scene.chosen, timing.sweepMs)
  const stops = stopsRef.current

  const dimRef = useRef<SVGSVGElement>(null)
  const holeRefs = useRef<(SVGRectElement | null)[]>([])
  const heatRefs = useRef<(HTMLDivElement | null)[]>([])
  const frameRef = useRef<HTMLDivElement>(null)
  const pathRefs = useRef<(SVGPathElement | null)[]>([])
  const [landed, setLanded] = useState(false)

  useLayoutEffect(() => {
    const { boxes, chosen, source } = scene
    let frame = 0
    const draw = () => {
      const now = performance.now() - (began.current ?? performance.now()) - timing.start
      const landsAt = timing.landsAt - timing.start
      const sweep = Math.min(now - intro, timing.sweepMs)
      const isLanded = now >= landsAt

      let current = 0
      while (current + 1 < stops.length && stops[current + 1]!.at <= sweep) current++
      const stop = stops[current]!
      const from = boxes[stops[Math.max(0, current - 1)]!.index]
      const to = boxes[stop.index]
      if (!from || !to) return

      // Glide to the stop, then rest on it until the next one is due.
      const gap = (stops[current + 1]?.at ?? stop.at + SETTLE_MS) - stop.at
      const travel = current === stops.length - 1 ? SETTLE_MS : Math.min(gap, 170)
      const t = isLanded || current === 0 ? 1 : easeInOut(clamp((sweep - stop.at) / travel, 0, 1))
      const box = mixBox(from, to, t)
      const sinceLanding = now - landsAt
      // On landing the frame closes in on the target.
      const gapNow = isLanded ? FRAME_GAP + 7 * (1 - easeOut(clamp(sinceLanding / 240, 0, 1))) : FRAME_GAP
      place(frameRef.current, grow(box, gapNow))
      const appear = intro > 0 ? clamp(now / intro, 0, 1) : 1
      if (frameRef.current) frameRef.current.style.opacity = `${appear}`

      const dim = dimRef.current
      if (dim) dim.style.opacity = `${appear}`

      // Every target the highlight passes keeps a little of its light.
      const fadeOthers = isLanded ? 1 - easeOut(clamp(sinceLanding / 300, 0, 1)) : 1
      boxes.forEach((_, i) => {
        let heat = 0
        for (let s = current; s >= 0 && s > current - boxes.length; s--) {
          if (stops[s]!.index !== i) continue
          const leftAt = s === current ? sweep : stops[s + 1]!.at
          heat = s === current ? t : Math.exp(-(sweep - leftAt) / TRAIL_MS)
          break
        }
        const el = heatRefs.current[i]
        if (el) el.style.opacity = `${i === chosen && isLanded ? 1 : heat * fadeOthers}`
        const hole = holeRefs.current[i]
        if (hole) hole.style.opacity = `${i === chosen ? 1 : mix(0.3, 1, fadeOthers)}`
      })

      if (source) {
        const d = arc(center(source), center(box))
        const strength = appear * (isLanded ? mix(0.55, 1, clamp(sinceLanding / 200, 0, 1)) : 0.55)
        pathRefs.current.forEach((path) => {
          path?.setAttribute('d', d)
          if (path) path.style.opacity = `${strength}`
        })
      }

      if (isLanded) setLanded(true)
      // The landing is over: CSS takes it from here.
      if (sinceLanding < 400) frame = requestAnimationFrame(draw)
    }
    draw()
    return () => cancelAnimationFrame(frame)
  }, [scene, stops, timing, intro, began])

  const { boxes, chosen, source } = scene
  const target = boxes[chosen]
  if (!target) return null
  const framed = grow(target, FRAME_GAP)
  // On the side away from the middle of the table, where the life totals and the turn bar are. A card
  // too close to the edge for that gets its caption on the other side.
  const roomAbove = target.y - 16 - CAPTION_HEIGHT > 0
  const roomBelow = target.y + target.h + 16 + CAPTION_HEIGHT < viewport.h
  const below = center(target).y > viewport.h / 2 ? roomBelow : !roomAbove
  const maskId = `random-pick-${pick.chosenId}`

  return (
    <>
      <svg ref={dimRef} className={styles.layer} width={viewport.w} height={viewport.h} aria-hidden>
        <mask id={maskId} maskUnits="userSpaceOnUse" x={0} y={0} width={viewport.w} height={viewport.h}>
          <rect width={viewport.w} height={viewport.h} fill="#fff" />
          {source && <Hole box={source} />}
          {boxes.map((box, i) => (
            <Hole key={i} box={box} ref={(el) => { holeRefs.current[i] = el }} />
          ))}
        </mask>
        <rect className={styles.dim} width={viewport.w} height={viewport.h} mask={`url(#${maskId})`} data-landed={landed} />
      </svg>

      {boxes.map((box, i) => (
        <div
          key={i}
          ref={(el) => { heatRefs.current[i] = el }}
          className={styles.heat}
          style={{ transform: `translate(${box.x}px, ${box.y}px)`, width: box.w, height: box.h, borderRadius: box.r, opacity: 0 }}
        />
      ))}

      {source && (
        <svg className={styles.layer} width={viewport.w} height={viewport.h} aria-hidden>
          <path ref={(el) => { pathRefs.current[0] = el }} className={styles.beamGlow} />
          <path ref={(el) => { pathRefs.current[1] = el }} className={styles.beam} />
        </svg>
      )}

      <div ref={frameRef} className={styles.frame} data-landed={landed} />

      {landed && (
        <>
          <div
            className={styles.pulse}
            style={{ left: framed.x, top: framed.y, width: framed.w, height: framed.h, borderRadius: framed.r }}
          />
          <div
            className={styles.shine}
            style={{ left: target.x, top: target.y, width: target.w, height: target.h, borderRadius: target.r }}
          />
          <div
            className={styles.caption}
            role="status"
            style={{
              width: CAPTION_WIDTH,
              left: clamp(center(target).x - CAPTION_WIDTH / 2, 8, viewport.w - CAPTION_WIDTH - 8),
              ...(below ? { top: target.y + target.h + 16 } : { bottom: viewport.h - target.y + 16 }),
            }}
          >
            <div className={styles.captionPlate}>
              <span className={styles.captionSource}>{pick.sourceName}</span>
              <span className={styles.captionName}>{pick.chosenName}</span>
            </div>
          </div>
        </>
      )}
    </>
  )
}

function Hole({ box, ref }: { box: Box; ref?: React.Ref<SVGRectElement> }) {
  return <rect ref={ref} className={styles.hole} x={box.x} y={box.y} width={box.w} height={box.h} rx={box.r} fill="#000" />
}
