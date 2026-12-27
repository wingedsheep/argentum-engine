/**
 * Handlers for draft, sealed, and deck building messages.
 */
import type { MessageHandlers } from '@/network/messageHandlers.ts'
import { trackEvent } from '@/utils/analytics.ts'
import { loadDeckState, loadDraftSelections, saveDraftSelections } from '../shared'
import type { SetState, GetState } from './types'

type DraftHandlerKeys =
  | 'onSealedGameCreated' | 'onSealedPoolGenerated' | 'onOpponentDeckSubmitted'
  | 'onWaitingForOpponent' | 'onDeckSubmitted'
  | 'onDraftPackReceived' | 'onDraftPickMade' | 'onDraftPickConfirmed'
  | 'onDraftComplete' | 'onDraftTimerUpdate'
  | 'onWinstonDraftState' | 'onGridDraftState'

export function createDraftHandlers(set: SetState, _get: GetState): Pick<MessageHandlers, DraftHandlerKeys> {
  return {
    onSealedGameCreated: (msg) => {
      set({
        sessionId: msg.sessionId,
        deckBuildingState: {
          phase: 'waiting',
          setCodes: msg.setCodes,
          setNames: msg.setNames,
          cardPool: [],
          basicLands: [],
          deck: [],
          landCounts: {
            Plains: 0,
            Island: 0,
            Swamp: 0,
            Mountain: 0,
            Forest: 0,
          },
          opponentReady: false,
          commander: null,
          secondCommander: null,
          poolPlay: false,
          maxCopiesPerCard: null,
        },
      })
    },

    onSealedPoolGenerated: (msg) => {
      trackEvent('sealed_pool_opened', {
        set_codes: msg.setCodes.join(','),
        set_names: msg.setNames.join(','),
        pool_size: msg.cardPool.length,
      })
      const savedState = loadDeckState()

      set((state) => {
        // Preserve 'submitted' phase if already set, or if tournament state exists (deck must have been submitted)
        const existingPhase = state.deckBuildingState?.phase
        const phase = existingPhase === 'submitted' || state.tournamentState ? 'submitted' : 'building'

        return {
          deckBuildingState: {
            phase,
            setCodes: msg.setCodes,
            setNames: msg.setNames,
            cardPool: msg.cardPool,
            basicLands: msg.basicLands,
            deck: state.deckBuildingState?.deck ?? savedState?.deck ?? [],
            landCounts: state.deckBuildingState?.landCounts ?? savedState?.landCounts ?? {
              Plains: 0,
              Island: 0,
              Swamp: 0,
              Mountain: 0,
              Forest: 0,
            },
            opponentReady: state.deckBuildingState?.opponentReady ?? false,
            commander: state.deckBuildingState?.commander ?? null,
            secondCommander: state.deckBuildingState?.secondCommander ?? null,
            poolPlay: msg.poolPlay ?? false,
            maxCopiesPerCard: msg.maxCopiesPerCard ?? null,
            draftSelections: state.deckBuildingState?.draftSelections ?? loadDraftSelections(),
          },
        }
      })
    },

    onOpponentDeckSubmitted: () => {
      set((state) => ({
        deckBuildingState: state.deckBuildingState
          ? { ...state.deckBuildingState, opponentReady: true }
          : null,
      }))
    },

    onWaitingForOpponent: () => {
      // Already in submitted state
    },

    onDeckSubmitted: () => {
      set((state) => ({
        deckBuildingState: state.deckBuildingState
          ? { ...state.deckBuildingState, phase: 'submitted' }
          : null,
      }))
    },

    onDraftPackReceived: (msg) => {
      set((state) => {
        // With a draft table every seat is refreshed after each pick at the table, so the message
        // may repeat the pack already on screen. Only a new revision brings a new pack.
        const previous = state.lobbyState?.draftState
        const samePack = !!msg.draftTable && previous?.draftTable?.revision === msg.draftTable.revision &&
          previous?.packNumber === msg.packNumber && previous?.pickNumber === msg.pickNumber
        return {
          // A new pack invalidates any "Suggest Pick" scores from the previous pack.
          ...(samePack ? {} : { pickScores: null, recommendedPick: [], aiAssistError: null }),
          lobbyState: state.lobbyState
            ? {
                ...state.lobbyState,
                draftState: {
                  draftTable: msg.draftTable,
                  currentPack: msg.cards,
                  packNumber: msg.packNumber,
                  pickNumber: msg.pickNumber,
                  pickedCards: msg.pickedCards ?? state.lobbyState.draftState?.pickedCards ?? [],
                  timeRemaining: msg.timeRemainingSeconds,
                  passDirection: msg.passDirection,
                  picksPerRound: msg.picksPerRound,
                  queuedPacks: msg.queuedPacks ?? 0,
                  playerPackCounts: state.lobbyState.draftState?.playerPackCounts ?? {},
                  // Reconstruct this round's picks-per-pack from the pack in hand; an empty
                  // pack (waiting / reconnect) keeps the last known value.
                  picksPerPack: msg.draftTable ? null : msg.cards.length > 0
                    ? msg.pickNumber - 1 + Math.ceil(msg.cards.length / Math.max(1, msg.picksPerRound))
                    : state.lobbyState.draftState?.picksPerPack ?? null,
                },
              }
            : null,
        }
      })
    },

    onDraftPickMade: (msg) => {
      set((state) => ({
        lobbyState: state.lobbyState?.draftState
          ? {
              ...state.lobbyState,
              draftState: { ...state.lobbyState.draftState, playerPackCounts: msg.playerPackCounts },
            }
          : state.lobbyState,
      }))
    },

    onDraftPickConfirmed: (msg) => {
      // Add picked cards immediately for instant feedback.
      // The server's authoritative list in DraftPackReceived will replace this.
      set((state) => {
        if (!state.lobbyState?.draftState) return state

        const pickedCards = state.lobbyState.draftState.currentPack.filter((c) =>
          msg.cardNames.includes(c.name)
        )

        return {
          pickScores: null,
          recommendedPick: [],
          aiAssistError: null,
          lobbyState: {
            ...state.lobbyState,
            draftState: {
              ...state.lobbyState.draftState,
              currentPack: [],
              pickedCards: [...state.lobbyState.draftState.pickedCards, ...pickedCards],
            },
          },
        }
      })
    },

    onDraftComplete: (msg) => {
      trackEvent('draft_complete', { picked_cards: msg.pickedCards.length })
      saveDraftSelections(undefined)

      set((state) => ({
        lobbyState: state.lobbyState
          ? { ...state.lobbyState, state: 'DECK_BUILDING', draftState: null, winstonDraftState: null, gridDraftState: null }
          : null,
        deckBuildingState: {
          phase: 'building',
          setCodes: state.lobbyState?.settings.setCodes ?? [],
          setNames: state.lobbyState?.settings.setNames ?? [],
          cardPool: msg.pickedCards,
          basicLands: msg.basicLands,
          deck: [],
          landCounts: { Plains: 0, Island: 0, Swamp: 0, Mountain: 0, Forest: 0 },
          opponentReady: false,
          commander: null,
          secondCommander: null,
          poolPlay: false,
          maxCopiesPerCard: null,
        },
      }))
    },

    onDraftTimerUpdate: (msg) => {
      set((state) => {
        if (!state.lobbyState) return {}
        const lobby = state.lobbyState
        return {
          lobbyState: {
            ...lobby,
            draftState: lobby.draftState
              ? { ...lobby.draftState, timeRemaining: msg.secondsRemaining }
              : lobby.draftState,
            winstonDraftState: lobby.winstonDraftState
              ? { ...lobby.winstonDraftState, timeRemaining: msg.secondsRemaining }
              : lobby.winstonDraftState,
            gridDraftState: lobby.gridDraftState
              ? { ...lobby.gridDraftState, timeRemaining: msg.secondsRemaining }
              : lobby.gridDraftState,
          },
        }
      })
    },

    onWinstonDraftState: (msg) => {
      set((state) => ({
        lobbyState: state.lobbyState
          ? {
              ...state.lobbyState,
              winstonDraftState: {
                isYourTurn: msg.isYourTurn,
                activePlayerName: msg.activePlayerName,
                currentPileIndex: msg.currentPileIndex,
                pileSizes: msg.pileSizes,
                mainDeckRemaining: msg.mainDeckRemaining,
                currentPileCards: msg.currentPileCards,
                pickedCards: msg.pickedCards,
                totalPickedByOpponent: msg.totalPickedByOpponent,
                knownOpponentCards: msg.knownOpponentCards ?? [],
                unknownOpponentCardCount: msg.unknownOpponentCardCount ?? 0,
                lastAction: msg.lastAction,
                timeRemaining: msg.timeRemainingSeconds,
                lastPickedCards: msg.lastPickedCards ?? [],
              },
            }
          : null,
      }))
    },

    onGridDraftState: (msg) => {
      set((state) => ({
        lobbyState: state.lobbyState
          ? {
              ...state.lobbyState,
              gridDraftState: {
                isYourTurn: msg.isYourTurn,
                activePlayerName: msg.activePlayerName,
                grid: msg.grid,
                mainDeckRemaining: msg.mainDeckRemaining,
                pickedCards: msg.pickedCards,
                totalPickedByOthers: msg.totalPickedByOthers,
                pickedCardsByOthers: msg.pickedCardsByOthers ?? {},
                lastPickedCards: msg.lastPickedCards ?? [],
                lastAction: msg.lastAction,
                timeRemaining: msg.timeRemainingSeconds,
                availableSelections: msg.availableSelections,
                playerOrder: msg.playerOrder,
                currentPickerIndex: msg.currentPickerIndex,
                gridNumber: msg.gridNumber,
              },
            }
          : null,
      }))
    },
  }
}
