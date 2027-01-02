import { describe, expect, it } from 'vitest'
import type { ClientGameState } from '@/types'
import { entityId } from '@/types'
import { originOf } from './arrivals'

const state = (zones: Record<string, string[]>, hand = 7, library = 40, isToken = false): ClientGameState =>
  ({
    zones: Object.entries(zones).map(([zoneType, cardIds]) => ({ zoneId: { zoneType, ownerId: 'them' }, cardIds })),
    cards: { land: { id: 'land', ownerId: 'them', isToken } },
    players: [{ playerId: 'them', handSize: hand, librarySize: library }],
  }) as unknown as ClientGameState

const inPlay = { Battlefield: ['land'] }
const origin = (previous: ClientGameState, next: ClientGameState) => originOf(previous, next, entityId('land'))

describe('originOf', () => {
  it('tells a land played from a hidden hand from one fetched out of a library', () => {
    expect(origin(state({}), state(inPlay, 6))).toBe('hand')
    expect(origin(state({}), state(inPlay, 7, 39))).toBe('library')
  })

  it('finds a card that lay in the open in the zone it was in', () => {
    expect(origin(state({ Graveyard: ['land'] }), state(inPlay))).toBe('graveyard')
    expect(origin(state({ Exile: ['land'] }), state(inPlay))).toBe('exile')
  })

  it('has no place for a token, or for a card that cannot be told', () => {
    expect(origin(state({}), state(inPlay, 6, 40, true))).toBeNull()
    expect(origin(state({}), state(inPlay))).toBeNull()
  })

  it('leaves a spell to its flight from the stack', () => {
    expect(origin(state({ Stack: ['land'] }), state(inPlay, 6))).toBeNull()
  })
})
