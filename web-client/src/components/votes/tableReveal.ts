import type { ClientEvent, EntityId } from '@/types'

/** Something the table finds out at one moment: what was chosen in secret, or what the game drew. */
export type TableReveal = { readonly id: string; readonly sourceName: string | null } & (
  | { readonly kind: 'secret'; readonly choices: readonly { readonly playerId: EntityId; readonly answer: string | null; readonly entityId: EntityId | null }[] }
  | { readonly kind: 'drawn'; readonly options: readonly string[]; readonly chosen: string }
)

let count = 0

/** The last such moment in [events]. */
export function tableRevealOf(events: readonly ClientEvent[]): TableReveal | null {
  let reveal: TableReveal | null = null
  for (const e of events) {
    if (e.type === 'secretChoicesRevealed') {
      reveal = { id: `secret-${++count}`, kind: 'secret', sourceName: e.sourceName, choices: e.choices.map((c) => ({ ...c, entityId: c.entityId ?? null })) }
    } else if (e.type === 'optionDrawnAtRandom') {
      reveal = { id: `drawn-${++count}`, kind: 'drawn', sourceName: e.sourceName, options: e.options, chosen: e.chosen }
    }
  }
  return reveal
}

/** Secret choices stay face down for a breath, so that everybody is looking when they turn. */
const SECRET_MS = 520
/** When they have turned far enough to be read. */
export const SECRET_OUT_MS = SECRET_MS + 300

/** How long the table waits for the answer, in ms from the start of [reveal]. */
export function knownAfter(reveal: TableReveal): number {
  if (reveal.kind === 'secret') return SECRET_MS
  return drawSteps(reveal.options.length, reveal.options.indexOf(reveal.chosen)).at(-1)?.at ?? 0
}

/** When the light of a draw moves on, in ms from its start: quick at first, then slower until it stops on [chosen]. */
export function drawSteps(optionCount: number, chosen: number): { at: number; index: number }[] {
  const rounds = Math.max(1, Math.ceil(7 / optionCount))
  const hops = rounds * optionCount + chosen
  const steps: { at: number; index: number }[] = []
  let at = 0
  for (let i = 0; i <= hops; i++) {
    steps.push({ at: Math.round(at), index: i % optionCount })
    at += 50 + 190 * ((i + 1) / (hops + 1)) ** 3
  }
  return steps
}
