import { useLocation } from 'react-router'
import { useGameStore } from '@/store/gameStore'
import { tableIdFromPath } from '@/components/table/tableRoute'

/** Routes that render `App` (the `*` route): the lobby and the home panel, or a game at its own address. */
export function isAppRoute(pathname: string): boolean {
  return pathname === '/' || pathname === '' || tableIdFromPath(pathname) != null
}

/**
 * Whether the player is looking at the home screen: on its route with nothing else up — no lobby,
 * result screen or spectated game. A game in progress has its own address, and stays in the
 * background here. For the layers mounted beside the router
 * (matchmaking, the chat dock) that behave differently there.
 */
export function useHomeVisible(): boolean {
  const { pathname } = useLocation()
  const busy = useGameStore((s) =>
    s.gameOverState != null ||
    s.quickGameLobbyState != null ||
    s.lobbyState != null ||
    s.spectatingState != null,
  )
  return isAppRoute(pathname) && tableIdFromPath(pathname) == null && !busy
}
