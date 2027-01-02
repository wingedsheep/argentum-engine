import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { selectGameState, selectViewingPlayerId } from '@/store/selectors.ts'
import type { VoteBoard, VoteChoice } from '@/store/slices/handlers/votes'
import type { EntityId } from '@/types'
import { AvatarArt, hasAvatarArt } from '@/components/profile/AvatarArt'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { sideColor } from '@/styles/seatColors'
import { getCardImageUrl, getScryfallArtCropUrl } from '@/utils/cardImages.ts'
import styles from './VoteBoardUI.module.css'

/** The result stays this long after the last ballot has landed, fading at the very end. */
const RESULT_HOLD_MS = 1900
const FADE_MS = 260

/** A vote in progress: who has voted for what, who is still to vote, and how it came out. */
export function VoteBoardUI() {
  const board = useGameStore((s) => s.voteBoard)
  const inGame = useGameStore((s) => selectGameState(s) !== null)
  // The voter reads the votes so far on the options themselves.
  const voting = useGameStore((s) => s.pendingDecision?.type === 'ChooseOptionDecision' && isBallot(s.voteBoard, s.pendingDecision.options))
  if (!board || !inGame || voting) return null
  return <Board key={board.id} board={board} />
}

/** What a vote, a secret choice or a random draw leads to, held back until its result has been seen. */
export function AfterVote({ children }: { children: React.ReactNode }) {
  const counting = useGameStore((s) => s.tableReveal !== null || (s.voteBoard !== null && s.voteBoard.finishedAt !== null))
  return counting ? null : children
}

const sameChoice = (a: string, b: string) => a.toLowerCase() === b.toLowerCase()

/** True when [options] are this vote's, so the tally belongs on them. */
function isBallot(board: VoteBoard | null, options: readonly string[]): boolean {
  return board !== null && board.finishedAt === null && board.choices.every((c) => options.some((o) => sameChoice(o, c.label)))
}

/** The voters for one of the options of a question, when that question is a ballot. */
export function VotesForOption({ options, option }: { options: readonly string[]; option: string }) {
  const board = useGameStore((s) => s.voteBoard)
  if (!board || !isBallot(board, options)) return null
  const voters = board.ballots.filter((b) => sameChoice(b.choice, option))
  if (voters.length === 0) return null
  return (
    <span className={styles.onOption}>
      {voters.map((b, i) => <Voter key={i} playerId={b.playerId} small />)}
    </span>
  )
}

/** The current time, updated as each of [moments] passes. */
function usePassing(moments: readonly number[]): number {
  const [now, setNow] = useState(() => Date.now())
  const next = moments.filter((at) => at > now).sort((a, b) => a - b)[0]
  useEffect(() => {
    if (next === undefined) return
    const timer = setTimeout(() => setNow(Math.max(Date.now(), next)), Math.max(0, next - Date.now()))
    return () => clearTimeout(timer)
  }, [next])
  return now
}

