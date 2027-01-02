import { expect, it } from 'vitest'
import type { ClientGameState } from '@/types'
import { changedSides } from './handovers'

const board = (controllers: Record<string, string>) => ({
  cards: Object.fromEntries(Object.entries(controllers).map(([id, controllerId]) => [id, { controllerId }])),
  zones: [{ zoneId: { zoneType: 'Battlefield' }, cardIds: Object.keys(controllers) }],
}) as unknown as ClientGameState

it('finds what went to another player, not what entered or stayed', () => {
  expect(changedSides(board({ a: 'ann', b: 'ann' }), board({ a: 'bob', b: 'ann', c: 'bob' }))).toEqual(['a'])
  expect(changedSides(null, board({ a: 'bob' }))).toEqual([])
})
