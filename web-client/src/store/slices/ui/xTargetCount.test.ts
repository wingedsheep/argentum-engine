import { describe, it, expect } from 'vitest'
import { announcedX, describeWithX, reachableUnderX } from './xTargetCount'
import type { EntityId, GameAction } from '@/types'
import type { LegalActionTargetInfo } from '@/types/messages'

const id = (s: string): EntityId => s as unknown as EntityId

// Suffer the Past: "Exile X target cards from target player's graveyard".
const requirements: LegalActionTargetInfo[] = [
  { index: 0, description: 'target player', minTargets: 1, maxTargets: 1, validTargets: [id('me'), id('them')] },
  {
    index: 1, description: 'X target cards', minTargets: 0, maxTargets: 1,
    validTargets: [id('m1'), id('t1'), id('t2'), id('t3')],
    validTargetsByPrefix: { me: [id('m1')], them: [id('t1'), id('t2'), id('t3')] },
    xConstrainsCount: true, xConstrainsCountExactly: true,
  },
]

describe('reachableUnderX', () => {
  it('keeps only the players whose graveyard holds at least X cards', () => {
    expect(reachableUnderX([id('me'), id('them')], requirements, 0, [], 2)).toEqual([id('them')])
    expect(reachableUnderX([id('me'), id('them')], requirements, 0, [], 1)).toEqual([id('me'), id('them')])
  })

  it('keeps every choice for X = 0 or before X is announced', () => {
    expect(reachableUnderX([id('me'), id('them')], requirements, 0, [], 0)).toEqual([id('me'), id('them')])
    expect(reachableUnderX([id('me'), id('them')], requirements, 0, [], null)).toEqual([id('me'), id('them')])
  })

  it('ignores slots whose count is not exactly X', () => {
    const upTo = requirements.map((r) => ({ ...r, xConstrainsCountExactly: false }))
    expect(reachableUnderX([id('me'), id('them')], upTo, 0, [], 2)).toEqual([id('me'), id('them')])
  })
})

describe('announcedX / describeWithX', () => {
  it('reads the X announced by a pay-X-life cost for targeting and division', () => {
    const cast = {
      type: 'CastSpell', playerId: 'p1', cardId: 'c', additionalCostPayment: { payXLifeAmount: 4 },
    } as unknown as GameAction
    expect(announcedX(cast)).toBe(4)
  })


  it('reads the cast X and writes it into an X-sized prompt', () => {
    const cast = { type: 'CastSpell', playerId: 'p1', cardId: 'c', xValue: 2 } as unknown as GameAction
    expect(announcedX(cast)).toBe(2)
    expect(describeWithX('X target cards', true, 2)).toBe('2 target cards')
    expect(describeWithX('X target cards', false, 2)).toBe('X target cards')
  })
})
