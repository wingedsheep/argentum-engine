import { describe, expect, it } from 'vitest'
import { entityId, type ClientEvent } from '@/types'
import { coinFlipFrom } from '@/store/slices/handlers/coinFlip'
import type { FlippedCoin } from '@/store/gameStore.ts'
import { qRotate } from '../dice/diceMath'
import { describeFlip } from './coinCaption'
import { HALF_THICKNESS, flipCoin } from './coinThrow'

const me = entityId('me')
const bob = entityId('bob')
const nameOf = () => 'Bob'
const coin = (over: Partial<FlippedCoin> = {}): FlippedCoin => ({
  playerId: me, isYours: true, watching: false, heads: true, won: true, ignored: false, sourceName: 'Tavern Swindler', ...over,
})

describe('the throw', () => {
  const tosses = [true, false].flatMap((heads) =>
    [true, false].flatMap((far) => [0, 0.3, 0.6, 0.99].map((r) => ({ heads, far, r }))))

  it.each(tosses)('lands flat and upright on its side (heads $heads, far $far, random $r)', ({ heads, far, r }) => {
    const thrown = flipCoin(heads, far, () => r)
    const { position, rotation } = thrown.poseAt(thrown.duration)
    const side = heads ? 1 : -1
    expect(qRotate(rotation, [0, side, 0])[1]).toBeCloseTo(1, 6)
    // The top of the picture points away from the viewer.
    expect(qRotate(rotation, [0, 0, -side])[2]).toBeCloseTo(-1, 6)
    expect(position[0]).toBeCloseTo(0, 6)
    expect(position[1]).toBeCloseTo(HALF_THICKNESS, 6)
    expect(position[2]).toBeCloseTo(0, 6)
    // Already showing that side when the result is announced.
    expect(qRotate(thrown.poseAt(thrown.reads).rotation, [0, side, 0])[1]).toBeGreaterThan(0.95)
  })

  it.each(tosses)('never jumps or sinks into the table (heads $heads, far $far, random $r)', ({ heads, far, r }) => {
    const thrown = flipCoin(heads, far, () => r)
    let last = thrown.poseAt(0)
    for (let t = 0.001; t <= thrown.duration; t += 0.001) {
      const pose = thrown.poseAt(t)
      const axis = qRotate(pose.rotation, [0, 1, 0])
      const was = qRotate(last.rotation, [0, 1, 0])
      expect(Math.hypot(...axis.map((a, i) => a - was[i]!))).toBeLessThan(0.05)
      expect(Math.hypot(...pose.position.map((p, i) => p - last.position[i]!))).toBeLessThan(0.05)
      const reach = Math.hypot(axis[0], axis[2]) + Math.abs(axis[1]) * HALF_THICKNESS
      expect(pose.position[1]).toBeGreaterThan(reach - 1e-6)
      last = pose
    }
  })
})

describe('the caption', () => {
  it('tells a flip from the viewer\'s side', () => {
    expect(describeFlip([coin()], nameOf)).toEqual({
      results: 'You won', tone: 'good', line: 'You flipped a coin for Tavern Swindler', notes: [null],
    })
    const theirs = describeFlip([coin({ playerId: bob, isYours: false, heads: false, won: false })], nameOf)
    expect(theirs).toMatchObject({ results: 'Bob lost', tone: 'good', line: 'Bob flipped a coin for Tavern Swindler' })
  })

  it('names the side when nobody wins or loses', () => {
    expect(describeFlip([coin({ won: null, heads: false })], nameOf)).toMatchObject({ results: 'Tails', tone: null })
  })

  it('leaves ignored coins out of the result but labels them', () => {
    const { results, tone, notes } = describeFlip([coin(), coin({ heads: false, won: null, ignored: true })], nameOf)
    expect(results).toBe('You won')
    expect(tone).toBe('good')
    expect(notes).toEqual([null, { text: 'Ignored', tone: 'muted' }])
  })

  it('tallies a batch', () => {
    const lost = coin({ heads: false, won: false })
    expect(describeFlip([coin(), coin(), lost], nameOf)).toMatchObject({ results: '2 won, 1 lost', tone: null })
  })

  it('tells several players apart', () => {
    const { results, notes } = describeFlip([coin(), coin({ playerId: bob, isYours: false })], nameOf)
    expect(results).toBeNull()
    expect(notes.map((n) => n?.text)).toEqual(['You: Won', 'Bob: Won'])
  })
})

it('calls nobody "you" for someone watching, and a won flip good', () => {
  const near = describeFlip([coin({ watching: true })], () => 'Alice')
  expect(near).toMatchObject({ results: 'Alice won', tone: 'good', line: 'Alice flipped a coin for Tavern Swindler' })
  const far = describeFlip([coin({ playerId: bob, isYours: false, watching: true })], nameOf)
  expect(far).toMatchObject({ results: 'Bob won', tone: 'good' })
})

it('gathers the coins of one update into one flip', () => {
  const viewer = { seat: me, watching: false }
  const event = {
    type: 'coinFlipped', playerId: bob, heads: false, won: null, ignored: true,
    sourceId: entityId('s'), sourceName: 'Goblin Kaboomist', description: '',
  } as ClientEvent
  expect(coinFlipFrom([], viewer)).toBeNull()
  expect(coinFlipFrom([event, event], viewer)?.coins).toEqual(Array(2).fill({
    playerId: bob, isYours: false, watching: false, heads: false, won: null, ignored: true, sourceName: 'Goblin Kaboomist',
  }))
})
