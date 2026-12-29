import { createElement } from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { describe, expect, it, vi } from 'vitest'
import { entityId, exile, graveyard, type ChooseTargetsDecision, type ClientCard } from '@/types'
import type { ResponsiveSizes } from '@/hooks/useResponsive'

vi.stubGlobal('localStorage', { getItem: () => null, setItem: () => {}, removeItem: () => {} })
const { PlayerTargetingUI } = await import('./PlayerTargetingUI')
const { GraveyardTargetingUI } = await import('./GraveyardTargetingUI')

const me = entityId('me')
const other = entityId('other')
const decision: ChooseTargetsDecision = {
  type: 'ChooseTargetsDecision', id: 'target', playerId: me, prompt: 'Choose targets',
  context: { phase: 'CASTING', sourceName: 'Test spell' },
  targetRequirements: [{ index: 0, minTargets: 0, maxTargets: 1, description: 'up to one player' }],
  legalTargets: { 0: [other] },
}

describe('targeting controls', () => {
  it('allows skipping an optional player without cancelling the spell', () => {
    expect(renderToStaticMarkup(createElement(PlayerTargetingUI, { decision }))).toContain('Choose None')
  })

  it('does not offer an empty answer for a required player', () => {
    const required = { ...decision, targetRequirements: [{ ...decision.targetRequirements[0]!, minTargets: 1 }] }
    expect(renderToStaticMarkup(createElement(PlayerTargetingUI, { decision: required }))).not.toContain('Choose None')
  })

  it('keeps an explicit empty choice label instead of adding a second skip button', () => {
    const redirect = { ...decision, targetRequirements: [{ ...decision.targetRequirements[0]!, emptyChoiceLabel: 'Keep original' }] }
    const html = renderToStaticMarkup(createElement(PlayerTargetingUI, { decision: redirect }))
    expect(html).toContain('Keep original')
    expect(html).not.toContain('Choose None')
  })

  function piles(canCancel: boolean, back = false) {
    const cards = [graveyard(me), exile(other)].map((zone, index) => ({
      id: entityId('card' + index), name: 'Forest', ownerId: zone.ownerId, zone,
    } as ClientCard))
    const requirement = { ...decision.targetRequirements[0]!, description: 'up to one card' }
    const index = back ? 1 : 0
    return renderToStaticMarkup(createElement(GraveyardTargetingUI, {
      decision: {
        ...decision, canCancel, legalTargets: { [index]: cards.map(c => c.id) },
        targetRequirements: back ? [requirement, { ...requirement, index }] : [requirement],
      },
      graveyardCards: cards, responsive: { viewportWidth: 1280 } as ResponsiveSizes,
      requirementIndex: index, totalRequirements: index + 1, initialSelection: [], onComplete: vi.fn(),
      ...(back ? { onBack: vi.fn() } : {}),
    }))
  }

  it.each([true, false])('respects canCancel=%s across two piles', canCancel => {
    const html = piles(canCancel)
    expect(html.includes('Cancel')).toBe(canCancel)
    expect(html).toContain('Choose None')
  })

  it('offers Back before Cancel on later requirements', () => {
    const html = piles(true, true)
    expect(html).toContain('← Back')
    expect(html).not.toContain('Cancel')
  })

  it('names each owner’s actual zone when targets include both graveyard and exile cards', () => {
    const html = piles(true)
    expect(html).toContain('Graveyard (1)')
    expect(html).toContain('Exile (1)')
  })
})
