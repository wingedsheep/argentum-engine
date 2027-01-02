import { expect, it } from 'vitest'
import type { ClientEvent, ClientGameState } from '@/types'
import { nextStationLevel } from '@/utils/stationLevel'
import { planPowerUps, rimPaths } from './powerUps'

const board = (cards: Record<string, object>) => ({
  cards: Object.fromEntries(Object.entries(cards).map(([id, card]) => [id, { id, cardTypes: ['ARTIFACT'], counters: {}, ...card }])),
  zones: [{ zoneId: { zoneType: 'Battlefield' }, cardIds: Object.keys(cards) }],
}) as unknown as ClientGameState
const events = (...list: object[]) => list as unknown as ClientEvent[]
const lent = (creatureId: string, power: number, use: string, permanentId = 'it') => ({ type: 'creatureLentPower', creatureId, permanentId, power, use })

it('fills the rim with each creature that crews, and all the way with the last', () => {
  const car = { power: 3, toughness: 3, crewRequirement: 4 }
  const { efforts } = planPowerUps(events(lent('a', 1, 'CREW'), lent('b', 2, 'CREW'), lent('c', 3, 'CREW')), board({ it: car }), board({ it: car }))
  expect(efforts).toEqual([{ use: 'CREW', cardId: 'it', start: 0, from: [
    { cardId: 'a', power: 1, fill: 0.25 }, { cardId: 'b', power: 2, fill: 0.75 }, { cardId: 'c', power: 3, fill: 1 },
  ] }])
})

it('says that a crewed Vehicle is a creature now, unless it already was', () => {
  const crewed = events({ type: 'permanentCrewed', permanentId: 'it' })
  const parked = board({ it: { power: 3, toughness: 4 } })
  const driven = board({ it: { power: 3, toughness: 4, cardTypes: ['ARTIFACT', 'CREATURE'] } })
  expect(planPowerUps(crewed, parked, driven).awakenings[0]).toMatchObject({ title: 'Crewed', detail: '3/4 creature this turn', end: 1 })
  expect(planPowerUps(crewed, driven, driven).awakenings[0]).toMatchObject({ title: 'Crewed', detail: null })
})

it('counts charge towards the next station level and calls the level it reaches', () => {
  const ship = (CHARGE: number, creature = false) =>
    board({ it: { counters: { CHARGE }, stationLevels: [2, 12], power: 5, toughness: 6, cardTypes: creature ? ['ARTIFACT', 'CREATURE'] : ['ARTIFACT'] } })
  const added = events({ type: 'counterAdded', permanentId: 'it' })
  const charge = (from: number, to: number, creature = false) => planPowerUps(added, ship(from), ship(to, creature)).awakenings[0]
  expect(charge(3, 6)).toMatchObject({ start: 0.25, end: 0.5, title: '+3', detail: '6 of 12', milestone: false })
  expect(charge(0, 3)).toMatchObject({ end: 1, title: '2+ reached', detail: 'New abilities unlocked', milestone: true })
  expect(charge(10, 13, true)).toMatchObject({ end: 1, title: '12+ reached', detail: 'Now a 5/6 creature', milestone: true })
  expect(charge(12, 14, true)).toMatchObject({ start: 1, end: 1, title: '+2', detail: '14 charge', milestone: false })
})

it('leaves charge counters on anything else, and a permanent that is gone, alone', () => {
  const plain = (CHARGE: number) => board({ it: { counters: { CHARGE } } })
  expect(planPowerUps(events({ type: 'counterAdded', permanentId: 'it' }), plain(1), plain(2)).awakenings).toEqual([])
  expect(planPowerUps(events(lent('a', 2, 'CREW', 'gone'), { type: 'permanentCrewed', permanentId: 'gone' }), plain(1), plain(1)))
    .toEqual({ efforts: [], awakenings: [] })
})

it('knows the next station level', () => {
  expect([0, 2, 11, 12].map((charge) => nextStationLevel([2, 12], charge))).toEqual([2, 12, 12, null])
  expect(nextStationLevel(undefined, 4)).toBeNull()
})

it('draws a girth from below and every other rim all the way round', () => {
  expect(rimPaths(100, 140, true)).toHaveLength(2)
  expect(rimPaths(100, 140, false)).toHaveLength(1)
})
