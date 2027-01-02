import type { ClientEvent, ClientGameState, EntityId } from '@/types'
import { ZoneType } from '@/types'

/** Where a card that left the board or the stack ended up, as far as the viewer can see. */
export type MoveDestination = 'battlefield' | 'graveyard' | 'exile' | 'hand' | 'library' | 'command' | 'nowhere'

export interface ZoneMove {
  readonly cardId: EntityId
  readonly from: 'battlefield' | 'stack'
  readonly to: MoveDestination
  /** Whose pile or hand the card lands in. */
  readonly ownerId: EntityId
  /** A spell that was countered, or had no legal target left, rather than resolving. */
  readonly countered: boolean
}

const PILES: Partial<Record<string, MoveDestination>> = {
  [ZoneType.BATTLEFIELD]: 'battlefield',
  [ZoneType.GRAVEYARD]: 'graveyard',
  [ZoneType.EXILE]: 'exile',
  [ZoneType.HAND]: 'hand',
  [ZoneType.LIBRARY]: 'library',
  [ZoneType.COMMAND]: 'command',
}

/** The pile a card is in now, as far as the viewer can see. */
export function whereIs(state: ClientGameState, cardId: EntityId): MoveDestination {
  const zone = state.zones.find((z) => z.cardIds.includes(cardId))
  return (zone && PILES[zone.zoneId.zoneType]) ?? 'nowhere'
}

const idsIn = (state: ClientGameState, zone: ZoneType): EntityId[] =>
  state.zones.filter((z) => z.zoneId.zoneType === zone).flatMap((z) => z.cardIds)

/** The whole table became another game's, so nothing on it moved. */
export const gameSwapped = (events: readonly ClientEvent[]): boolean =>
  events.some((e) => e.type === 'subgameStarted' || e.type === 'subgameEnded' || e.type === 'gameRestarted')

/**
 * The cards that left the battlefield or the stack between two states, and where each one went.
 *
 * The events decide *whether* a card moved: an undo, or a board swapped for another game, also
 * makes cards disappear, and those must not look like a board wipe. The new state decides *where*,
 * because a card can pass through one zone on its way to another (a commander dying to the command
 * zone), with the last event as the fallback for a zone whose contents the viewer can't see.
 */
export function planZoneMoves(
  events: readonly ClientEvent[],
  previous: ClientGameState | null,
  next: ClientGameState,
): ZoneMove[] {
  if (!previous) return []
  if (gameSwapped(events)) return []

  const leftFor = new Map<EntityId, MoveDestination>()
  const resolved = new Set<EntityId>()
  const countered = new Set<EntityId>()
  for (const e of events) {
    if (e.type === 'permanentLeft' && e.cardId) leftFor.set(e.cardId, e.destination)
    else if (e.type === 'spellResolved') resolved.add(e.spellId)
    else if (e.type === 'spellCountered') countered.add(e.spellId)
  }
  if (leftFor.size === 0 && resolved.size === 0 && countered.size === 0) return []

  const nowIn = new Map<EntityId, MoveDestination>()
  for (const zone of next.zones) {
    const pile = PILES[zone.zoneId.zoneType]
    if (pile) for (const id of zone.cardIds) nowIn.set(id, pile)
  }
  const stillOnStack = new Set(idsIn(next, ZoneType.STACK))

  const moves: ZoneMove[] = []
  const add = (cardId: EntityId, from: ZoneMove['from']) => {
    const card = previous.cards[cardId]
    if (!card) return
    moves.push({
      cardId,
      from,
      // A token or a copy of a spell has no card to put anywhere: it ceases to exist.
      to: nowIn.get(cardId) ?? (card.isToken ? 'nowhere' : leftFor.get(cardId) ?? 'nowhere'),
      ownerId: card.ownerId,
      countered: from === 'stack' && countered.has(cardId),
    })
  }

  for (const id of idsIn(previous, ZoneType.BATTLEFIELD)) {
    if (nowIn.get(id) !== 'battlefield' && leftFor.has(id)) add(id, 'battlefield')
  }
  for (const id of idsIn(previous, ZoneType.STACK)) {
    if (!stillOnStack.has(id) && (resolved.has(id) || countered.has(id) || leftFor.has(id))) add(id, 'stack')
  }
  return moves
}

/**
 * The new permanents that get an entrance: everybody's but [player]'s own. Players know what they
 * put into play themselves, so that is simply there. Pass null for someone watching.
 */
export function entrances(previous: ClientGameState | null, next: ClientGameState, player: EntityId | null): ReadonlySet<EntityId> {
  if (!previous) return new Set()
  const before = new Set(idsIn(previous, ZoneType.BATTLEFIELD))
  return new Set(idsIn(next, ZoneType.BATTLEFIELD).filter((id) => !before.has(id) && (player === null || next.cards[id]?.controllerId !== player)))
}

/**
 * Whether a permanent entered, left, or moved between the creatures and the rest because it became
 * or stopped being a creature: the updates after which the rest of the board shifts.
 */
export function battlefieldChanged(previous: ClientGameState | null, next: ClientGameState): boolean {
  if (!previous) return false
  const before = new Set(idsIn(previous, ZoneType.BATTLEFIELD))
  const after = idsIn(next, ZoneType.BATTLEFIELD)
  const isCreature = (state: ClientGameState, id: EntityId) => state.cards[id]?.cardTypes?.includes('CREATURE') === true
  return after.length !== before.size || after.some((id) => !before.has(id) || isCreature(previous, id) !== isCreature(next, id))
}
