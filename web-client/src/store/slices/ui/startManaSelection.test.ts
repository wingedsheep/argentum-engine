import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { ClientGameState, LegalActionInfo } from '@/types'
import type { PhaseResult } from '../types'

vi.stubGlobal('localStorage', { getItem: () => null, setItem: () => {}, removeItem: () => {} })
vi.stubGlobal('window', { addEventListener: () => {}, removeEventListener: () => {} })

const { useGameStore } = await import('../../gameStore')
const { entityId } = await import('@/types')

const ME = entityId('me')
const A = entityId('a')
const B = entityId('b')

const offer = (manaCostString: string, xValue?: number, bonusMana = 0): LegalActionInfo => ({
  actionType: 'CastSpell',
  description: 'Cast it',
  action: { type: 'CastSpell', playerId: ME, cardId: entityId('spell'), ...(xValue == null ? {} : { xValue }) },
  interactionEpoch: 'now',
  manaCostString,
  hasXCost: manaCostString.includes('{X}'),
  availableManaSources: [
    { entityId: A, name: 'Swamp', producesColors: ['B'], manaAmount: 1, bonusMana },
    { entityId: B, name: 'Swamp', producesColors: ['B'], manaAmount: 1 },
  ],
  autoTapPreview: [A],
})

const lifePips = (info: LegalActionInfo) => {
  useGameStore.getState().startManaSelection(info)
  return useGameStore.getState().manaSelectionState?.phyrexianLifePipIndices
}

describe('startManaSelection — Phyrexian pip defaults', () => {
  beforeEach(() => {
    useGameStore.setState({
      playerId: ME,
      interactionEpoch: 'now',
      manaSelectionState: null,
      gameState: { players: [{ playerId: ME, life: 20 }] } as unknown as ClientGameState,
    })
  })

  it('pays the pip with life when the chosen X takes every land', () => {
    expect(lifePips(offer('{X}{B/P}', 2))).toEqual([1])
    expect(useGameStore.getState().manaSelectionState?.selectedSources).toEqual([A, B])
  })

  it('pays the pip with mana when X leaves a land for it', () => {
    expect(lifePips(offer('{X}{B/P}', 1))).toEqual([])
  })

  it('counts a land aura\'s extra mana before reaching for life', () => {
    expect(lifePips(offer('{X}{B/P}', 2, 1))).toEqual([])
  })

  it('keeps a cost the server already pays with mana on mana', () => {
    expect(lifePips(offer('{1}{B/P}{B/P}'))).toEqual([])
  })
})

describe('startManaSelection — an X only some colours can pay', () => {
  const [S1, S2, M1, M2] = ['s1', 's2', 'm1', 'm2'].map(entityId) as [typeof A, typeof A, typeof A, typeof A]
  const drain = (xValue: number): LegalActionInfo => ({
    ...offer('{X}{1}{B}', xValue),
    xManaColors: ['B'],
    availableManaSources: [
      { entityId: M1, name: 'Mountain', producesColors: ['R'], manaAmount: 1 },
      { entityId: M2, name: 'Mountain', producesColors: ['R'], manaAmount: 1 },
      { entityId: S1, name: 'Swamp', producesColors: ['B'], manaAmount: 1 },
      { entityId: S2, name: 'Swamp', producesColors: ['B'], manaAmount: 1 },
    ],
    // The server's preview pays the cost without X, and may spend both Swamps on it.
    autoTapPreview: [S1, S2],
  })

  beforeEach(() => {
    useGameStore.setState({
      playerId: ME,
      interactionEpoch: 'now',
      manaSelectionState: null,
      gameState: { players: [{ playerId: ME, life: 20 }] } as unknown as ClientGameState,
    })
  })

  it('selects lands that can pay it and counts it as that colour', () => {
    useGameStore.getState().startManaSelection(drain(1))
    const selection = useGameStore.getState().manaSelectionState
    expect(selection).toMatchObject({ manaCost: '{B}{1}{B}', xValue: 0 })
    expect([...(selection?.selectedSources ?? [])].sort()).toEqual([M1, S1, S2])
  })

  it('keeps the printed cost and the server preview for X = 0', () => {
    useGameStore.getState().startManaSelection(drain(0))
    expect(useGameStore.getState().manaSelectionState).toMatchObject({ manaCost: '{X}{1}{B}', selectedSources: [S1, S2] })
  })

  /** The land picker as it opens after [result] paid part of X = 2. */
  const after = (result: PhaseResult, extra: Partial<LegalActionInfo> = {}) => {
    const info = { ...drain(2), ...extra }
    useGameStore.setState({
      pipelineState: {
        interactionEpoch: 'now', actionInfo: info, accumulatedAction: info.action,
        remainingPhases: [{ type: result.type }, { type: 'manaSource' }] as never,
      },
    })
    useGameStore.getState().advancePipeline(result)
    const selection = useGameStore.getState().manaSelectionState
    return { cost: selection?.manaCost, lands: [...(selection?.selectedSources ?? [])].sort() }
  }
  const creature = (...colors: (string | null)[]) =>
    Object.fromEntries(colors.map((color, i) => [entityId(`c${i}`), { color }]))

  it('lets convoke pay the generic part first and X after it', () => {
    expect(after({ type: 'convoke', convokedCreatures: creature(null) })).toEqual({ cost: '{B}{B}{B}', lands: [S1, S2] })
    expect(after({ type: 'convoke', convokedCreatures: creature(null, null) })).toEqual({ cost: '{B}{B}', lands: [S1, S2] })
  })

  it('lets a black creature convoke for the black pip, which leaves X whole', () => {
    expect(after({ type: 'convoke', convokedCreatures: creature('BLACK') })).toEqual({ cost: '{B}{B}{1}', lands: [M1, S1, S2] })
  })

  it('owes no mana for an X that convoke paid in full', () => {
    expect(after({ type: 'convoke', convokedCreatures: creature(null, null, null) })).toEqual({ cost: '{B}', lands: [S1] })
  })

  it('counts delved cards and improvise taps toward X the same way', () => {
    expect(after({ type: 'delve', delvedCards: [A, B], modifiedManaCost: '' }).cost).toBe('{B}{B}')
    expect(after({ type: 'tapForGeneric', tapForGenericPermanents: [A, B] }).cost).toBe('{B}{B}')
  })

  it('counts a harmonize tap past the generic part toward X', () => {
    const info = drain(2)
    useGameStore.getState().startManaSelection({
      ...info,
      action: { ...info.action, alternativePayment: { harmonizeCreature: A } } as never,
      validHarmonizeCreatures: [{ entityId: A, name: 'Bear', power: 2 }],
    })
    expect(useGameStore.getState().manaSelectionState?.manaCost).toBe('{B}{1}{B}')
    expect([...(useGameStore.getState().manaSelectionState?.selectedSources ?? [])].sort()).toEqual([S1, S2])
  })
})
