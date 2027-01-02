import { describe, expect, it } from 'vitest'
import { entityId, type ClientEvent } from '@/types'
import { diceRollFrom } from '@/store/slices/handlers/diceRoll'
import type { RolledDie } from '@/store/gameStore.ts'
import { describeRoll } from './diceCaption'
import { qRotate, type Vec3 } from './diceMath'
import { buildMesh, engravings, shapeFor } from './diceShapes'
import { throwDice } from './diceThrow'

function seeded(seed: number) {
  let s = seed
  return () => {
    s = (s * 1664525 + 1013904223) >>> 0
    return s / 2 ** 32
  }
}

describe('dice', () => {
  it.each([[4, 4, 12], [6, 6, 24], [8, 8, 24], [10, 10, 10], [12, 12, 60], [20, 20, 60]])(
    'd%i has its solid\'s faces and rotations',
    (sides, faces, rotations) => {
      const shape = shapeFor(sides)
      expect(shape.faces).toHaveLength(faces)
      expect(shape.symmetries).toHaveLength(rotations)
      expect(new Set(shape.restings.map((r) => r.label)).size).toBe(sides)
      expect(buildMesh(shape).vertices.every(Number.isFinite)).toBe(true)
    },
  )

  it.each([4, 6, 8, 10, 12, 20])('d%i lands on the rolled number, upright, from either side', (sides) => {
    const shape = shapeFor(sides)
    for (const fromFar of [false, true])
      for (let slot = 1; slot <= sides; slot++) {
        const thrown = throwDice([{ shape, slot, fromFar, start: 0, x: 0, z: 0 }], seeded(slot))[0]!
        const { position, rotation } = thrown.poseAt(thrown.duration)
        const up = (v: Vec3) => qRotate(rotation, v)[1]
        const top = shape.restings.reduce((a, b) => (up(b.top) > up(a.top) ? b : a))
        expect(top.label).toBe(slot)
        expect(up(top.top)).toBeCloseTo(1, 4)
        expect(qRotate(rotation, top.away)[2]).toBeCloseTo(-1, 3)
        expect(position[0]).toBeCloseTo(0)
        // It starts on the thrower's side and doesn't jump into its resting place.
        expect(Math.sign(thrown.poseAt(0).position[2])).toBe(fromFar ? -1 : 1)
        const before = thrown.poseAt(thrown.duration - 1 / 120)
        expect(Math.hypot(...before.position.map((c, i) => c - position[i]!))).toBeLessThan(0.05)
      }
  })

  it('keeps dice thrown together out of each other', () => {
    const plans = Array.from({ length: 5 }, (_, i) => (
      { shape: shapeFor(20), slot: i + 1, fromFar: false, start: i * 0.06, x: (i - 2) * 2.4, z: 0 }
    ))
    const thrown = throwDice(plans, seeded(3))
    for (let t = 0.3; t < 2.6; t += 1 / 60)
      thrown.forEach((a, i) => thrown.slice(0, i).forEach((b, j) => {
        const p = a.poseAt(t - plans[i]!.start).position
        const q = b.poseAt(t - plans[j]!.start).position
        const gap = Math.hypot(p[0] + plans[i]!.x - q[0] - plans[j]!.x, p[1] - q[1], p[2] - q[2])
        expect(gap).toBeGreaterThan(1.6)
      }))
  })

  it('engraves the rolled number on dice nobody makes', () => {
    expect(engravings(3, 2)).toEqual([1, 2, 3, 1, 2, 3])
    expect(engravings(100, 73)).toContain(73)
    expect(engravings(7, 7)).toContain(7)
  })
})

describe('dice captions', () => {
  const die = (over: Partial<RolledDie>): RolledDie => ({
    playerId: entityId('me'), isYours: true, watching: false, sides: 20, natural: 14, result: 14, ignored: false, sourceName: 'Pixie Guide', ...over,
  })
  const name = () => 'Bob'

  it('leaves an ignored die out of the results and marks it', () => {
    const caption = describeRoll([die({ natural: 3, result: 3, ignored: true }), die({})], name)
    expect(caption).toEqual({ results: '14', line: 'You rolled 2d20 for Pixie Guide', notes: ['Ignored', null] })
  })

  it('shows what a modified roll counts as', () => {
    expect(describeRoll([die({ result: 11, isYours: false })], name)).toEqual({
      results: '11', line: 'Bob rolled a d20 for Pixie Guide', notes: ['Counts as 11'],
    })
  })

  it('names each roller when several players roll', () => {
    const caption = describeRoll([die({}), die({ playerId: entityId('bob'), isYours: false })], name)
    expect(caption).toEqual({ results: null, line: 'Players rolled dice for Pixie Guide', notes: ['You', 'Bob'] })
  })
})

describe('dice from a state update', () => {
  const rolled = (over: object) => ({
    type: 'dieRolled', playerId: 'me', sides: 20, result: 9, sourceId: null, sourceName: 'Pixie Guide', description: '', ...over,
  }) as ClientEvent

  it('throws every die of the update together, and nothing when none were rolled', () => {
    const viewer = { seat: entityId('me'), watching: false }
    const roll = diceRollFrom([rolled({ ignored: true }), rolled({ playerId: 'bob', natural: 12 })], viewer)
    expect(roll?.dice.map((d) => [d.isYours, d.natural, d.result, d.ignored])).toEqual([[true, 9, 9, true], [false, 12, 9, false]])
    expect(diceRollFrom([], viewer)).toBeNull()
  })
})
