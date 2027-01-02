import { beforeEach, expect, it, vi } from 'vitest'
import type { ClientEvent, ClientGameState } from '@/types'
import type { GameStore } from '../types'
import type { GetState, SetState } from './types'

let off = false
vi.mock('@/store/preferencesStore', async (original) => ({
  ...(await original<typeof import('@/store/preferencesStore')>()),
  animationsOff: () => off,
}))
const { showWatchedState } = await import('./watchedState')
const { CLEARED_ANIMATIONS } = await import('./gameAnimations')

const board = (turnNumber: number) => ({ zones: [], cards: {}, players: [], turnNumber }) as unknown as ClientGameState
const life = { type: 'lifeChanged', playerId: 'bob', change: -3 } as unknown as ClientEvent
const coin = { type: 'coinFlipped', playerId: 'alice', heads: true, won: true, sourceName: 'Coin' } as unknown as ClientEvent
let store: GameStore

const show = (events: ClientEvent[], next: ClientGameState) =>
  showWatchedState(
    events, next, () => ({ spectatingState: { player1Id: 'alice', gameState: next } }) as unknown as Partial<GameStore>,
    ((next: (s: GameStore) => Partial<GameStore>) => { Object.assign(store, next(store)) }) as unknown as SetState,
    (() => store) as GetState,
  )

beforeEach(() => {
  off = false
  store = { ...CLEARED_ANIMATIONS, clashInfo: null, spectatorBottomSeatId: null, playerId: 'watcher', spectatingState: null } as unknown as GameStore
})

it('animates what happened since the state before, and nothing for the first one', () => {
  show([life], board(1))
  expect(store.damageAnimations).toEqual([])
  show([life, coin], board(2))
  expect(store.damageAnimations).toMatchObject([{ targetId: 'bob', amount: 3, isLifeGain: false }])
  expect(store.coinFlips[0]?.coins).toMatchObject([{ isYours: true, watching: true }])
  expect(store.spectatingState?.gameState?.turnNumber).toBe(2)
})

it('only shows the state when animations are off', () => {
  show([], board(1))
  off = true
  show([life, coin], board(2))
  expect(store.coinFlips).toEqual([])
  expect(store.damageAnimations).toEqual([])
  expect(store.spectatingState?.gameState?.turnNumber).toBe(2)
})
