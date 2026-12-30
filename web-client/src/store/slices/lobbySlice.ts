/**
 * Lobby slice - handles tournament lobbies, spectating, and lobby management.
 */
import type { SupplementaryDecks } from '@/types/supplementaryDecks'
import type { DraftSelections } from '@/types'
import type {
  SliceCreator,
  LobbyState,
  LobbySettingsUpdate,
  TournamentState,
  FfaState,
  SpectatingState,
} from './types'
import type { AiDeckSpec, GameRules, PrintingRef, TournamentFormat, LobbyGameMode } from '@/types'
import {
  createCreateTournamentLobbyMessage,
  createJoinLobbyMessage,
  createStartTournamentLobbyMessage,
  createLeaveLobbyMessage,
  createAddAiToLobbyMessage,
  createRemoveAiFromLobbyMessage,
  createSetLobbyAiDeckMessage,
  createStopLobbyMessage,
  createUpdateLobbySettingsMessage,
  createReadyForNextRoundMessage,
  createSubmitMatchDeckMessage,
  createEditMatchDeckMessage,
  createAddExtraRoundMessage,
  createSubmitSealedDeckMessage,
  createUnsubmitDeckMessage,
  createSpectateGameMessage,
  createStopSpectatingMessage,
  createAddDisconnectTimeMessage,
  createKickPlayerMessage,
} from '@/types'
import { toCardEntries } from '@/store/deckLibrary'
import { trackEvent } from '@/utils/analytics.ts'
import { getWebSocket, clearLobbyId, clearDeckState, loadLobbyId } from './shared'

export interface LobbySliceState {
  lobbyState: LobbyState | null
  tournamentState: TournamentState | null
  ffaState: FfaState | null
  spectatingState: SpectatingState | null
  disconnectedPlayers: Record<string, { playerName: string; secondsRemaining: number; disconnectedAt: number }>
}

export interface LobbySliceActions {
  createTournamentLobby: (setCodes: string[], format?: TournamentFormat, boosterCount?: number, maxPlayers?: number, pickTimeSeconds?: number, isPublic?: boolean, gameMode?: LobbyGameMode, rules?: GameRules, playingForAnte?: boolean) => void
  joinLobby: (lobbyId: string) => void
  startLobby: () => void
  leaveLobby: () => void
  stopLobby: () => void
  /**
   * The omnibus settings message, as one partial bag.
   *
   * Derived from the wire type rather than restated: the hand-written copy this replaces had drifted
   * — it was missing `deckSizeMin`, `allowDuplicates` and `commanderPreset`, all three of which the
   * lobby's Commander rows have been sending for some time.
   *
   * **Send one message, not a field at a time.** `LobbyHandler.handleUpdateLobbySettings` is ordered
   * for a whole bag (its own comments read "apply after format change"), and a `format` change resets
   * `boosterCount`, `picksPerRound` and `chaosBoosters` and recalculates the booster distribution on
   * the way through. Splitting a bag across messages would therefore lose fields, not just be slower.
   */
  pickJumpstartPacks: (firstPackId: string, secondPackId: string) => void
  updateLobbySettings: (settings: LobbySettingsUpdate) => void
  addAiToLobby: () => void
  removeAiFromLobby: (playerId: string) => void
  /** Host picks what one AI seat plays (premade-decks lobbies — elsewhere it builds from its pool). */
  setLobbyAiDeck: (playerId: string, spec: AiDeckSpec) => void
  readyForNextRound: () => void
  submitMatchDeck: (deck: Readonly<Record<string, number>>, playFirst?: boolean, draftSelections?: DraftSelections) => void
  editMatchDeck: () => void
  addExtraRound: () => void
  spectateGame: (gameSessionId: string) => void
  stopSpectating: () => void
  addDisconnectTime: (playerId: string) => void
  kickPlayer: (playerId: string) => void
  setSpectatingState: (state: SpectatingState | null) => void
  leaveTournament: () => void
  /**
   * Submit a deck directly from the lobby (Premade Decks tournament format).
   * For Sealed/Draft, players use the dedicated deckbuilder instead via `submitSealedDeck`.
   */
  submitLobbyDeck: (
    deckList: Record<string, number>,
    commander?: string | null,
    sideboard?: Record<string, number>,
    /** The second commander of a partner pair; ignored without `commander`. */
    secondCommander?: string | null,
    /** The deck's companion (CR 702.139), a sideboard card; null for none. */
    companion?: string | null,
    /** The printings picked for the deck and its commanders, card name → printing. */
    printings?: Readonly<Record<string, PrintingRef>>,
    supplements?: SupplementaryDecks,
  ) => void
  /** Unsubmit (and re-edit) a previously submitted lobby deck. */
  unsubmitLobbyDeck: () => void
}

export type LobbySlice = LobbySliceState & LobbySliceActions

