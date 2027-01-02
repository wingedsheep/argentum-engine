import { expect, it } from 'vitest'
import type { ClientGameState } from '@/types'
import { changedCounters } from './counterPops'

const board = (cards: Record<string, Record<string, number>>, poison = 0) => ({
  cards: Object.fromEntries(Object.entries(cards).map(([id, counters]) => [id, { counters }])),
  zones: [{ zoneId: { zoneType: 'Battlefield' }, cardIds: Object.keys(cards) }],
  players: [{ playerId: 'ann', poisonCounters: poison }],
}) as unknown as ClientGameState

it('tells which counters went up or down, on permanents and players', () => {
  const before = board({ bear: { PLUS_ONE_PLUS_ONE: 1 }, walker: { LOYALTY: 4 }, still: { CHARGE: 2 } })
  const after = board({ bear: { PLUS_ONE_PLUS_ONE: 2, STUN: 1 }, walker: { LOYALTY: 3 }, still: { CHARGE: 2 } }, 1)
  expect(changedCounters(before, after).map((p) => [p.holder, p.kind, p.gained])).toEqual([
    ['bear', 'PLUS_ONE_PLUS_ONE', true], ['bear', 'STUN', true], ['walker', 'LOYALTY', false], ['ann', 'poison', true],
  ])
})

it('stays quiet about what enters with counters', () => {
  expect(changedCounters(board({}), board({ hydra: { PLUS_ONE_PLUS_ONE: 5 } }))).toEqual([])
})
