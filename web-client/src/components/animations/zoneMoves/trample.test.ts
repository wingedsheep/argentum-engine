import { expect, it } from 'vitest'
import type { ClientEvent, ClientGameState } from '@/types'
import { breaches, surgePath } from './trample'

const hit = (sourceId: string, targetId: string, amount: number, trample = true) =>
  ({ type: 'damageDealt', sourceId, targetId, amount, trample, isCombatDamage: true, targetIsPlayer: targetId === 'bob' }) as unknown as ClientEvent
const combat = (blockedBy: string[], attackingTarget: object = { type: 'Player', playerId: 'bob' }) =>
  ({ combat: { attackers: [{ creatureId: 'rhino', blockedBy, attackingTarget }] } }) as unknown as ClientGameState

it('goes through the blocker that was hit hardest to the player behind it', () => {
  const found = breaches([hit('rhino', 'bear', 2), hit('rhino', 'wall', 3), hit('rhino', 'bob', 1)], combat(['bear', 'wall']))
  expect(found).toEqual([{ attackerId: 'rhino', through: 'wall', targetId: 'bob', amount: 1 }])
})

it('goes through a blocker that took no damage, such as one with protection', () => {
  expect(breaches([hit('rhino', 'bob', 4)], combat(['knight']))[0]?.through).toBe('knight')
})

it('goes on to the planeswalker that was attacked', () => {
  const attacked = combat(['bear'], { type: 'Planeswalker', permanentId: 'garruk' })
  expect(breaches([hit('rhino', 'garruk', 2), hit('rhino', 'bear', 2)], attacked)[0]).toMatchObject({ through: 'bear', targetId: 'garruk' })
})

it('leaves alone an attack nobody blocked, one that was soaked up, and one without trample', () => {
  expect(breaches([hit('rhino', 'bob', 4)], combat([]))).toEqual([])
  expect(breaches([hit('rhino', 'bear', 4)], combat(['bear']))).toEqual([])
  expect(breaches([hit('rhino', 'bear', 2, false), hit('rhino', 'bob', 2, false)], combat(['bear']))).toEqual([])
})

it('crosses the blocker the way the attacker was going, and stays on the screen', () => {
  const up = { heading: { x: 0, y: -1 }, blocker: { width: 70, height: 100 } }
  const screen = { width: 1000, height: 800 }
  expect(surgePath({ from: { x: 400, y: 400 }, ...up }, { x: 400, y: 600 }, screen)).toMatch(/^M 400.0 450.0 L 400.0 350.0 C 400.0 260.0 .* 400.0 600.0$/)
  expect(surgePath({ from: { x: 400, y: 90 }, ...up }, { x: 400, y: 300 }, screen)).toMatch(/^M 400.0 140.0 L 400.0 40.0 C 400.0 20.0 /)
})
