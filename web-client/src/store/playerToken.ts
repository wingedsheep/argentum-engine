/**
 * Which player this browser tab is.
 *
 * Normally that is the one in localStorage, shared by every tab. A scenario link (`/?token=…`: a Learn
 * mission, the Scenario Builder) makes the tab it opens in a different player for the length of that
 * game. That player is kept in sessionStorage, so it stays with the tab through a reload or a visit to
 * another page, and never touches the player's other tabs.
 */
const PLAYER_KEY = 'argentum-token'
const SCENARIO_KEY = 'argentum-scenario-token'

/** The player a scenario link in the address bar names. */
function linkedScenarioToken(): string | null {
  // The sign-in link carries a token of another kind.
  if (window.location.pathname?.startsWith('/login')) return null
  return new URLSearchParams(window.location.search).get('token')
}

/** The scenario player this tab is, or null when it is the player themselves. */
export const scenarioToken = (): string | null => sessionStorage.getItem(SCENARIO_KEY)

/** The token of the player this tab is. */
export const playerToken = (): string | null => scenarioToken() ?? localStorage.getItem(PLAYER_KEY)

let visited: string | null = null

/** The page was opened at this address. Only that follows a link: Back to a finished scenario's doesn't. */
export function noteScenarioLink(): void {
  visited = typeof window === 'undefined' || !window.location ? null : linkedScenarioToken()
}
noteScenarioLink()

/** Make this tab the player named by the scenario link it was opened with, if any. */
export function adoptScenarioLink(): void {
  if (visited) sessionStorage.setItem(SCENARIO_KEY, visited)
  visited = null
}

/** Whether the address bar holds the link of the scenario this tab is in. */
export const isScenarioLink = (): boolean => {
  const token = linkedScenarioToken()
  return token != null && token === scenarioToken()
}

/** The server confirmed who this tab is. A scenario's player isn't remembered beyond the tab. */
export function rememberPlayerToken(token: string): void {
  if (!scenarioToken()) localStorage.setItem(PLAYER_KEY, token)
}

/** This tab is the player themselves again. Takes the link out of the address too, or a reload would undo it. */
export function forgetScenario(): void {
  sessionStorage.removeItem(SCENARIO_KEY)
  if (!linkedScenarioToken()) return
  const url = new URL(window.location.href)
  url.searchParams.delete('token')
  window.history.replaceState(window.history.state, '', url.pathname + url.search + url.hash)
}

export function forgetPlayer(): void {
  forgetScenario()
  localStorage.removeItem(PLAYER_KEY)
}
