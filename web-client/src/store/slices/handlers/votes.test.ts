import { expect, it } from 'vitest'
import type { ClientEvent, ClientGameState } from '@/types'
import { BALLOT_GAP_MS, nextVoteBoard } from './votes'

const state = { cards: { bear: { imageUri: 'bear.jpg' } } } as unknown as ClientGameState
const vote = (playerId: string, choice: string, over: object = {}) => ({
  type: 'voteCast', playerId, choice, choices: ['wild', 'free'], candidateId: null, stillToVote: [], sourceName: 'Stampede', description: '', ...over,
}) as unknown as ClientEvent
const finished = { type: 'votingFinished', description: '' } as ClientEvent

it('collects a vote ballot by ballot, and starts afresh with the next vote', () => {
  const first = nextVoteBoard(null, [vote('ann', 'wild', { stillToVote: ['bob'] })], state, 1000)!
  expect(first.choices.map((c) => c.label)).toEqual(['wild', 'free'])
  expect(first.stillToVote).toEqual(['bob'])
  const done = nextVoteBoard(first, [vote('bob', 'free'), finished], state, 5000)!
  expect(done.id).toBe(first.id)
  expect(done.ballots.map((b) => [b.playerId, b.choice])).toEqual([['ann', 'wild'], ['bob', 'free']])
  expect(done.finishedAt).toBe(5000)
  const next = nextVoteBoard(done, [vote('ann', 'free')], state, 6000)!
  expect(next.id).not.toBe(done.id)
  expect(next.ballots).toHaveLength(1)
})

it('lands ballots that arrive together one after another', () => {
  const board = nextVoteBoard(null, [vote('ann', 'wild'), vote('bob', 'wild'), vote('cat', 'free'), finished], state, 0)!
  expect(board.ballots.map((b) => b.at)).toEqual([0, BALLOT_GAP_MS, 2 * BALLOT_GAP_MS])
  expect(board.finishedAt).toBe(2 * BALLOT_GAP_MS)
})

it('lists an object only once it has a vote, and keeps its picture', () => {
  const objects = { choices: [], candidateId: 'bear' }
  const one = nextVoteBoard(null, [vote('ann', 'Bear', objects)], state, 0)!
  const two = nextVoteBoard(one, [vote('bob', 'Bear', objects)], { cards: {} } as unknown as ClientGameState, 1)!
  expect(two.choices).toEqual([{ label: 'Bear', candidateId: 'bear', imageUri: 'bear.jpg' }])
})

it('ignores the end of a vote it never saw', () => {
  expect(nextVoteBoard(null, [finished], state, 0)).toBeNull()
})
