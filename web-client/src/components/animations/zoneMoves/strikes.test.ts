import { expect, it } from 'vitest'
import type { ClientEvent } from '@/types'
import { combatHits, reach } from './strikes'

const hit = (sourceId: string | null, targetId: string, amount: number, isCombatDamage = true) =>
  ({ type: 'damageDealt', sourceId, targetId, amount, isCombatDamage }) as unknown as ClientEvent

it('has every creature that deals combat damage strike once, at whatever it hits hardest', () => {
  const hits = combatHits([hit('angel', 'bob', 4), hit('wurm', 'bear', 2), hit('wurm', 'bob', 4), hit('bear', 'wurm', 2)])
  expect([...hits].map(([who, { targetId }]) => `${who} > ${targetId}`)).toEqual(['angel > bob', 'wurm > bob', 'bear > wurm'])
})

it('leaves a burn spell, and damage that was prevented, where they are', () => {
  expect(combatHits([hit('bolt', 'bob', 3, false), hit(null, 'bob', 1), hit('angel', 'bob', 0)]).size).toBe(0)
})

it('leans a small step towards the target, however far away it is', () => {
  expect(reach({ x: 0, y: 0 }, { x: 0, y: -900 }, 100).y).toBeCloseTo(-14)
  expect(reach({ x: 0, y: 0 }, { x: 300, y: 0 }, 400)).toEqual({ x: 18, y: 0 })
  expect(reach({ x: 5, y: 5 }, { x: 5, y: 5 }, 100)).toEqual({ x: 0, y: 0 })
})
