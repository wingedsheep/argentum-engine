import { expect, it } from 'vitest'
import type { ClientGameState } from '@/types'
import { newHolders } from './crowns'

const table = (monarch?: string) =>
  ({ players: ['ann', 'bob'].map((playerId) => ({ playerId, activeEffects: playerId === monarch ? [{ effectId: 'monarch' }] : [] })) }) as unknown as ClientGameState

it('follows the crown from holder to holder', () => {
  expect(newHolders(table(), table('ann'))).toEqual([{ kind: 'monarch', to: 'ann', before: undefined }])
  expect(newHolders(table('ann'), table('bob'))).toEqual([{ kind: 'monarch', to: 'bob', before: 'ann' }])
  expect(newHolders(table('bob'), table('bob'))).toEqual([])
  expect(newHolders(table('bob'), table())).toEqual([])
})
