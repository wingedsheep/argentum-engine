import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { ClientGameState, LegalActionInfo } from '@/types'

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
