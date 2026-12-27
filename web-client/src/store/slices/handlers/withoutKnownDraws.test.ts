import { describe, it, expect } from 'vitest'
import { withoutKnownDraws } from './gameplayHandlers'
import type { ClientGameState } from '@/types'
import { entityId } from '@/types'

/** Drawing a card everyone could already see on the library must not open the reveal overlay. */

const [alice, bob] = [entityId('p1'), entityId('p2')]

function topOnShow(name: string): ClientGameState {
  return {
    zones: [{ zoneId: { zoneType: 'Library', ownerId: alice }, cardIds: [entityId('top')], size: 4, positions: [0] }],
    cards: { top: { name } },
  } as unknown as ClientGameState
}

const draw = (name: string, player = alice) => ({
  revealingPlayerId: player, cardNames: [name], fromZone: 'Library', toZone: 'Hand',
})

describe('withoutKnownDraws', () => {
  it('drops the card that was on show and keeps the ones turned over after it', () => {
    const [first, second] = [draw('Skyreach Manta'), draw('Trinket Mage')]
    expect(withoutKnownDraws([first, second], topOnShow('Skyreach Manta'))).toEqual([second])
  })

  it('drops only one of two copies', () => {
    expect(withoutKnownDraws([draw('Swamp'), draw('Swamp')], topOnShow('Swamp'))).toHaveLength(1)
  })

  it('keeps a draw that nobody saw coming, and every other kind of reveal', () => {
    const other = { ...draw('Swamp'), fromZone: null, toZone: null }
    expect(withoutKnownDraws([draw('Swamp', bob), other], topOnShow('Swamp'))).toHaveLength(2)
    expect(withoutKnownDraws([draw('Swamp')], topOnShow('Forest'))).toHaveLength(1)
    expect(withoutKnownDraws([draw('Swamp')], null)).toHaveLength(1)
  })
})
