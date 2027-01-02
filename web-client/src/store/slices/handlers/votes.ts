import type { ClientEvent, ClientGameState, EntityId } from '@/types'

export interface Ballot {
  readonly playerId: EntityId
  readonly choice: string
  /** When it lands on the board, so ballots that arrive together still come in one by one. */
  readonly at: number
}

/** A choice on the ballot, with the picture of the object it stands for. */
export interface VoteChoice {
  readonly label: string
  readonly candidateId: EntityId | null
  readonly imageUri: string | null
}

/** A vote (CR 701.38) as the table sees it, from the first ballot until a moment after the last. */
export interface VoteBoard {
  /** Changes with every vote, so the next one starts on a fresh board. */
  readonly id: string
  readonly sourceName: string | null
  readonly choices: readonly VoteChoice[]
  readonly ballots: readonly Ballot[]
  /** Once per vote they still have. */
  readonly stillToVote: readonly EntityId[]
  /** When the last ballot has landed; null while the vote is going on. */
  readonly finishedAt: number | null
}

export const BALLOT_GAP_MS = 420

/** The board after [events]. Returns [current] itself when they say nothing about a vote. */
export function nextVoteBoard(
  current: VoteBoard | null,
  events: readonly ClientEvent[],
  state: ClientGameState,
  now: number,
): VoteBoard | null {
  let board = current
  for (const event of events) {
    if (event.type === 'voteCast') {
      if (!board || board.finishedAt !== null) {
        board = {
          id: `${event.sourceName ?? 'vote'}-${now}`,
          sourceName: event.sourceName,
          choices: event.choices.map((label) => ({ label, candidateId: null, imageUri: null })),
          ballots: [],
          stillToVote: [],
          finishedAt: null,
        }
      }
      // A ballot of objects could list half the battlefield; it grows with what gets votes.
      const known = board.choices.some((c) => c.label === event.choice)
      const last = board.ballots[board.ballots.length - 1]
      board = {
        ...board,
        choices: known ? board.choices : [...board.choices, {
          label: event.choice,
          candidateId: event.candidateId,
          imageUri: (event.candidateId && state.cards[event.candidateId]?.imageUri) || null,
        }],
        ballots: [...board.ballots, { playerId: event.playerId, choice: event.choice, at: Math.max(now, last ? last.at + BALLOT_GAP_MS : 0) }],
        stillToVote: event.stillToVote,
      }
    } else if (event.type === 'votingFinished' && board && board.finishedAt === null) {
      const last = board.ballots[board.ballots.length - 1]
      board = { ...board, stillToVote: [], finishedAt: Math.max(now, last?.at ?? 0) }
    }
  }
  return board
}
