import type { ClashEndedEvent, ClashRevealedEvent, ClientEvent, EntityId, PendingDecision, SelectCardsDecision } from '@/types'

/** One clashing player's half of the face-off. */
export interface ClashSideInfo {
  readonly playerId: EntityId
  /** Null when this player's library was empty, so they revealed nothing. */
  readonly cardId: EntityId | null
  readonly cardName: string | null
  readonly imageUri: string | null
  readonly manaValue: number | null
  /** Where the card went; null until the clash ends. */
  readonly placement: 'top' | 'bottom' | null
}

/** The clash on screen (CR 701.30), from the reveal until the player closes it. */
export interface ClashInfo {
  /** Changes with every clash, so a repeated one (Recross the Paths) replays its entrance. */
  readonly id: string
  readonly sourceName: string
  readonly sides: readonly [ClashSideInfo, ClashSideInfo]
  /** As scored by the server; null on a tie. */
  readonly winnerId: EntityId | null
  readonly revealedAt: number
  readonly ended: boolean
}

/**
 * The clash to show after [events]: a reveal opens a new one, and each player's `clashEnded` fills
 * in where their card went. Returns [current] itself when the events say nothing about a clash.
 *
 * Any other question for this player ends the showing for good: merely hiding the clash behind it
 * would pop a stale clash back up once they answered.
 */
export function nextClash(
  current: ClashInfo | null,
  events: readonly ClientEvent[],
  decision: PendingDecision | null,
  now: number
): ClashInfo | null {
  let clash = current
  for (const event of events) {
    if (event.type === 'clashRevealed') {
      const [first, second] = event.sides
      clash = {
        id: `${first.cardId ?? first.playerId}-${second.cardId ?? second.playerId}-${now}`,
        sourceName: event.sourceName,
        sides: [openSide(first), openSide(second)],
        winnerId: event.winnerId,
        revealedAt: now,
        ended: false,
      }
    } else if (event.type === 'clashEnded' && clash) {
      const place = (side: ClashSideInfo): ClashSideInfo =>
        side.playerId === event.playerId && side.cardId ? { ...side, placement: placementOf(event) } : side
      clash = { ...clash, sides: [place(clash.sides[0]), place(clash.sides[1])], ended: true }
    }
  }
  return decision && !clashDecision(clash, decision) ? null : clash
}

const openSide = (side: ClashRevealedEvent['sides'][number]): ClashSideInfo => ({
  playerId: side.playerId,
  cardId: side.cardId,
  cardName: side.cardName,
  imageUri: side.imageUri,
  manaValue: side.manaValue,
  placement: null,
})

const placementOf = (event: ClashEndedEvent): 'top' | 'bottom' => (event.putOnBottom ? 'bottom' : 'top')

/** The pending "top or bottom?" question of this clash, which the clash screen asks itself. */
export function clashDecision(clash: ClashInfo | null, decision: PendingDecision | null): SelectCardsDecision | null {
  if (!clash || clash.ended || decision?.type !== 'SelectCardsDecision') return null
  const asked = clash.sides.some(
    (side) => side.playerId === decision.playerId && decision.options.length === 1 && decision.options[0] === side.cardId
  )
  return asked ? decision : null
}
