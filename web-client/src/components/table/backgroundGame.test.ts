import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { GameStore } from '@/store/slices/types'

const open = vi.fn()
vi.stubGlobal('window', Object.assign(new EventTarget(), { location: { host: 'localhost', search: '', pathname: '/' }, open }))
vi.stubGlobal('localStorage', { getItem: () => null, setItem: () => {}, removeItem: () => {} })
vi.stubGlobal('sessionStorage', localStorage)

const { useGameStore: store } = await import('@/store/gameStore')

/** A tab with game `g` behind its home screen, and [over] on top of that. */
function withGame(over: Partial<GameStore> = {}) {
  store.setState({
    sessionId: 'g',
    gameState: {} as GameStore['gameState'],
    activeGames: [{ gameSessionId: 'g', opponentNames: ['Bob'], lobbyId: null, deadline: null }],
    ...over,
  })
}
const lobby = (state: string) => ({ lobbyId: 'L', state }) as GameStore['lobbyState']

beforeEach(() => {
  store.setState(store.getInitialState(), true)
  open.mockClear()
})

describe('a game in the background', () => {
  it('keeps the draft that is going on in the same tab when its result is closed', () => {
    withGame({ lobbyState: lobby('DRAFTING') })
    store.getState().returnToMenu()
    expect(store.getState().sessionId).toBeNull()
    expect(store.getState().lobbyState?.lobbyId).toBe('L')
  })

  it('outlives a tournament it has nothing to do with, but not its own', () => {
    withGame({ lobbyState: lobby('TOURNAMENT_ACTIVE') })
    store.getState().leaveTournament()
    expect(store.getState()).toMatchObject({ sessionId: 'g', lobbyState: null })

    withGame({
      lobbyState: lobby('TOURNAMENT_ACTIVE'),
      activeGames: [{ gameSessionId: 'g', opponentNames: ['Bob'], lobbyId: 'L', deadline: null }],
    })
    store.getState().leaveTournament()
    expect(store.getState()).toMatchObject({ sessionId: null, gameState: null })
  })

  it('stays until another game really opens, and a watched one gets its own tab', () => {
    withGame()
    store.getState().openTable('other')
    expect(store.getState()).toMatchObject({ sessionId: 'g', tableStatus: { gameId: 'other', state: 'opening' } })

    store.getState().spectateGame('watched')
    expect(open).toHaveBeenCalledWith('/?spectate=watched', '_blank', 'noopener')
  })
})
