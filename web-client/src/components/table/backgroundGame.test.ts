import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { GameStore } from '@/store/slices/types'

const open = vi.fn()
vi.stubGlobal('window', Object.assign(new EventTarget(), { location: { host: 'localhost', search: '', pathname: '/' }, open }))
const stored = new Map<string, string>()
vi.stubGlobal('localStorage', {
  getItem: (k: string) => stored.get(k) ?? null,
  setItem: (k: string, v: string) => void stored.set(k, v),
  removeItem: (k: string) => void stored.delete(k),
})
vi.stubGlobal('sessionStorage', localStorage)

const sockets: TestSocket[] = []
class TestSocket {
  static OPEN = 1
  readyState = 0
  onopen?: () => void
  onmessage?: (event: { data: string }) => void
  constructor() { sockets.push(this) }
  send() {}
  close() {}
  open() { this.readyState = TestSocket.OPEN; this.onopen?.() }
  receive(message: object) { this.onmessage?.({ data: JSON.stringify(message) }) }
}
vi.stubGlobal('WebSocket', TestSocket)

const { useGameStore: store } = await import('@/store/gameStore')
vi.stubGlobal('document', Object.assign(new EventTarget(), { visibilityState: 'visible' }))

function connect(options?: { spectator: boolean }) {
  store.getState().connect('Alice', options)
  const socket = sockets.at(-1)!
  socket.open()
  return socket
}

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
  store.getState().disconnect()
  stored.clear()
  window.location.pathname = '/'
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

  it('is asked for again after a dropped connection left it behind', () => {
    window.location.pathname = '/table/finished'
    withGame({ tableStatus: { gameId: 'finished', state: 'unavailable' } })
    connect()
    expect(store.getState()).toMatchObject({ sessionId: null, tableStatus: { gameId: 'finished', state: 'opening' } })
  })

  it('isn’t lost to a tab that only watches: that one keeps its player to itself', () => {
    stored.set('argentum-token', 'alice')
    connect({ spectator: true }).receive({ type: 'connected', playerId: 's', token: 'spectator' })
    expect(store.getState().playerId).toBe('s')
    expect(stored.get('argentum-token')).toBe('alice')
  })

  it('makes way for a match that was found during it and opens in a lobby', () => {
    const socket = connect()
    withGame({ lobbyState: { lobbyId: 'L', state: 'DECK_BUILDING' } as never })
    socket.receive({ type: 'matchmakingStatus', searching: false, matched: true })
    expect(store.getState().sessionId).toBeNull()
    expect(store.getState().lobbyState?.lobbyId).toBe('L')
  })

  it('stays when it is the match that was found', () => {
    const socket = connect()
    socket.receive({ type: 'gameCreated', sessionId: 'found' })
    socket.receive({ type: 'gameStarted', players: [] })
    socket.receive({ type: 'mulliganDecision', hand: [], mulliganCount: 0, cardsToPutOnBottom: 0, cards: {}, isOnThePlay: true })
    socket.receive({ type: 'matchmakingStatus', searching: false, matched: true })
    expect(store.getState().sessionId).toBe('found')
    expect(store.getState().mulliganState).not.toBeNull()
  })
})
