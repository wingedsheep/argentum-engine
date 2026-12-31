import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { ServerMessage } from '@/types'

const page = Object.assign(new EventTarget(), { visibilityState: 'visible' })
vi.stubGlobal('window', Object.assign(new EventTarget(), { location: { host: 'localhost', search: '' } }))
vi.stubGlobal('localStorage', { getItem: () => null, setItem: () => {}, removeItem: () => {} })
vi.stubGlobal('sessionStorage', localStorage)

const { useGameStore: store } = await import('../gameStore')
const { ErrorCode } = await import('@/types')

const sockets: TestSocket[] = []
class TestSocket {
  static OPEN = 1
  readyState = 0
  onopen?: () => void
  onerror?: (error: Event) => void
  onclose?: (event: { code: number }) => void
  onmessage?: (event: { data: string }) => void
  sent: string[] = []

  constructor() { sockets.push(this) }
  send(data: string) { this.sent.push(JSON.parse(data).type) }
  open() {
    this.readyState = TestSocket.OPEN
    this.onopen?.()
  }
  close() {
    this.readyState = 3
    this.onclose?.({ code: 1006 })
  }
  receive(message: ServerMessage) { this.onmessage?.({ data: JSON.stringify(message) }) }
}
vi.stubGlobal('document', page)
vi.stubGlobal('WebSocket', TestSocket)

function openTable() {
  const socket = sockets[0]!
  socket.open()
  store.setState({ waitingForOpponentMulligan: true })
  socket.receive({ type: 'reconnected', playerId: 'me', token: 'token', context: 'game', contextId: 'g' })
  socket.sent.length = 0
  return socket
}

beforeEach(() => {
  vi.useFakeTimers()
  page.visibilityState = 'visible'
  sockets.length = 0
  store.setState(store.getInitialState(), true)
  store.getState().connect('Player')
})

afterEach(() => {
  store.getState().disconnect()
  vi.useRealTimers()
})

describe('foreground socket recovery', () => {
  it('probes after 15 seconds of silence and replaces an unresponsive open socket after five more', () => {
    const socket = openTable()
    vi.advanceTimersByTime(14_000)
    socket.receive({ type: 'onlinePlayersCount', count: 3 })
    vi.advanceTimersByTime(14_999)
    expect(socket.sent).toEqual([])
    vi.advanceTimersByTime(1)
    expect(socket.sent).toEqual(['ping'])
    vi.advanceTimersByTime(4_999)
    expect(sockets).toHaveLength(1)
    vi.advanceTimersByTime(1)
    expect(sockets).toHaveLength(2)
    expect(socket.readyState).toBe(3)
    sockets[1]!.open()
    expect(sockets[1]!.sent).toEqual(['connect'])
  })

  it('checks an open socket on network restoration and accepts any reply without overlapping probes', () => {
    const socket = openTable()
    window.dispatchEvent(new Event('online'))
    window.dispatchEvent(new Event('online'))
    expect(socket.sent).toEqual(['ping'])
    socket.receive({ type: 'onlinePlayersCount', count: 2 })
    vi.advanceTimersByTime(15_000)
    expect(socket.sent).toEqual(['ping', 'ping'])
    vi.advanceTimersByTime(4_900)
    socket.receive({ type: 'pong' })
    vi.advanceTimersByTime(5_000)
    expect(sockets).toHaveLength(1)
  })

  it('cancels a pending probe while hidden and checks afresh on return', () => {
    const socket = openTable()
    vi.advanceTimersByTime(15_000)
    page.visibilityState = 'hidden'
    page.dispatchEvent(new Event('visibilitychange'))
    vi.advanceTimersByTime(60_000)
    expect(sockets).toHaveLength(1)
    expect(socket.sent).toEqual(['ping'])
    page.visibilityState = 'visible'
    page.dispatchEvent(new Event('visibilitychange'))
    expect(socket.sent).toEqual(['ping', 'ping'])
    store.getState().disconnect()
    window.dispatchEvent(new Event('online'))
    vi.advanceTimersByTime(60_000)
    expect(sockets).toHaveLength(1)
  })

  it('stops periodic pings after leaving the table', () => {
    const socket = openTable()
    store.setState({ waitingForOpponentMulligan: false })
    vi.advanceTimersByTime(60_000)
    expect(socket.sent).toEqual([])
  })

  it('lets the reconnect notice cover error-before-close and failed retries', () => {
    const socket = openTable()
    socket.onerror?.(new Event('error'))
    expect(store.getState().lastError).toBeNull()
    socket.close()
    vi.advanceTimersByTime(1_000)
    sockets[1]!.onerror?.(new Event('error'))
    expect(store.getState().lastError).toBeNull()
    expect(store.getState().connectionLostAt).not.toBeNull()
    sockets[1]!.close()
    window.dispatchEvent(new Event('online'))
    sockets[2]!.open()
    expect(store.getState().connectionLostAt).toBeNull()
    vi.advanceTimersByTime(5_000)
    expect(sockets).toHaveLength(3)
  })

  it('clears an initial transport warning when the server confirms the session', () => {
    sockets[0]!.onerror?.(new Event('error'))
    sockets[0]!.close()
    vi.advanceTimersByTime(1_000)
    sockets[1]!.open()
    expect(store.getState().lastError?.message).toBe('WebSocket connection error')
    sockets[1]!.receive({ type: 'connected', playerId: 'me', token: 'token' })
    expect(store.getState().lastError).toBeNull()
  })

  it('preserves unrelated game errors on recovery', () => {
    const error = { code: ErrorCode.INVALID_ACTION, message: 'Invalid action', timestamp: Date.now() }
    store.getState().setError(error)
    openTable()
    expect(store.getState().lastError).toEqual(error)
  })
})
