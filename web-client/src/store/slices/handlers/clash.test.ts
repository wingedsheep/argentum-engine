import { describe, expect, it } from 'vitest'
import type { ClientEvent, EntityId, PendingDecision } from '@/types'
import { clashDecision, nextClash } from './clash'

const id = (s: string) => s as EntityId
const side = (player: string, card: string | null, manaValue: number | null) => ({
  playerId: id(player), cardId: card ? id(card) : null, cardName: card, imageUri: null, manaValue,
})
const revealed = (mine: string | null = 'giant', theirs = 'bear') => ({
  type: 'clashRevealed', sides: [side('me', mine, mine ? 4 : null), side('them', theirs, 2)],
  winnerId: id('me'), sourceName: 'Lash Out', description: '',
}) as ClientEvent
const ended = (player: string, putOnBottom: boolean) =>
  ({ type: 'clashEnded', playerId: id(player), won: false, putOnBottom, description: '' }) as ClientEvent
const asks = (player: string, ...options: string[]) =>
  ({ type: 'SelectCardsDecision', id: 'd', playerId: id(player), options: options.map(id) }) as unknown as PendingDecision

describe('clash', () => {
  it('opens on the reveal and records where each card went', () => {
    const open = nextClash(null, [revealed()], null, 1)!
    expect(open.ended).toBe(false)
    expect(open.sides.map((s) => s.placement)).toEqual([null, null])
    const done = nextClash(open, [ended('me', true), ended('them', false)], null, 2)!
    expect(done.ended).toBe(true)
    expect(done.sides.map((s) => s.placement)).toEqual(['bottom', 'top'])
  })

  it('replaces a finished clash when the spell clashes again in the same update', () => {
    const first = nextClash(null, [revealed()], null, 1)
    const again = nextClash(first, [ended('me', true), ended('them', true), revealed('ogre')], null, 2)!
    expect(again.ended).toBe(false)
    expect(again.sides[0].cardId).toBe('ogre')
    expect(again.id).not.toBe(first!.id)
  })

  it('keeps the same object when nothing about a clash happened', () => {
    const open = nextClash(null, [revealed()], null, 1)
    expect(nextClash(open, [], null, 2)).toBe(open)
  })

  it('ends for good when the game asks this player something else', () => {
    const open = nextClash(null, [revealed()], null, 1)
    expect(nextClash(open, [], asks('me', 'giant'), 2)).toBe(open)
    expect(nextClash(open, [ended('me', true)], asks('me', 'target', 'other'), 2)).toBeNull()
  })

  it('has no placement for a player with no card to reveal', () => {
    const done = nextClash(nextClash(null, [revealed(null)], null, 1), [ended('me', false)], null, 2)!
    expect(done.sides[0].placement).toBeNull()
  })

  it('answers only its own top-or-bottom questions', () => {
    const open = nextClash(null, [revealed()], null, 1)
    expect(clashDecision(open, asks('me', 'giant'))).not.toBeNull()
    expect(clashDecision(open, asks('them', 'giant'))).toBeNull()
    expect(clashDecision(open, asks('me', 'giant', 'bear'))).toBeNull()
    expect(clashDecision(nextClash(open, [ended('me', false)], null, 2), asks('me', 'giant'))).toBeNull()
  })
})
