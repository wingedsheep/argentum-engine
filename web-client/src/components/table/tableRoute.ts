/**
 * A game's own address, `/table/<gameSessionId>`, and the one rule for keeping the address bar, this
 * tab's game and the server in step ({@link nextTableStep}).
 *
 * `/table`, not `/game`: everything under `/game` is proxied to the WebSocket endpoint.
 */
import { scenarioToken } from '@/store/playerToken'
import type { GameStore } from '@/store/slices/types'

/** The game `/table/<id>` names, or null on any other path. */
export function tableIdFromPath(pathname: string): string | null {
  const match = /^\/table\/([^/]+)\/?$/.exec(pathname)
  if (!match?.[1]) return null
  try {
    return decodeURIComponent(match[1])
  } catch {
    return match[1]
  }
}

/**
 * The address of a game, or of the home screen for null. In a scenario's tab it keeps the link's
 * `?token=`, so that it opens as the same player in a new tab too.
 */
export function tablePath(gameSessionId: string | null, token: string | null = scenarioToken()): string {
  const path = gameSessionId ? `/table/${encodeURIComponent(gameSessionId)}` : '/'
  return token ? `${path}?token=${encodeURIComponent(token)}` : path
}

/** This tab has one of the player's own games on it, past the point of waiting for an opponent. */
export const hasOwnGame = (
  s: Pick<GameStore, 'sessionId' | 'gameState' | 'mulliganState' | 'waitingForOpponentMulligan'>,
): boolean =>
  s.sessionId != null && (s.gameState != null || s.mulliganState != null || s.waitingForOpponentMulligan)

/** {@link hasOwnGame}, and it isn't over. */
export const isPlaying = (s: Parameters<typeof hasOwnGame>[0] & Pick<GameStore, 'gameOverState'>): boolean =>
  s.gameOverState == null && hasOwnGame(s)

/** {@link isPlaying}, and the game is the player's tournament match rather than another one of theirs. */
export const isPlayingMatch = (s: Parameters<typeof isPlaying>[0] & Pick<GameStore, 'tournamentState'>): boolean =>
  isPlaying(s) && s.sessionId === s.tournamentState?.currentMatchGameSessionId

/** Why a tab at a game's address isn't showing that game. */
export interface TableStatus {
  readonly gameId: string
  /** Asked for; given up to another tab; or over, or never this player's. */
  readonly state: 'opening' | 'elsewhere' | 'unavailable'
}

export interface TableSituation {
  readonly pathname: string
  /** This tab's game, and the one it had when this was last asked. */
  readonly sessionId: string | null
  readonly previousSessionId: string | null
  /** {@link hasOwnGame}. */
  readonly live: boolean
  /** The game this tab already moved to the address of, so Back out of it isn't undone. */
  readonly shownId: string | null
  readonly status: TableStatus | null
  /** Connected and recognized by the server. */
  readonly ready: boolean
}

export type TableStep =
  | { readonly kind: 'show'; readonly gameId: string; readonly navigate: boolean; readonly replace: boolean }
  | { readonly kind: 'leave' }
  | { readonly kind: 'open'; readonly gameId: string }
  | null

/**
 * What a tab does next to keep its address and its game the same:
 *
 * - its game started → go to the game's address, once, and only from the home screen or another game.
 *   Someone in the deckbuilder is told instead of moved. A lobby link is on its way to the home
 *   screen, so it waits for that;
 * - its game is over and was closed → back to the home screen;
 * - its address names another of the player's games → ask the server for that one.
 */
export function nextTableStep(s: TableSituation): TableStep {
  const tableId = tableIdFromPath(s.pathname)
  const status = s.status?.gameId === tableId ? s.status : null
  if (tableId && s.sessionId == null && s.previousSessionId === tableId && !status) return { kind: 'leave' }
  if (s.live && s.sessionId && s.shownId !== s.sessionId) {
    if (/^\/(join|tournament)\//.test(s.pathname)) return null
    const onApp = tableId != null || s.pathname === '/' || s.pathname.startsWith('/play')
    return { kind: 'show', gameId: s.sessionId, navigate: onApp && tableId !== s.sessionId, replace: tableId != null }
  }
  // A game between "created" and its first state is on its way here: don't ask for the old address.
  const settled = s.sessionId == null || s.live
  if (s.ready && settled && tableId && tableId !== s.sessionId && !status) return { kind: 'open', gameId: tableId }
  return null
}
