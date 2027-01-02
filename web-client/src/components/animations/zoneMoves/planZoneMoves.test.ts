import { describe, expect, it } from 'vitest'
import type { ClientEvent, ClientGameState } from '@/types'
import { entityId } from '@/types'
import { entrances, planZoneMoves } from './planZoneMoves'

type Zones = Partial<Record<'Battlefield' | 'Stack' | 'Graveyard' | 'Exile' | 'Command' | 'Library', string[]>>

const state = (zones: Zones, tokens: string[] = []): ClientGameState =>
  ({
    zones: Object.entries(zones).map(([zoneType, cardIds]) => ({ zoneId: { zoneType, ownerId: 'me' }, cardIds })),
    cards: Object.fromEntries(
      Object.values(zones).flat().map((id) => [id, { id, ownerId: 'me', isToken: tokens.includes(id) }]),
    ),
  }) as unknown as ClientGameState

const events = (...list: object[]) => list as unknown as ClientEvent[]
const left = (cardId: string, destination: string) => ({ type: 'permanentLeft', cardId, destination })

describe('planZoneMoves', () => {
  it('sends a permanent that died to its owner’s graveyard', () => {
    const moves = planZoneMoves(events(left('bear', 'graveyard')), state({ Battlefield: ['bear', 'elf'] }), state({ Battlefield: ['elf'], Graveyard: ['bear'] }))
    expect(moves).toEqual([{ cardId: 'bear', from: 'battlefield', to: 'graveyard', ownerId: 'me', countered: false }])
  })

  it('ignores cards that disappear without an event, as after an undo', () => {
    expect(planZoneMoves([], state({ Battlefield: ['bear'] }), state({ Graveyard: [] }))).toEqual([])
    expect(planZoneMoves(events(left('elf', 'graveyard')), state({ Battlefield: ['bear'] }), state({}))).toEqual([])
  })

  it('follows a commander to where it ended up, not the zone it passed through', () => {
    const [move] = planZoneMoves(events(left('cmd', 'graveyard')), state({ Battlefield: ['cmd'] }), state({ Command: ['cmd'] }))
    expect(move?.to).toBe('command')
  })

  it('has nowhere to send a token', () => {
    const [move] = planZoneMoves(events(left('goblin', 'graveyard')), state({ Battlefield: ['goblin'] }, ['goblin']), state({}))
    expect(move?.to).toBe('nowhere')
  })

  it('uses the event for a hidden zone the state doesn’t list', () => {
    const [move] = planZoneMoves(events(left('bear', 'library')), state({ Battlefield: ['bear'] }), state({ Library: [] }))
    expect(move?.to).toBe('library')
  })

  it('tells a countered spell from one that resolved', () => {
    const before = state({ Stack: ['bolt', 'bear'] })
    const after = state({ Graveyard: ['bolt'], Battlefield: ['bear'] })
    const moves = planZoneMoves(
      events({ type: 'spellCountered', spellId: 'bolt' }, left('bolt', 'graveyard'), { type: 'spellResolved', spellId: 'bear' }),
      before, after,
    )
    expect(moves.map((m) => [m.cardId, m.to, m.countered])).toEqual([['bolt', 'graveyard', true], ['bear', 'battlefield', false]])
  })

  it('leaves a permanent that blinked and came back alone', () => {
    const board = state({ Battlefield: ['bear'] })
    expect(planZoneMoves(events(left('bear', 'exile')), board, board)).toEqual([])
  })

  it('stays out of the way when the whole game is swapped', () => {
    expect(planZoneMoves(events({ type: 'subgameStarted' }, left('bear', 'exile')), state({ Battlefield: ['bear'] }), state({}))).toEqual([])
  })
})

describe('entrances', () => {
  const board = (controllers: Record<string, string>) =>
    ({
      zones: [{ zoneId: { zoneType: 'Battlefield', ownerId: 'me' }, cardIds: Object.keys(controllers) }],
      cards: Object.fromEntries(Object.entries(controllers).map(([id, controllerId]) => [id, { id, controllerId }])),
    }) as unknown as ClientGameState
  const before = board({ forest: 'me' })
  const after = board({ forest: 'me', bear: 'me', elf: 'them' })

  it('gives one to what others put into play, not to the player’s own', () => {
    expect([...entrances(before, after, entityId('me'))]).toEqual(['elf'])
  })

  it('gives one to everything for someone watching, and to nothing without a state to compare with', () => {
    expect([...entrances(before, after, null)]).toEqual(['bear', 'elf'])
    expect(entrances(null, after, null).size).toBe(0)
  })
})
