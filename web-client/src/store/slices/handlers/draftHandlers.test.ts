import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { renderToStaticMarkup } from 'react-dom/server'
import { createElement } from 'react'
import type { DraftSelections, SealedCardInfo } from '@/types'
import { useDraftSelections } from '@/components/sealed/DraftSelections'
import { createDraftSlice } from '../draftSlice'
import type { GameStore } from '../types'
import { createDraftHandlers } from './draftHandlers'

function harness(initial: Partial<GameStore>) {
  let state = { ...initial } as GameStore
  const set = (partial: unknown) => {
    const next = typeof partial === 'function' ? (partial as (s: GameStore) => Partial<GameStore>)(state) : partial
    state = { ...state, ...(next as Partial<GameStore>) }
  }
  const get = () => state
  return {
    handlers: createDraftHandlers(set as never, get),
    slice: createDraftSlice(set as never, get as never, undefined as never),
    get,
  }
}

const agenda: SealedCardInfo = {
  name: 'Immediate Action', typeLine: 'Conspiracy', rarity: 'COMMON', manaCost: null, imageUri: null,
  conspiracy: { hiddenNames: 1 },
}
const selections: DraftSelections = { conspiracies: [{ card: agenda.name, names: ['Grizzly Bears'] }], exiled: {} }
const pool = { type: 'sealedPoolGenerated', setCodes: ['CNS'], setNames: ['Conspiracy'], cardPool: [agenda], basicLands: [] }

/** What a freshly mounted deck builder would submit for the choices held in the store. */
function remounted(initial: DraftSelections | undefined) {
  let result: DraftSelections | undefined
  function Editor() {
    result = useDraftSelections([agenda], {}, initial).selections
    return null
  }
  renderToStaticMarkup(createElement(Editor))
  return result
}

describe('pregame choices', () => {
  beforeEach(() => {
    const values = new Map<string, string>()
    vi.stubGlobal('sessionStorage', {
      getItem: (key: string) => values.get(key) ?? null,
      setItem: (key: string, value: string) => { values.set(key, value) },
      removeItem: (key: string) => { values.delete(key) },
    })
  })
  afterEach(() => { vi.unstubAllGlobals() })

  it('survive submitting the deck and coming back with Edit Deck', () => {
    const { handlers, slice, get } = harness({ deckBuildingState: null, tournamentState: null })
    handlers.onSealedPoolGenerated(pool as never)
    slice.setDraftSelections(selections)
    handlers.onDeckSubmitted({} as never)
    expect(remounted(get().deckBuildingState?.draftSelections)).toEqual(selections)
  })

  it('survive a page refresh, but not a new draft', () => {
    const before = harness({ deckBuildingState: null, tournamentState: null })
    before.handlers.onSealedPoolGenerated(pool as never)
    before.slice.setDraftSelections(selections)

    const after = harness({ deckBuildingState: null, tournamentState: null, lobbyState: null })
    after.handlers.onSealedPoolGenerated(pool as never)
    expect(remounted(after.get().deckBuildingState?.draftSelections)).toEqual(selections)

    after.handlers.onDraftComplete({ type: 'draftComplete', pickedCards: [agenda], basicLands: [] } as never)
    expect(after.get().deckBuildingState?.draftSelections).toBeUndefined()
    const next = harness({ deckBuildingState: null, tournamentState: null })
    next.handlers.onSealedPoolGenerated(pool as never)
    expect(next.get().deckBuildingState?.draftSelections).toBeUndefined()
  })
})

describe('pick suggestions at a draft table', () => {
  const pack = (revision: number | null, pickNumber = 1) => ({
    type: 'draftPackReceived', packNumber: 1, pickNumber, cards: [agenda], timeRemainingSeconds: 30,
    passDirection: 'LEFT', picksPerRound: 1,
    ...(revision === null ? {} : { draftTable: { revision, actions: [], entries: [], faceUp: [] } }),
  }) as never
  const suggested = { pickScores: { [agenda.name]: { score: 3 } }, recommendedPick: [agenda.name] } as never as Partial<GameStore>

  it('stay up when another seat picks and go when the pack changes', () => {
    const { handlers, get } = harness({ lobbyState: { draftState: null } as never })
    handlers.onDraftPackReceived(pack(4))
    Object.assign(get(), suggested)
    handlers.onDraftPackReceived(pack(4))
    expect(get().recommendedPick).toEqual([agenda.name])
    expect(get().pickScores).not.toBeNull()
    handlers.onDraftPackReceived(pack(5))
    expect(get().recommendedPick).toEqual([])
    expect(get().pickScores).toBeNull()
  })

  it('go with every pack in an ordinary draft', () => {
    const { handlers, get } = harness({ lobbyState: { draftState: null } as never })
    handlers.onDraftPackReceived(pack(null))
    Object.assign(get(), suggested)
    handlers.onDraftPackReceived(pack(null))
    expect(get().pickScores).toBeNull()
  })
})
