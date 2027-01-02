import { expect, it } from 'vitest'
import type { ClientEvent, ClientGameState } from '@/types'
import { turnedOver } from './flips'

const board = (cards: Record<string, { name: string; currentFace?: string; isFaceDown?: boolean }>) => ({
  cards, zones: [{ zoneId: { zoneType: 'Battlefield' }, cardIds: Object.keys(cards) }],
}) as unknown as ClientGameState
const transformed = (cardId: string) => ({ type: 'transformed', cardId }) as unknown as ClientEvent

it('turns over what transformed, and nothing that only changed its name', () => {
  const before = board({ wolf: { name: 'Villager', currentFace: 'FRONT' }, clone: { name: 'Clone' } })
  const after = board({ wolf: { name: 'Ravager', currentFace: 'BACK' }, clone: { name: 'Bear' } })
  expect(turnedOver([transformed('wolf')], before, after)).toEqual(['wolf'])
  expect(turnedOver([], before, after)).toEqual([])
})

it('leaves a card alone that turned over and back again', () => {
  const same = board({ wolf: { name: 'Villager', currentFace: 'FRONT' } })
  expect(turnedOver([transformed('wolf'), transformed('wolf')], same, same)).toEqual([])
})

it('turns a face-down card face up', () => {
  const down = board({ morph: { name: 'Morph', isFaceDown: true } })
  const up = board({ morph: { name: 'Exalted Angel', isFaceDown: false } })
  expect(turnedOver([{ type: 'turnedFaceUp', cardId: 'morph' } as unknown as ClientEvent], down, up)).toEqual(['morph'])
})
