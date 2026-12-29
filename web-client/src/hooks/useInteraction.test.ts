import { createElement } from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { describe, expect, it, vi } from 'vitest'
import { entityId, type LegalActionInfo } from '@/types'

vi.stubGlobal('localStorage', { getItem: () => null, setItem: () => {}, removeItem: () => {} })
const { useGameStore } = await import('@/store/gameStore')
const { useInteraction } = await import('./useInteraction')
const { useCanCastSpell, useCanPlayLand } = await import('./useLegalActions')

const playerId = entityId('p1')
const cardId = entityId('card')
const land: LegalActionInfo = {
  actionType: 'PlayLand', description: 'Play Forest', sourceZone: 'EXILE',
  action: { type: 'PlayLand', playerId, cardId },
}
const spell: LegalActionInfo = {
  actionType: 'CastSpell', description: 'Cast Shock',
  action: { type: 'CastSpell', playerId, cardId },
}

function interact(offer: LegalActionInfo) {
  const submitAction = vi.fn()
  const selectCard = vi.fn()
  const startPipeline = vi.fn()
  const before = useGameStore.getState()
  const initial = useGameStore.getInitialState()
  // Hooks read the initial snapshot during server rendering. Clicks read the live one.
  const snapshot = { ...initial }
  const state = { legalActions: [offer], submitAction, selectCard, startPipeline }
  let actions!: ReturnType<typeof useInteraction>
  let canPlay = false
  function Probe() {
    actions = useInteraction()
    const canCast = useCanCastSpell()
    const canPlayLand = useCanPlayLand()
    canPlay = canCast || canPlayLand
    return null
  }
  try {
    Object.assign(initial, state)
    useGameStore.setState(state)
    renderToStaticMarkup(createElement(Probe))
    actions.handleDoubleClick(cardId)
    actions.executeAction(offer)
    return { submitAction, selectCard, startPipeline, canPlay }
  } finally {
    Object.assign(initial, snapshot)
    useGameStore.setState(before, true)
  }
}

describe('card shortcuts', () => {
  it.each([land, spell])('does not submit or start a disabled $actionType', offer => {
    const result = interact({ ...offer, isAffordable: false })
    expect(result.submitAction).not.toHaveBeenCalled()
    expect(result.selectCard).toHaveBeenCalledWith(cardId)
    expect(result.startPipeline).not.toHaveBeenCalled()
    expect(result.canPlay).toBe(false)
  })

  it('preserves a normal land drop when the default availability is omitted', () => {
    const result = interact(land)
    expect(result.submitAction).toHaveBeenCalledWith(land.action, undefined)
    expect(result.startPipeline).toHaveBeenCalledWith(land)
    expect(result.canPlay).toBe(true)
  })

  it('asks before double-clicking a spell whose only offer plays its land back face', () => {
    const result = interact({ ...land, action: { type: 'PlayLand', playerId, cardId, asBackFace: true } })
    expect(result.submitAction).not.toHaveBeenCalled()
    expect(result.selectCard).toHaveBeenCalledWith(cardId)
  })
})
