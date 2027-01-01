import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { ServerMessage } from '@/types'

const memory = () => {
  const items = new Map<string, string>()
  return {
    getItem: (k: string) => items.get(k) ?? null,
    setItem: (k: string, v: string) => void items.set(k, v),
    removeItem: (k: string) => void items.delete(k),
    clear: () => items.clear(),
  }
}
const local = memory()
const tab = memory()
const location = { host: 'localhost', pathname: '/', search: '', href: '' }
const goTo = (path: string) => {
  const url = new URL(path, 'http://localhost')
  Object.assign(location, { pathname: url.pathname, search: url.search, href: url.href })
}
vi.stubGlobal('window', Object.assign(new EventTarget(), {
  location,
  history: { state: null, replaceState: (_s: unknown, _t: string, path: string) => goTo(path) },
}))
vi.stubGlobal('localStorage', local)
vi.stubGlobal('sessionStorage', tab)

const sockets: TestSocket[] = []
class TestSocket {
  static OPEN = 1
  readyState = 0
  onopen?: () => void
  onmessage?: (event: { data: string }) => void
  sent: { type: string; token?: string; home?: boolean }[] = []
  constructor() { sockets.push(this) }
  send(data: string) { this.sent.push(JSON.parse(data)) }
  open() { this.readyState = TestSocket.OPEN; this.onopen?.() }
  close() { this.readyState = 3 }
  receive(message: ServerMessage) { this.onmessage?.({ data: JSON.stringify(message) }) }
}
vi.stubGlobal('WebSocket', TestSocket)

const { useGameStore: store } = await import('./gameStore')
const { noteScenarioLink } = await import('./playerToken')
vi.stubGlobal('document', Object.assign(new EventTarget(), { visibilityState: 'visible' }))

/** Load the page at [path]. */
const open = (path: string) => {
  goTo(path)
  noteScenarioLink()
}

const connect = () => {
  store.getState().connect('Alice')
  const socket = sockets.at(-1)!
  socket.open()
  return socket
}
const sentToken = (socket: TestSocket) => socket.sent.find((m) => m.type === 'connect')?.token

beforeEach(() => {
  store.getState().disconnect()
  store.setState(store.getInitialState(), true)
  local.clear()
  tab.clear()
  sockets.length = 0
  open('/')
  local.setItem('argentum-token', 'alice')
  local.setItem('argentum-player-name', 'Alice')
})

/** This tab follows a scenario link and its game [g] opens. */
function playScenario() {
  open('/?token=mission')
  const socket = connect()
  socket.receive({ type: 'reconnected', playerId: 'p1', token: 'mission', context: 'game', contextId: 'g' })
  socket.receive({ type: 'activeGames', games: [{ gameSessionId: 'g', opponentNames: ['AI'] }], isHome: true } as ServerMessage)
  return socket
}

describe('a scenario link', () => {
  it('is a different player in its own tab only, on any page and after a reload', () => {
    expect(sentToken(playScenario())).toBe('mission')
    expect(local.getItem('argentum-token')).toBe('alice')

    open('/cards')
    store.setState(store.getInitialState(), true)
    expect(sentToken(connect())).toBe('mission')
  })

  it('makes way for the player themselves once its game is closed, without taking their lobby', async () => {
    const socket = playScenario()
    socket.receive({ type: 'activeGames', games: [], isHome: true } as ServerMessage)
    expect(sockets).toHaveLength(1) // The result is still on screen.

    store.getState().returnToMenu()
    await Promise.resolve()
    expect(location.search).toBe('')
    sockets.at(-1)!.open()
    expect(sockets.at(-1)!.sent[0]).toMatchObject({ type: 'connect', token: 'alice', home: false })

    // Back to the link, and the connection drops: still the player themselves.
    goTo('/?token=mission')
    store.setState({ connectionStatus: 'disconnected' })
    expect(sentToken(connect())).toBe('alice')
  })

  it('gives up on a scenario the server no longer knows', () => {
    open('/?token=expired')
    connect().receive({ type: 'connected', playerId: 'new', token: 'new' } as ServerMessage)
    expect(local.getItem('argentum-token')).toBe('alice')
    sockets.at(-1)!.open()
    expect(sentToken(sockets.at(-1)!)).toBe('alice')
  })

  it('stays while the tab looks for a match, and for the match it finds', async () => {
    const socket = playScenario()
    socket.receive({ type: 'activeGames', games: [], isHome: true } as ServerMessage)
    socket.receive({ type: 'matchmakingStatus', searching: true } as ServerMessage)
    store.getState().returnToMenu()
    await Promise.resolve()
    expect(sockets).toHaveLength(1)

    store.setState({ sessionId: 'g', gameOverState: {} as never, matchmaking: null })
    socket.receive({ type: 'gameCreated', sessionId: 'next' } as ServerMessage)
    await Promise.resolve()
    expect(sockets).toHaveLength(1)
    expect(store.getState().sessionId).toBe('next')
  })

  it('leaves the player’s own lobby alone', () => {
    local.setItem('argentum-lobby-id', 'L')
    open('/?token=lobbyless')
    const socket = connect()
    socket.receive({ type: 'reconnected', playerId: 'p1', token: 'lobbyless' } as ServerMessage)
    expect(socket.sent.some((m) => m.type === 'joinLobby')).toBe(false)
  })
})
