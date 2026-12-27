package com.wingedsheep.gameserver.handler

import com.wingedsheep.gameserver.handler.ConnectionHandler.Companion.cardToSealedCardInfo
import com.wingedsheep.gameserver.lobby.LobbyState
import com.wingedsheep.gameserver.lobby.PickResult
import com.wingedsheep.gameserver.lobby.TournamentLobby
import com.wingedsheep.gameserver.protocol.ErrorCode
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.sdk.model.EntityId
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.socket.WebSocketSession

@Component
class BoosterDraftHandler(
    private val ctx: LobbySharedContext
) {
    private val logger = LoggerFactory.getLogger(BoosterDraftHandler::class.java)

    /** Callback invoked when draft completes — set by LobbyHandler to trigger AI deck building. */
    @Volatile var onDraftComplete: ((TournamentLobby) -> Unit)? = null

    fun handleMakePick(session: WebSocketSession, message: ClientMessage.MakePick) {
        val token = ctx.sessionRegistry.getTokenByWsId(session.id)
        val identity = token?.let { ctx.sessionRegistry.getIdentityByToken(it) }
        if (identity == null) {
            ctx.sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val lobbyId = identity.currentLobbyId
        if (lobbyId == null) {
            ctx.sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby")
            return
        }

        val lobby = ctx.lobbyRepository.findLobbyById(lobbyId)
        if (lobby == null) {
            ctx.sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Lobby not found")
            return
        }

        if (lobby.state != LobbyState.DRAFTING) {
            ctx.sender.sendError(session, ErrorCode.INVALID_ACTION, "Not in drafting phase")
            return
        }

        synchronized(lobby.draftLock) {
            val result = lobby.makePick(identity.playerId, message.cardNames, message.draftAction, message.revision)
            when (result) {
                is PickResult.Success -> {
                    processPickResult(lobby, identity.playerId, identity, result)
                }
                is PickResult.Error -> {
                    ctx.sender.sendError(session, ErrorCode.INVALID_ACTION, result.message)
                }
            }
        }
    }

    /**
     * Give up a draft seat, which then plays itself. A seat someone can still return to is kept
     * after the draft unless the departure is [permanent]. Returns false when this lobby has no
     * seat to keep, and the player should be removed the ordinary way.
     */
    fun vacateSeat(lobby: TournamentLobby, playerId: EntityId, permanent: Boolean): Boolean =
        synchronized(lobby.draftLock) {
            val identity = lobby.players[playerId]?.identity ?: return false
            val result = lobby.vacateDraftSeat(playerId, permanent) ?: return false
            cancelPlayerTimer(lobby, playerId)
            processPickResult(lobby, playerId, identity, result)
            true
        }

    /**
     * Shared post-pick processing for both human and AI picks.
     * Sends confirmations, broadcasts pick status, delivers new packs to recipients,
     * and handles round/draft completion.
     *
     * MUST be called inside synchronized(lobby.draftLock).
     */
    fun processPickResult(
        lobby: TournamentLobby,
        pickerId: EntityId,
        pickerIdentity: PlayerIdentity,
        result: PickResult.Success
    ) {
        val pickedNames = result.pickedCards.map { it.name }
        logger.info("Player ${pickerIdentity.playerName} picked ${pickedNames.joinToString(", ")} (${result.totalPicked} total)")

        // Send pick confirmation to the picker
        val pickerWs = pickerIdentity.webSocketSession
        if (lobby.draftTable == null && pickerWs != null && pickerWs.isOpen) {
            ctx.sender.send(pickerWs, ServerMessage.DraftPickConfirmed(
                cardNames = pickedNames,
                totalPicked = result.totalPicked
            ))
        }

        // Broadcast pick made with pack counts to all players
        broadcastDraftPickMade(lobby, pickerIdentity, result.playerPackCounts)

        if (result.draftComplete) {
            // Draft finished — cancel all timers and send completion messages
            lobby.cancelAllPlayerTimers()

            logger.info("Draft complete for lobby ${lobby.lobbyId}, transitioning to deck building")

            val basicLandInfos = lobby.basicLands.values.map { cardToSealedCardInfo(it) }
            lobby.players.forEach { (id, playerState) ->
                if (lobby.isSeatVacant(id)) return@forEach
                val poolInfos = playerState.cardPool.map { cardToSealedCardInfo(it) }
                val ws = playerState.identity.webSocketSession
                if (ws != null && ws.isOpen) {
                    ctx.sender.send(ws, ServerMessage.DraftComplete(
                        pickedCards = poolInfos,
                        basicLands = basicLandInfos
                    ))
                }
            }

            ctx.broadcastLobbyUpdate(lobby)
            ctx.lobbyRepository.saveLobby(lobby)
            onDraftComplete?.invoke(lobby)
            return
        }

        if (lobby.draftTable != null) {
            // A color choice or offer can belong to an idle seat. Always refresh human views,
            // including the pool after an exchange, but issue a single AI request per pack.
            cancelPlayerTimer(lobby, pickerId)
            val choosing = lobby.draftTable!!.chooser
            for (id in lobby.players.keys) {
                updateTableTimer(lobby, id)
                sendTable(lobby, id)
            }
            lobby.timedChooser = choosing
            ctx.lobbyRepository.saveLobby(lobby)
            return
        }

        if (result.newPackRound) {
            // New pack round — cancel all timers, broadcast fresh packs, start per-player timers
            lobby.cancelAllPlayerTimers()
            broadcastDraftPacks(lobby)
            startAllPlayerTimers(lobby)
            ctx.lobbyRepository.saveLobby(lobby)
            return
        }

        // Cancel picker's timer (they just picked)
        cancelPlayerTimer(lobby, pickerId)

        // Send new pack to recipient if they were idle and got one directly, start their timer
        if (result.recipientGotNewPack && result.passedToPlayerId != null) {
            sendPackToPlayer(lobby, result.passedToPlayerId)
            startPlayerTimer(lobby, result.passedToPlayerId)
        }

        // Send next queued pack to the picker if they dequeued one, start their timer
        if (result.pickerGotNewPack) {
            sendPackToPlayer(lobby, pickerId)
            startPlayerTimer(lobby, pickerId)
        }

        ctx.lobbyRepository.saveLobby(lobby)
    }

    /**
     * Send a DraftPackReceived message to a specific player for their current pack.
     */
    private fun sendPackToPlayer(lobby: TournamentLobby, playerId: EntityId) {
        val playerState = lobby.players[playerId] ?: return
        val pack = playerState.currentPack ?: return
        val ws = playerState.identity.webSocketSession ?: return
        if (!ws.isOpen) return

        // Derive pick number from this player's pool growth since the round started —
        // booster sizes vary by strategy (15-card classic, 13-card Play Booster, 20-card commander).
        val pickNumber = (playerState.cardPool.size - playerState.poolSizeAtRoundStart) / lobby.picksPerRound + 1
        val timeRemaining = if (lobby.hasPickTimer) lobby.playerTimeRemaining[playerId] ?: lobby.pickTimeSeconds else null

        ctx.sender.send(ws, ServerMessage.DraftPackReceived(
            packNumber = lobby.currentPackNumber,
            pickNumber = pickNumber,
            cards = pack.map { cardToSealedCardInfo(it) },
            timeRemainingSeconds = timeRemaining,
            passDirection = lobby.getPassDirection().name,
            picksPerRound = minOf(lobby.picksPerRound, pack.size),
            pickedCards = playerState.cardPool.map { cardToSealedCardInfo(it) },
            queuedPacks = playerState.packQueue.size,
            podSize = lobby.players.size
        ))
    }

    private fun sendTable(lobby: TournamentLobby, id: EntityId, reconnect: WebSocketSession? = null) {
        val table = lobby.draftTable ?: return
        val player = lobby.players.getValue(id)
        if (reconnect == null && table.isAway(id)) return
        val ws = reconnect ?: player.identity.webSocketSession ?: return
        if (!ws.isOpen) return
        val seat = table.seat(id)
        val hasPack = player.currentPack != null && !table.passing(id)
        val canPick = table.chooser == null && hasPack
        if (player.identity.isAi) {
            if (!canPick) {
                seat.sentToBot = null
                return
            }
            if (seat.sentToBot == seat.revision && reconnect == null) return
            seat.sentToBot = seat.revision
        }
        // Never expose an Archdemon pack to the client, even on reconnect. Everyone else can go on
        // reading their pack while another seat answers a draft card.
        val visible = if (hasPack && table.chooser != id && !table.blind(id)) player.currentPack.orEmpty() else emptyList()
        ctx.sender.send(ws, ServerMessage.DraftPackReceived(
            packNumber = lobby.currentPackNumber,
            pickNumber = seat.count + 1,
            cards = visible.map { cardToSealedCardInfo(it) },
            timeRemainingSeconds = when {
                !lobby.hasPickTimer || !(hasPack || table.chooser == id) -> null
                canPick || table.chooser == id -> lobby.playerTimeRemaining[id] ?: lobby.pickTimeSeconds
                else -> lobby.pausedPickTime[id] ?: lobby.pickTimeSeconds
            },
            passDirection = lobby.getPassDirection().name,
            picksPerRound = table.pickCount(lobby, id).coerceAtLeast(1),
            pickedCards = player.cardPool.map { cardToSealedCardInfo(it) },
            queuedPacks = player.packQueue.size,
            podSize = lobby.players.size,
            draftTable = table.view(lobby, id)
        ))
    }

    fun broadcastDraftPacks(lobby: TournamentLobby) {
        if (lobby.draftTable != null) {
            lobby.players.keys.forEach { sendTable(lobby, it) }
            return
        }
        lobby.players.forEach { (playerId, playerState) ->
            val ws = playerState.identity.webSocketSession
            val pack = playerState.currentPack
            if (ws != null && ws.isOpen && pack != null) {
                ctx.sender.send(ws, ServerMessage.DraftPackReceived(
                    packNumber = lobby.currentPackNumber,
                    pickNumber = 1,  // Fresh pack round always starts at pick 1
                    cards = pack.map { cardToSealedCardInfo(it) },
                    timeRemainingSeconds = lobby.pickTimeSeconds.takeIf { lobby.hasPickTimer },
                    passDirection = lobby.getPassDirection().name,
                    picksPerRound = minOf(lobby.picksPerRound, pack.size),
                    pickedCards = playerState.cardPool.map { cardToSealedCardInfo(it) },
                    queuedPacks = playerState.packQueue.size,
                    podSize = lobby.players.size
                ))
            }
        }
    }

    private fun broadcastDraftPickMade(lobby: TournamentLobby, picker: PlayerIdentity, playerPackCounts: Map<String, Int>) {
        val message = ServerMessage.DraftPickMade(
            playerId = picker.playerId.value,
            playerName = picker.playerName,
            playerPackCounts = playerPackCounts
        )

        lobby.players.forEach { (id, playerState) ->
            if (lobby.isSeatVacant(id)) return@forEach
            val ws = playerState.identity.webSocketSession
            if (ws != null && ws.isOpen) {
                ctx.sender.send(ws, message)
            }
        }
    }

    /**
     * Start per-player timers for all players who have a pack.
     */
    fun startAllPlayerTimers(lobby: TournamentLobby) {
        lobby.cancelAllPlayerTimers()
        for ((playerId, playerState) in lobby.players) {
            if (lobby.draftTable?.chooser?.let { it == playerId } ?: (playerState.currentPack != null)) {
                startPlayerTimer(lobby, playerId)
            }
        }
    }

    /**
     * Start a per-player pick timer. When it expires, auto-pick for this player only.
     */
    private fun startPlayerTimer(lobby: TournamentLobby, playerId: EntityId, seconds: Int = lobby.pickTimeSeconds) {
        cancelPlayerTimer(lobby, playerId)
        // No time limit: never start a job, so the pick is never auto-made for the player.
        if (!lobby.hasPickTimer) return
        lobby.playerTimeRemaining[playerId] = seconds

        val job = ctx.draftScope.launch {
            var remaining = seconds

            while (remaining > 0 && isActive) {
                delay(1000)
                remaining--
                lobby.playerTimeRemaining[playerId] = remaining

                ctx.sendTimerUpdateToPlayer(lobby, playerId, remaining)
            }

            if (isActive && lobby.state == LobbyState.DRAFTING) {
                autoPickForPlayer(lobby, playerId)
            }
        }
        lobby.playerTimerJobs[playerId] = job
    }

    private fun cancelPlayerTimer(lobby: TournamentLobby, playerId: EntityId) {
        lobby.playerTimerJobs.remove(playerId)?.cancel()
        lobby.playerTimeRemaining.remove(playerId)
    }

    /**
     * Run the timer that fits [playerId]'s part at the draft table: a fresh one to answer a draft
     * card, or the pick timer, which stands still while anyone else is answering.
     */
    private fun updateTableTimer(lobby: TournamentLobby, playerId: EntityId) {
        val table = lobby.draftTable ?: return
        val running = playerId in lobby.playerTimerJobs.keys
        val picking = lobby.players[playerId]?.currentPack != null && !table.passing(playerId) && !table.isAway(playerId)
        if (table.chooser == playerId) {
            if (running && lobby.timedChooser == playerId) return
            if (running) pausePickTimer(lobby, playerId)
            startPlayerTimer(lobby, playerId)
        } else if (!picking) {
            cancelPlayerTimer(lobby, playerId)
            lobby.pausedPickTime.remove(playerId)
        } else if (table.chooser != null) {
            if (running) pausePickTimer(lobby, playerId)
        } else if (!running) {
            startPlayerTimer(lobby, playerId, lobby.pausedPickTime.remove(playerId) ?: lobby.pickTimeSeconds)
        }
    }

    private fun pausePickTimer(lobby: TournamentLobby, playerId: EntityId) {
        val remaining = lobby.playerTimeRemaining[playerId]
        cancelPlayerTimer(lobby, playerId)
        if (remaining != null) lobby.pausedPickTime[playerId] = remaining.coerceAtLeast(1)
    }

    private fun autoPickForPlayer(lobby: TournamentLobby, playerId: EntityId) {
        synchronized(lobby.draftLock) {
            val playerState = lobby.players[playerId] ?: return
            if (playerState.currentPack == null && lobby.draftTable?.chooser != playerId) return
            val identity = playerState.identity
            val result = lobby.autoPickFirstCards(playerId)
            if (result is PickResult.Success) {
                logger.info("Auto-picked ${result.pickedCards.map { it.name }.joinToString(", ")} for player ${identity.playerName} (timeout)")
                processPickResult(lobby, playerId, identity, result)
            }
        }
    }

    /**
     * Send draft reconnection state to a reconnecting player.
     */
    fun sendDraftReconnectionState(session: WebSocketSession, lobby: TournamentLobby, identity: PlayerIdentity) {
        val playerState = lobby.players[identity.playerId] ?: return
        val pack = playerState.currentPack

        if (lobby.draftTable != null) {
            synchronized(lobby.draftLock) {
                sendTable(lobby, identity.playerId, session)
                ctx.sender.send(session, ServerMessage.DraftPickMade(
                    identity.playerId.value, identity.playerName, lobby.getPlayerPackCounts()
                ))
            }
            return
        }

        // Always send DraftPackReceived so the client creates draftState.
        // If the player has no current pack (waiting), send an empty pack.
        val pickNumber = if (pack != null) {
            (playerState.cardPool.size - playerState.poolSizeAtRoundStart) / lobby.picksPerRound + 1
        } else {
            1
        }

        ctx.sender.send(session, ServerMessage.DraftPackReceived(
            packNumber = lobby.currentPackNumber,
            pickNumber = pickNumber,
            cards = pack?.map { cardToSealedCardInfo(it) } ?: emptyList(),
            timeRemainingSeconds = if (lobby.hasPickTimer) lobby.playerTimeRemaining[identity.playerId] ?: lobby.pickTimeSeconds else null,
            passDirection = lobby.getPassDirection().name,
            picksPerRound = if (pack != null) minOf(lobby.picksPerRound, pack.size) else lobby.picksPerRound,
            pickedCards = playerState.cardPool.map { cardToSealedCardInfo(it) },
            queuedPacks = playerState.packQueue.size,
            podSize = lobby.players.size
        ))

        // Also send current pack counts so reconnected player sees the draft table state
        val packCounts = lobby.getPlayerPackCounts()
        if (packCounts.isNotEmpty()) {
            ctx.sender.send(session, ServerMessage.DraftPickMade(
                playerId = identity.playerId.value,
                playerName = identity.playerName,
                playerPackCounts = packCounts
            ))
        }
    }
}
