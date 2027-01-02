/**
 * Handlers for spectating, combat UI, and disconnect messages.
 */
import type { MessageHandlers } from '@/network/messageHandlers.ts'
import { animationsOff } from '@/store/preferencesStore'
import { keepAttackerPreview, keepBlockerPreview } from './combatPreview'
import { isPlaying, isPlayingMatch } from '@/components/table/tableRoute'
import type { SetState, GetState } from './types'

type SpectatingHandlerKeys =
  | 'onActiveMatches' | 'onSpectatorStateUpdate' | 'onSpectatingStarted' | 'onSpectatingStopped'
  | 'onSpectatorCountChanged'
  | 'onOpponentAttackerTargets' | 'onOpponentBlockerAssignments'
  | 'onOpponentDisconnected' | 'onOpponentReconnected'
  | 'onTournamentPlayerDisconnected' | 'onTournamentPlayerReconnected'

export function createSpectatingHandlers(set: SetState, get: GetState): Pick<MessageHandlers, SpectatingHandlerKeys> {
  return {
    onActiveMatches: (msg) => {
      set((state) => {
        // Don't clear game state if we're in an active game (no gameOverState yet)
        const inActiveGame = isPlaying(state)
        return {
          tournamentState: state.tournamentState
            ? {
                ...state.tournamentState,
                activeMatches: msg.matches,
                standings: msg.standings,
                ...(isPlayingMatch(state) ? {} : {
                  currentMatchGameSessionId: null,
                  currentMatchOpponentName: null,
                }),
              }
            : null,
          // Preserve game state while in an active game or game-over banner is showing
          ...(inActiveGame ? {} : {
            gameState: state.gameOverState ? state.gameState : null,
            mulliganState: null,
            waitingForOpponentMulligan: false,
            legalActions: [],
          }),
        }
      })
    },

    onSpectatorStateUpdate: (msg) => {
      const { spectatingState: prevState, addDamageAnimation, sessionId } = get()

      // Ignore spectator updates if we're in an active game
      if (sessionId) return

      // Stamp the seat → team map from the roster (once). Team membership only rides in the
      // seat roster, so without this a spectator never knows the game is a team game (2HG /
      // Team vs. Team) — the team-grouped rail, ally treatment, and team-split layout all read it.
      if (Object.keys(get().teamByPlayerId).length === 0 && msg.players?.some((p) => p.teamIndex != null)) {
        const teams: Record<string, number> = {}
        for (const p of msg.players) if (p.teamIndex != null) teams[p.playerId] = p.teamIndex
        get().setSeatTeams(teams, msg.players.some((p) => p.teamSharedLife))
      }
      if (msg.players && Object.keys(get().avatarByPlayerId).length === 0) get().setSeatAvatars(msg.players)

      if (msg.gameState && prevState?.gameState && !animationsOff()) {
        const prevPlayers = prevState.gameState.players
        const newPlayers = msg.gameState.players

        for (const newPlayer of newPlayers) {
          const prevPlayer = prevPlayers.find(p => p.playerId === newPlayer.playerId)
          if (prevPlayer && prevPlayer.life !== newPlayer.life) {
            const diff = newPlayer.life - prevPlayer.life
            addDamageAnimation({
              id: `spectator-life-${newPlayer.playerId}-${Date.now()}`,
              targetId: newPlayer.playerId,
              targetIsPlayer: true,
              amount: Math.abs(diff),
              isLifeGain: diff > 0,
              startTime: Date.now(),
            })
          }
        }
      }

      // The spectator stream carries the full client state, so the declaration step bounds the
      // preview exactly as it does for players. A stream without it drops the preview rather
      // than keeping it — a missing arrow is a nicety lost, a stuck one is the bug.
      const spectatorStep = msg.gameState?.currentStep ?? null

      set((state) => ({
        spectatingState: {
          gameSessionId: msg.gameSessionId,
          gameState: msg.gameState ?? null,
          player1Id: msg.player1Id ?? null,
          player2Id: msg.player2Id ?? null,
          player1Name: msg.player1Name ?? msg.player1.playerName,
          player2Name: msg.player2Name ?? msg.player2.playerName,
          player1: msg.player1,
          player2: msg.player2,
          currentPhase: msg.currentPhase,
          activePlayerId: msg.activePlayerId,
          priorityPlayerId: msg.priorityPlayerId,
          combat: msg.combat,
          decisionStatus: msg.decisionStatus ?? null,
          // A result already reported for this game outlives any straggling state update.
          gameOver: state.spectatingState?.gameSessionId === msg.gameSessionId ? state.spectatingState.gameOver ?? null : null,
        },
        opponentAttackerTargets: keepAttackerPreview(spectatorStep, msg.combat != null)
          ? state.opponentAttackerTargets
          : null,
        opponentBlockerAssignments: keepBlockerPreview(
          spectatorStep,
          msg.combat != null,
          msg.combat?.attackers?.some(a => a.isBlocked === true || a.blockedBy.length > 0) ?? false,
        )
          ? state.opponentBlockerAssignments
          : null,
      }))
    },

    onSpectatingStarted: (msg) => {
      set({
        spectatingState: {
          gameSessionId: msg.gameSessionId,
          gameState: null,
          player1Id: null,
          player2Id: null,
          player1Name: msg.player1Name,
          player2Name: msg.player2Name,
          player1: null,
          player2: null,
          currentPhase: null,
          activePlayerId: null,
          priorityPlayerId: null,
          combat: null,
          decisionStatus: null,
        },
      })
    },

    onSpectatingStopped: () => {
      set({ spectatingState: null })
      // Leaving the stream: drop the stamped team map and portraits so the next spectate (stamped
      // only while the map is empty) starts clean.
      get().setSeatTeams({})
      get().setSeatAvatars([])
    },

    onSpectatorCountChanged: (msg) => {
      set({
        spectatorCount: msg.count,
        spectatorNames: msg.spectatorNames ?? [],
      })
    },

    onOpponentAttackerTargets: (msg) => {
      set({ opponentAttackerTargets: { selectedAttackers: msg.selectedAttackers, attackerTargets: msg.attackerTargets } })
    },

    onOpponentBlockerAssignments: (msg) => {
      set({ opponentBlockerAssignments: msg.assignments })
    },

    onOpponentDisconnected: (msg) => {
      set({ opponentAwayUntil: Date.now() + msg.secondsRemaining * 1000 })
    },

    onOpponentReconnected: () => {
      set({ opponentAwayUntil: null })
    },

    onTournamentPlayerDisconnected: (msg) => {
      set((state) => ({
        disconnectedPlayers: {
          ...state.disconnectedPlayers,
          [msg.playerId]: {
            playerName: msg.playerName,
            secondsRemaining: msg.secondsRemaining,
            disconnectedAt: Date.now(),
          },
        },
      }))
    },

    onTournamentPlayerReconnected: (msg) => {
      set((state) => {
        const { [msg.playerId]: _, ...rest } = state.disconnectedPlayers
        return { disconnectedPlayers: rest }
      })
    },
  }
}
