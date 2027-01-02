import { createElement } from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { ResponsiveSizes } from '@/hooks/useResponsive'
import { entityId, type ClientPlayerEffect, type LegalActionInfo } from '@/types'

vi.stubGlobal('localStorage', { getItem: () => null, setItem: () => {}, removeItem: () => {} })
const { useGameStore } = await import('@/store/gameStore')
const { ResponsiveContext } = await import('../board/shared')
const { ActiveEffectsBadges } = await import('./LifeDisplay')

const sourceId = entityId('emblem')
const emblem = { effectId: 'emblem', name: 'Emblem', description: 'Pay to draw', sourceId } as ClientPlayerEffect
const ability = {
  actionType: 'ActivateAbility', description: 'Pay to draw',
  action: { type: 'ActivateAbility', playerId: entityId('p1'), sourceId, abilityId: 'draw' },
} as unknown as LegalActionInfo

// Server rendering reads the store's initial snapshot.
const initial = useGameStore.getInitialState()
const { legalActions } = initial
afterEach(() => { Object.assign(initial, { legalActions }) })

function badge(offer: LegalActionInfo): string {
  Object.assign(initial, { legalActions: [offer] })
  return renderToStaticMarkup(createElement(ResponsiveContext.Provider, { value: { fontSize: {} } as ResponsiveSizes },
    createElement(ActiveEffectsBadges, { effects: [emblem], playerId: entityId('p1') })))
}

describe('emblem badges', () => {
  it('can be clicked only while the emblem ability can be paid for', () => {
    expect(badge(ability)).toContain('role="button"')
    const unpayable = badge({ ...ability, isAffordable: false })
    expect(unpayable).toContain('Emblem')
    expect(unpayable).not.toContain('role="button"')
  })
})
