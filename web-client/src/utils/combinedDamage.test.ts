import { describe, expect, it } from 'vitest'
import type { CombatResolutionDecision } from '@/types'
import { entityId } from '@/types'
import { combinedDamage } from './combinedDamage'

const wall = entityId('wall')
const board = (deathtouch: string[], undecided: string[] = []) =>
  ({
    attackers: ['one', 'other'].map((id) => ({ id: entityId(id), hasDeathtouch: deathtouch.includes(id), lethalDamage: 1 })),
    blockers: [{ id: wall, hasDeathtouch: false, lethalDamage: 3 }],
    edges: ['one', 'other'].map((id) => ({ id: `${id}->wall`, sourceId: entityId(id), targetId: wall })),
    undecidedSourceIds: undecided.map(entityId),
  }) as unknown as CombatResolutionDecision

describe('combinedDamage', () => {
  it('adds the sources up', () => {
    expect(combinedDamage(board([]), wall, { 'one->wall': 1, 'other->wall': 2 })).toEqual({
      sources: 2, amount: 3, lethalAt: 3, lethal: true,
    })
  })
  it('is lethal at any damage from a source with deathtouch, and only from it', () => {
    expect(combinedDamage(board(['other']), wall, { 'one->wall': 0, 'other->wall': 1 }).lethal).toBe(true)
    expect(combinedDamage(board(['other']), wall, { 'one->wall': 1, 'other->wall': 0 }).lethal).toBe(false)
  })
  it('leaves out what a later chooser has yet to divide', () => {
    expect(combinedDamage(board(['other'], ['other']), wall, { 'one->wall': 2, 'other->wall': 1 })).toEqual({
      sources: 1, amount: 2, lethalAt: 3, lethal: false,
    })
  })
})
