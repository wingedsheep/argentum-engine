import { renderToStaticMarkup } from 'react-dom/server'
import { expect, it, vi } from 'vitest'
import { JumpstartOverlay } from './JumpstartOverlay'

const input = vi.hoisted(() => ({ hover: false }))
vi.mock('@/hooks/useHasHover', () => ({ useHasHover: () => input.hover }))
vi.mock('@/components/messages/ChatButton', () => ({ ChatButton: () => null }))
vi.mock('@/store/gameStore', () => ({
  useGameStore: (select: (state: unknown) => unknown) => select({
    connectionStatus: 'connected',
    lobbyState: {
      settings: { setNames: ['Foundations Jumpstart'] },
      jumpstart: {
        offers: [{ id: 'a', theme: 'Goblins', cards: [] }],
        secondOffers: [{ id: 'b', theme: 'Dragons', cards: [] }],
        selectedPacks: [],
      },
    },
  }),
}))

it('offers both groups together and explains touch inspection before confirming', () => {
  input.hover = false
  const html = renderToStaticMarkup(<JumpstartOverlay />)
  expect(html).toContain('Choose two themes')
  expect(html).toContain('Choose Goblins')
  expect(html).toContain('Choose Dragons')
  expect(html).toContain('Choose both packs')
  expect(html).toContain('Tap “Explore this pack”')
  expect(html).not.toContain('Hover a pack')
})

it('keeps mouse preview instructions for hover devices', () => {
  input.hover = true
  expect(renderToStaticMarkup(<JumpstartOverlay />)).toContain('Hover a pack')
})
