import { describe, expect, it } from 'vitest'
import { nextTableStep, tableIdFromPath, tablePath, type TableSituation } from './tableRoute'

const at = (over: Partial<TableSituation>): TableSituation => ({
  pathname: '/', sessionId: null, previousSessionId: null, live: false, shownId: null, status: null, ready: true, ...over,
})
const playing = (id: string, over: Partial<TableSituation> = {}) =>
  at({ sessionId: id, previousSessionId: id, live: true, shownId: id, pathname: `/table/${id}`, ...over })

describe('table addresses', () => {
  it('reads and writes the game id, keeping a scenario link’s token', () => {
    expect(tableIdFromPath('/table/abc')).toBe('abc')
    expect(tableIdFromPath('/table/')).toBeNull()
    expect(tableIdFromPath('/table/%E0')).toBe('%E0')
    expect(tableIdFromPath('/tournament/abc')).toBeNull()
    expect(tablePath('abc', '')).toBe('/table/abc')
    expect(tablePath('abc', '?token=t1')).toBe('/table/abc?token=t1')
    expect(tablePath(null, '?token=t1&x=1')).toBe('/?token=t1')
  })
})

describe('nextTableStep', () => {
  it('moves to a game’s address when it starts, and leaves it when the game is closed', () => {
    expect(nextTableStep(at({ sessionId: 'a', live: true }))).toEqual({ kind: 'show', gameId: 'a', navigate: true, replace: false })
    expect(nextTableStep(playing('a'))).toBeNull()
    expect(nextTableStep(playing('a', { sessionId: null, live: false }))).toEqual({ kind: 'leave' })
  })

  it('doesn’t pull a player back who went to the home screen mid-game', () => {
    expect(nextTableStep(playing('a', { pathname: '/' }))).toBeNull()
  })

  it('doesn’t move a player off another page when their game starts', () => {
    expect(nextTableStep(at({ pathname: '/deckbuilder', sessionId: 'a', live: true }))).toMatchObject({ kind: 'show', navigate: false })
  })

  it('waits for a lobby link to reach the home screen before moving to the match', () => {
    expect(nextTableStep(at({ pathname: '/tournament/l', sessionId: 'a', live: true }))).toBeNull()
    expect(nextTableStep(at({ pathname: '/', sessionId: 'a', previousSessionId: 'a', live: true }))).toMatchObject({ kind: 'show', navigate: true })
  })

  it('asks for the game its address names, once', () => {
    expect(nextTableStep(at({ pathname: '/table/b' }))).toEqual({ kind: 'open', gameId: 'b' })
    expect(nextTableStep(playing('a', { pathname: '/table/b' }))).toEqual({ kind: 'open', gameId: 'b' })
    expect(nextTableStep(at({ pathname: '/table/b', ready: false }))).toBeNull()
    for (const state of ['opening', 'elsewhere', 'unavailable'] as const) {
      expect(nextTableStep(at({ pathname: '/table/b', status: { gameId: 'b', state } }))).toBeNull()
    }
  })

  it('stays put when another tab takes the game over', () => {
    expect(nextTableStep(playing('a', { sessionId: null, live: false, status: { gameId: 'a', state: 'elsewhere' } }))).toBeNull()
  })

  it('follows a rematch from the old game’s address to the new one', () => {
    // Created, but no state yet: the old address must not be asked for again.
    expect(nextTableStep(at({ pathname: '/table/a', sessionId: 'b', previousSessionId: 'a', shownId: 'a' }))).toBeNull()
    expect(nextTableStep(at({ pathname: '/table/a', sessionId: 'b', previousSessionId: 'b', shownId: 'a', live: true })))
      .toEqual({ kind: 'show', gameId: 'b', navigate: true, replace: true })
  })
})
