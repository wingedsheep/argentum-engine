import { expect, it } from 'vitest'
import type { ClientEvent, ClientGameState } from '@/types'
import { poisoned, veins, woundAt } from './deathtouch'

const hit = (sourceId: string | null, targetId: string, over: object = {}) =>
  ({ type: 'damageDealt', sourceId, targetId, amount: 1, deathtouch: true, isCombatDamage: true, targetIsPlayer: targetId === 'bob', ...over }) as unknown as ClientEvent
const board = { cards: { wurm: { cardTypes: ['CREATURE'] }, garruk: { cardTypes: ['PLANESWALKER'] } } } as unknown as ClientGameState

it('marks a creature dealt deathtouch damage, in combat or not', () => {
  expect([...poisoned([hit('rat', 'wurm')], board)]).toEqual([['wurm', 'rat']])
  expect([...poisoned([hit('rat', 'wurm', { isCombatDamage: false })], board)]).toEqual([['wurm', 'rat']])
})

it('marks no player, planeswalker, or creature hit by something else', () => {
  expect(poisoned([hit('rat', 'bob'), hit('rat', 'garruk'), hit('bear', 'wurm', { deathtouch: false }), hit('rat', 'wurm', { amount: 0 })], board).size).toBe(0)
})

it('opens the wound on the side the blow came from', () => {
  expect(woundAt(100, 140, { x: 0, y: 500 })).toEqual({ x: 50, y: 140 })
  expect(woundAt(100, 140, { x: -300, y: 0 })).toEqual({ x: 0, y: 70 })
  expect(woundAt(100, 140, null)).toEqual({ x: 50, y: 70 })
})

it('grows the same veins in the same card every time', () => {
  const grown = veins(100, 140, { x: 50, y: 140 }, 'wurm')
  expect(grown).toEqual(veins(100, 140, { x: 50, y: 140 }, 'wurm'))
  expect(grown).not.toEqual(veins(100, 140, { x: 50, y: 140 }, 'bear'))
  expect(grown.length).toBeGreaterThan(5)
  expect(grown.every((v) => v.begin >= 0 && v.end <= 1 && v.begin < v.end)).toBe(true)
})