function Board({ board }: { board: VoteBoard }) {
  const dismiss = useGameStore((s) => s.dismissVoteBoard)
  const panel = useRef<HTMLDivElement>(null)
  const waitedAt = useRef(new Map<EntityId, DOMRect>())
  const gone = board.finishedAt === null ? null : board.finishedAt + RESULT_HOLD_MS
  const now = usePassing([...board.ballots.map((b) => b.at), ...(board.finishedAt ? [board.finishedAt] : []), ...(gone ? [gone - FADE_MS, gone] : [])])

  const over = gone !== null && now >= gone
  useEffect(() => { if (over) dismiss() }, [over, dismiss])

  const closing = board.finishedAt !== null && now >= board.finishedAt
  // The result waits for nobody: a click or a key moves on.
  useEffect(() => {
    if (!closing) return
    window.addEventListener('pointerdown', dismiss)
    window.addEventListener('keydown', dismiss)
    return () => {
      window.removeEventListener('pointerdown', dismiss)
      window.removeEventListener('keydown', dismiss)
    }
  }, [closing, dismiss])

  const landed = board.ballots.filter((b) => b.at <= now)
  const waiting = [...board.ballots.filter((b) => b.at > now).map((b) => b.playerId), ...board.stillToVote]
  const finished = board.finishedAt !== null && now >= board.finishedAt && waiting.length === 0
  const votesFor = (choice: VoteChoice) => landed.filter((b) => b.choice === choice.label)
  const most = Math.max(...board.choices.map((c) => votesFor(c).length))

  // A voter's token travels from the waiting row to the choice they voted for.
  useLayoutEffect(() => {
    const root = panel.current
    if (!root) return
    for (const token of root.querySelectorAll<HTMLElement>('[data-ballot]:not([data-seen])')) {
      token.dataset.seen = 'true'
      const from = waitedAt.current.get(token.dataset.ballot as EntityId)
      if (prefersReducedMotion()) continue
      const to = token.getBoundingClientRect()
      const start = from ? `translate(${from.left - to.left}px, ${from.top - to.top}px)` : 'scale(0.3)'
      token.animate(
        [{ transform: start, opacity: from ? 1 : 0 }, { transform: 'none', opacity: 1 }],
        { duration: 420, easing: 'cubic-bezier(0.3, 0.9, 0.3, 1)' },
      )
    }
    waitedAt.current = new Map(
      [...root.querySelectorAll<HTMLElement>('[data-waiting]')].map((el) => [el.dataset.waiting as EntityId, el.getBoundingClientRect()]),
    )
  })

  return (
    <div ref={panel} className={styles.board} data-leaving={gone !== null && now >= gone - FADE_MS} role="status" data-testid="vote-board">
      {board.sourceName && (
        <div className={styles.source}>
          <img src={getScryfallArtCropUrl(board.sourceName)} alt="" />
          <span>{board.sourceName}</span>
        </div>
      )}
      <div className={styles.choices}>
        {board.choices.map((choice) => {
          const votes = votesFor(choice)
          return (
            <div key={choice.label} className={styles.choice} data-standing={!finished ? 'open' : votes.length === most ? 'most' : 'fewer'}>
              {choice.imageUri && <img className={styles.card} src={getCardImageUrl(choice.label, choice.imageUri)} alt="" />}
              <span key={votes.length} className={styles.count}>{votes.length}</span>
              <span className={styles.label}>{choice.label}</span>
              <span className={styles.voters}>
                {votes.map((b, i) => <Voter key={i} playerId={b.playerId} ballot />)}
              </span>
            </div>
          )
        })}
      </div>
      <div className={styles.waiting} data-empty={waiting.length === 0}>
        {waiting.length > 0 && <>
          <span>Still to vote</span>
          {waiting.map((playerId, i) => <Voter key={i} playerId={playerId} waiting />)}
        </>}
      </div>
    </div>
  )
}

export function Voter({ playerId, small = false, ballot = false, waiting = false }: {
  playerId: EntityId
  small?: boolean
  ballot?: boolean
  waiting?: boolean
}) {
  const name = useGameStore((s) => selectGameState(s)?.players.find((p) => p.playerId === playerId)?.name ?? '')
  const avatar = useGameStore((s) => s.avatarByPlayerId[playerId])
  const color = useGameStore((s) => sideColor(selectGameState(s)?.players ?? [], playerId, selectViewingPlayerId(s)))
  return (
    <span
      className={styles.voter}
      data-small={small}
      title={name}
      aria-label={name}
      {...(ballot ? { 'data-ballot': playerId } : {})}
      {...(waiting ? { 'data-waiting': playerId } : {})}
      style={{ '--seat': color.base, '--seat-bright': color.bright } as React.CSSProperties}
    >
      {hasAvatarArt(avatar) ? <AvatarArt avatar={avatar} /> : name.slice(0, 1).toUpperCase()}
    </span>
  )
}
