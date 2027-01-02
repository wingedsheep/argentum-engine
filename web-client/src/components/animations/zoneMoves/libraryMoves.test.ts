import { expect, it } from 'vitest'
import type { ClientEvent, EntityId } from '@/types'
import { libraryMoves } from './libraryMoves'

const events = [
  { type: 'libraryLooked', playerId: 'ann', top: 1, bottom: 2, sourceName: 'Opt', description: '' },
  { type: 'libraryShuffled', playerId: 'bob', isYours: null, description: '' },
  { type: 'libraryShuffled', playerId: 'bob', isYours: null, description: '' },
] as unknown as ClientEvent[]

it('tells the others where the cards went, and shuffles a library once', () => {
  const [look, ...rest] = libraryMoves(events, 'bob' as EntityId)
  expect(look).toMatchObject({ kind: 'look', note: '1 on top · 2 on the bottom' })
  expect(rest).toEqual([{ kind: 'shuffle', ownerId: 'bob' }])
  expect(libraryMoves(events, 'ann' as EntityId)[0]).toMatchObject({ note: null })
})
