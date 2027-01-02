import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import type { ServerMessage } from '@/types'
import type { GetState, SetState } from './types'

// The board: each known id is drawn as its own element.
let drawn: Record<string, object> = {}
vi.mock('@/utils/cardAnchor', () => ({ targetAnchorElement: (id: string) => drawn[id] ?? null }))
let off = false
vi.mock('@/store/preferencesStore', () => ({ animationsOff: () => off }))
vi.mock('@/store/selectors', () => ({ selectGameState: (s: { gameState: object }) => s.gameState }))
vi.stubGlobal('document', { hidden: false, documentElement: { dataset: {} } })
vi.stubGlobal('window', {})

const { createRandomPickGate } = await import('./randomPickGate')
const { LAND_MS, pickTimings } = await import('@/components/animations/randomPick/plan')

interface Show { phase: string; skip: () => void; picks: unknown[] }
let store: { sessionId: string | null; gameState: object; gameOverState: null; randomPickShow: Show | null }
let delivered: string[]
let receive: (message: ServerMessage) => void

const update = (name: string, ...chosen: string[]) => ({
  type: 'stateUpdate',
  name,
  events: chosen.map((chosenId) => ({
    type: 'randomTargetChosen', sourceId: 'pilot', sourceName: 'Pilot', candidateIds: ['a', 'b', 'c'], chosenId, chosenName: chosenId,
  })),
}) as unknown as ServerMessage
const other = (type: string) => ({ type, name: type }) as unknown as ServerMessage
const SHOW_MS = pickTimings(1, false)[0]!.end

beforeEach(() => {
  vi.useFakeTimers()
  drawn = { a: {}, b: {}, c: {} }
  store = { sessionId: 's', gameState: {}, gameOverState: null, randomPickShow: null }
  delivered = []
  off = false
  const set = (next: unknown) => Object.assign(store, typeof next === 'function' ? next(store) : next)
  receive = createRandomPickGate(
    (m) => delivered.push((m as unknown as { name: string }).name),
    set as unknown as SetState,
    (() => store) as unknown as GetState,
  )
})
afterEach(() => vi.useRealTimers())

it('holds the result, and the game behind it, until the highlight has landed', () => {
  receive(update('first'))
  receive(update('pick', 'b'))
  receive(update('after'))
  receive(other('gameOver'))
  receive(other('pong'))
  expect(delivered).toEqual(['first', 'pong'])
  vi.advanceTimersByTime(SHOW_MS - 1)
  expect(delivered).toEqual(['first', 'pong'])
  vi.advanceTimersByTime(1)
  expect(delivered).toEqual(['first', 'pong', 'pick', 'after', 'gameOver'])
  expect(store.randomPickShow?.phase).toBe('released')
  vi.runAllTimers()
  expect(store.randomPickShow).toBeNull()
})

it('plays a second pick that arrived during the first before applying it', () => {
  receive(update('one', 'a'))
  receive(update('two', 'b'))
  receive(update('three'))
  vi.advanceTimersByTime(SHOW_MS)
  expect(delivered).toEqual(['one'])
  expect(store.randomPickShow?.phase).toBe('picking')
  vi.advanceTimersByTime(SHOW_MS)
  expect(delivered).toEqual(['one', 'two', 'three'])
})

it('lands early when skipped', () => {
  receive(update('pick', 'a'))
  store.randomPickShow!.skip()
  vi.advanceTimersByTime(LAND_MS)
  expect(delivered).toEqual(['pick'])
})

it('catches up at once when another game takes the screen', () => {
  receive(update('pick', 'a'))
  receive(update('after'))
  receive(other('reconnected'))
  expect(delivered).toEqual(['pick', 'after', 'reconnected'])
  expect(store.randomPickShow).toBeNull()
})

it('shows nothing when there is nothing to run over', () => {
  const only = {}
  drawn = { a: only, b: only, c: only } // all behind one opponent's badge
  receive(update('badge', 'a'))
  drawn = { a: {}, b: {} } // the chosen one isn't drawn
  receive(update('unseen', 'c'))
  store.sessionId = null
  drawn = { a: {}, b: {}, c: {} }
  receive(update('left', 'a'))
  expect(delivered).toEqual(['badge', 'unseen', 'left'])
})

it('applies the result at once when animations are off', () => {
  off = true
  receive(update('pick', 'a'))
  expect(delivered).toEqual(['pick'])
  expect(store.randomPickShow).toBeNull()
})

it('shows a pick to a spectator, and not for a watched game while playing', () => {
  const watched = { ...update('pick', 'a'), type: 'spectatorStateUpdate' } as ServerMessage
  receive(watched)
  expect(delivered).toEqual(['pick'])
  store.sessionId = null
  receive(watched)
  expect(store.randomPickShow?.picks).toHaveLength(1)
  expect(delivered).toEqual(['pick'])
})