export const createLobbySlice: SliceCreator<LobbySlice> = (set, get) => ({
  // Initial state
  lobbyState: null,
  tournamentState: null,
  ffaState: null,
  spectatingState: null,
  disconnectedPlayers: {},

  // Actions
  createTournamentLobby: (setCodes, format = 'SEALED', boosterCount = 6, maxPlayers = 8, pickTimeSeconds = 45, isPublic = false, gameMode = 'TOURNAMENT', rules = 'STANDARD', playingForAnte = false) => {
    clearDeckState()
    set({ deckBuildingState: null })
    trackEvent('tournament_lobby_created', { set_codes: setCodes, format, booster_count: boosterCount, max_players: maxPlayers, is_public: isPublic, game_mode: gameMode, rules, playing_for_ante: playingForAnte })
    getWebSocket()?.send(createCreateTournamentLobbyMessage(setCodes, format, boosterCount, maxPlayers, pickTimeSeconds, isPublic, gameMode, rules, playingForAnte))
  },

  joinLobby: (lobbyId) => {
    // Only clear deck state when joining a different lobby (preserve on rejoin/reconnect)
    if (loadLobbyId() !== lobbyId) {
      clearDeckState()
      set({ deckBuildingState: null })
    }
    trackEvent('lobby_joined')
    getWebSocket()?.send(createJoinLobbyMessage(lobbyId))
  },

  startLobby: () => {
    const { lobbyState } = get()
    trackEvent('lobby_started', { format: lobbyState?.settings.format })
    getWebSocket()?.send(createStartTournamentLobbyMessage())
  },

  leaveLobby: () => {
    clearDeckState()
    clearLobbyId()
    getWebSocket()?.send(createLeaveLobbyMessage())
    set({ lobbyState: null, deckBuildingState: null, ffaState: null })
  },

  addAiToLobby: () => {
    getWebSocket()?.send(createAddAiToLobbyMessage())
  },

  removeAiFromLobby: (playerId) => {
    getWebSocket()?.send(createRemoveAiFromLobbyMessage(playerId))
  },

  setLobbyAiDeck: (playerId, spec) => {
    getWebSocket()?.send(createSetLobbyAiDeckMessage(playerId, spec))
  },

  stopLobby: () => {
    clearDeckState()
    clearLobbyId()
    getWebSocket()?.send(createStopLobbyMessage())
    set({ lobbyState: null, deckBuildingState: null, ffaState: null })
  },

  pickJumpstartPacks: (firstPackId, secondPackId) => {
    getWebSocket()?.send({ type: 'pickJumpstartPacks', firstPackId, secondPackId })
  },

  updateLobbySettings: (settings) => {
    getWebSocket()?.send(createUpdateLobbySettingsMessage(settings))
  },

  readyForNextRound: () => {
    getWebSocket()?.send(createReadyForNextRoundMessage())
  },

  submitMatchDeck: (deck, playFirst, draftSelections) => {
    getWebSocket()?.send(createSubmitMatchDeckMessage(deck, playFirst, draftSelections))
  },

  editMatchDeck: () => {
    getWebSocket()?.send(createEditMatchDeckMessage())
  },

  addExtraRound: () => {
    getWebSocket()?.send(createAddExtraRoundMessage())
  },

  spectateGame: (gameSessionId) => {
    getWebSocket()?.send(createSpectateGameMessage(gameSessionId))
  },

  stopSpectating: () => {
    getWebSocket()?.send(createStopSpectatingMessage())
  },

  addDisconnectTime: (playerId) => {
    getWebSocket()?.send(createAddDisconnectTimeMessage(playerId))
  },

  kickPlayer: (playerId) => {
    getWebSocket()?.send(createKickPlayerMessage(playerId))
  },

  setSpectatingState: (state) => {
    set({ spectatingState: state })
  },

  submitLobbyDeck: (deckList, commander, sideboard, secondCommander, companion, printings = {}, supplements) => {
    trackEvent('premade_deck_submitted', {
      deck_size: Object.values(deckList).reduce((a, b) => a + b, 0),
      has_commander: !!commander,
    })
    getWebSocket()?.send(
      createSubmitSealedDeckMessage(
        deckList,
        commander,
        toCardEntries(deckList, printings),
        commander ? printings[commander] : undefined,
        sideboard,
        secondCommander,
        secondCommander ? printings[secondCommander] : undefined,
        companion,
        undefined, // draft selections
        supplements,
      ),
    )
  },

  unsubmitLobbyDeck: () => {
    getWebSocket()?.send(createUnsubmitDeckMessage())
  },

  leaveTournament: () => {
    getWebSocket()?.send(createLeaveLobbyMessage())
    clearLobbyId()
    clearDeckState()
    set({
      sessionId: null,
      opponentName: null,
      gameState: null,
      legalActions: [],
      pendingDecision: null,
      mulliganState: null,
      waitingForOpponentMulligan: false,
      selectedCardId: null,
      targetingState: null,
      combatState: null,
      xSelectionState: null,
      convokeSelectionState: null,
      tapForGenericSelectionState: null,
      decisionSelectionState: null,
      damageDistributionState: null,
      hoveredCardId: null,
      isCardHeld: false,
      draggingBlockerId: null,
      draggingCardId: null,
      revealedHandCardIds: null,
      revealedCardsInfo: null,
      fullControl: false,
      nextStopPoint: null,
          eventLog: [],
      gameOverState: null,
      lastError: null,
      deckBuildingState: null,
      lobbyState: null,
      tournamentState: null,
      ffaState: null,
      spectatingState: null,
    })
  },
})
