import { describe, it, expect } from 'vitest'
import { wasFaceUpInLibrary } from './gameplayHandlers'
import type { ClientGameState } from '@/types'
import { entityId } from '@/types'

/** Drawing a card everyone could already see on the library must not open the reveal overlay. */

function state(library: string[], visible: string[]): ClientGameState {
  return {
    zones: [
      { zoneId: { zoneType: 'Library', ownerId: entityId('p1') }, cardIds: library.map(entityId), size: library.length },
    ],
    cards: Object.fromEntries(visible.map((id) => [id, { id }])),
  } as unknown as ClientGameState
}

describe('wasFaceUpInLibrary', () => {
  it('knows the top card that was on show before the draw', () => {
    expect(wasFaceUpInLibrary(state(['top', 'next'], ['top']), entityId('top'))).toBe(true)
  })

  it('treats a card turned over during the update as news', () => {
    expect(wasFaceUpInLibrary(state(['top', 'next'], ['top']), entityId('next'))).toBe(false)
  })

  it('does not count a visible card in another zone, or a missing previous state', () => {
    expect(wasFaceUpInLibrary(state(['top'], ['bear']), entityId('bear'))).toBe(false)
    expect(wasFaceUpInLibrary(null, entityId('top'))).toBe(false)
  })
})
