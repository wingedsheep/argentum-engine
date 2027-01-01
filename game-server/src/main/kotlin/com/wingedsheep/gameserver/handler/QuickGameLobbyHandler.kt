package com.wingedsheep.gameserver.handler

import com.wingedsheep.gameserver.deck.SupplementaryDecks
import com.wingedsheep.gameserver.lobby.CommanderVariant
import com.wingedsheep.ai.engine.SealedDeckGenerator
import com.wingedsheep.ai.engine.deck.GeneratedDeck
import com.wingedsheep.gameserver.ai.AiGameManager
import com.wingedsheep.gameserver.ai.RandomDeckResolver
import com.wingedsheep.gameserver.config.GameProperties
import com.wingedsheep.gameserver.deck.DeckValidator
import com.wingedsheep.gameserver.deck.EasterEggDeckInjector
import com.wingedsheep.gameserver.deck.SideboardSanitizer
import com.wingedsheep.gameserver.lobby.AiDeckSpec
import com.wingedsheep.gameserver.lobby.AiDeckSpecView
import com.wingedsheep.gameserver.lobby.MomirBasicSetup
import com.wingedsheep.gameserver.lobby.QuickGameLobby
import com.wingedsheep.gameserver.lobby.QuickGameLobbyPlayer
import com.wingedsheep.gameserver.lobby.QuickGameLobbyRepository
import com.wingedsheep.gameserver.matchmaking.MatchmakingMode
import com.wingedsheep.gameserver.matchmaking.QueueKey
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.deck.DeckPrintings
import com.wingedsheep.gameserver.protocol.DeckRequestConverter
import com.wingedsheep.gameserver.protocol.ErrorCode
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.repository.GameRepository
import com.wingedsheep.gameserver.repository.LobbyRepository
import com.wingedsheep.gameserver.session.GameSession
import com.wingedsheep.gameserver.session.PlayerSession
import com.wingedsheep.gameserver.session.SessionRegistry
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.core.DeckFormat
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.model.Deck
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.socket.WebSocketSession

/**
 * Lifecycle handler for the Quick Game lobby — the staging area users see between picking
 * "Quick Game" on the home screen and the actual match start. Replaces the old in-place
 * `waitingGameSession: @Volatile` field on [GamePlayHandler] with proper per-lobby locking
 * via [QuickGameLobbyRepository].
 *
 * Responsibilities:
 *  - Create / join / leave a lobby.
 *  - Accept and validate per-player deck submissions (server-authoritative validation via
 *    [DeckValidator]; an empty deck list is accepted and means "use the random sealed pool").
 *  - Track ready state per player.
 *  - When all players in the lobby are ready, hand off to [GamePlayHandler.startQuickGameFromLobby]
 *    which builds the [GameSession], wires AI if needed, and sends `GameStarted`.
 *
 * An AI can fill or leave the ordinary 1v1 opponent seat and is auto-ready while present. The
 * create-time `vsAi` shortcut uses that same state for the wizard's fast solo path.
 */
@Component
class QuickGameLobbyHandler(
    private val sessionRegistry: SessionRegistry,
    private val lobbyRepository: QuickGameLobbyRepository,
    private val tournamentLobbyRepository: LobbyRepository,
    private val gameRepository: GameRepository,
    private val sender: MessageSender,
    private val cardRegistry: CardRegistry,
    private val printingRegistry: com.wingedsheep.engine.registry.PrintingRegistry,
    private val tokenArtRegistry: com.wingedsheep.engine.registry.TokenArtRegistry,
    private val deckValidator: DeckValidator,
    private val deckGenerator: SealedDeckGenerator,
    private val gameProperties: GameProperties,
    private val aiGameManager: AiGameManager,
    private val randomDeckResolver: RandomDeckResolver,
    private val boosterGenerator: com.wingedsheep.engine.limited.BoosterGenerator,
    private val gamePlayHandler: GamePlayHandler,
    private val rematchRecipes: com.wingedsheep.gameserver.social.RematchRecipes,
) {
    private val logger = LoggerFactory.getLogger(QuickGameLobbyHandler::class.java)

    /**
     * Optional delegate for tournament lobby joins. Wired by [GameWebSocketHandler.wireCallbacks]
     * so that a code typed in the home-screen "Join" field can land in either a quick-game lobby
     * or a tournament lobby without the user having to know which is which.
     */
    var joinTournamentLobbyCallback: ((WebSocketSession, ClientMessage.JoinLobby) -> Unit)? = null

    fun handle(session: WebSocketSession, message: ClientMessage) {
        when (message) {
            is ClientMessage.CreateQuickGameLobby -> handleCreate(session, message)
            is ClientMessage.JoinQuickGameLobby -> handleJoin(session, message)
            is ClientMessage.LeaveQuickGameLobby -> handleLeave(session)
            is ClientMessage.SubmitQuickGameLobbyDeck -> handleSubmitDeck(session, message)
            is ClientMessage.SetQuickGameLobbyReady -> handleSetReady(session, message)
            is ClientMessage.SetQuickGameLobbySetCode -> handleSetSetCode(session, message)
            is ClientMessage.SetQuickGameLobbyPublic -> handleSetPublic(session, message)
            is ClientMessage.SetQuickGameLobbyRanked -> handleSetRanked(session, message)
            is ClientMessage.SetQuickGameLobbyAnte -> handleSetAnte(session, message)
            is ClientMessage.SetQuickGameCommanderVariant -> handleVariant(session, message.variant)
            is ClientMessage.SetQuickGameFreeMulligans -> handleFreeMulligans(session, message.count)
            is ClientMessage.SetQuickGameLobbyFormat -> handleSetFormat(session, message)
            is ClientMessage.SetQuickGameAiDeck -> handleSetAiDeck(session, message)
            is ClientMessage.AddQuickGameAi -> handleAddAi(session)
            is ClientMessage.RemoveQuickGameAi -> handleRemoveAi(session)
            else -> {}
        }
    }

    private fun handleAddAi(session: WebSocketSession) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val host = current.players.firstOrNull { !it.isAi }
            if (host?.playerId != playerSession.playerId) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host can add an AI player")
                return@withLock
            }
            if (!aiGameManager.isEnabled) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "AI opponent is not enabled on this server")
                return@withLock
            }
            if (current.twoHeadedGiant || current.matchmade || current.players.size != 1) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "The opponent seat is not available")
                return@withLock
            }
            current.players += QuickGameLobbyPlayer(
                playerId = com.wingedsheep.sdk.model.EntityId("ai-pending-${current.lobbyId}"),
                playerName = "AI Opponent",
                isAi = true,
                ready = true,
            )
            current.vsAi = true
            current.isPublic = false
            current.ranked = false
            broadcastState(current)
        }
    }

    private fun handleRemoveAi(session: WebSocketSession) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val host = current.players.firstOrNull { !it.isAi }
            if (host?.playerId != playerSession.playerId) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host can remove the AI player")
                return@withLock
            }
            if (!current.players.removeIf { it.isAi }) return@withLock
            current.vsAi = false
            broadcastState(current)
        }
    }

    /**
     * Host picks what the AI opponent plays (see [AiDeckSpec]).
     *
     * A [AiDeckSpec.Fixed] list is validated here, against the lobby's current format, so an
     * illegal choice is refused at the point the host makes it rather than silently seating an
     * illegal deck. [AiDeckSpec.Sets] only checks that the codes exist — whether the resulting pool
     * can carry a deck is the resolver's problem at game start, and it falls back rather than fails.
     */
    private fun handleSetAiDeck(session: WebSocketSession, message: ClientMessage.SetQuickGameAiDeck) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            if (!current.vsAi) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "This lobby has no AI opponent")
                return@withLock
            }
            val host = current.players.firstOrNull { !it.isAi }
            if (host?.playerId != playerSession.playerId) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host can choose the AI's deck")
                return@withLock
            }
            when (val spec = message.spec) {
                is AiDeckSpec.Fixed -> {
                    if (spec.deckList.isEmpty()) {
                        sender.sendError(session, ErrorCode.INVALID_ACTION, "The AI's deck is empty")
                        return@withLock
                    }
                    val result = validateAiDeck(spec, current.format)
                    if (!result.valid) {
                        val reason = result.errors.firstOrNull()?.message ?: "Deck is not legal"
                        sender.sendError(session, ErrorCode.INVALID_ACTION, "AI deck rejected: $reason")
                        return@withLock
                    }
                }
                is AiDeckSpec.Sets -> {
                    val unknown = spec.setCodes.filterNot { it in boosterGenerator.availableSets }
                    if (unknown.isNotEmpty()) {
                        sender.sendError(
                            session,
                            ErrorCode.INVALID_ACTION,
                            "Unknown set${if (unknown.size > 1) "s" else ""}: ${unknown.joinToString(", ")}",
                        )
                        return@withLock
                    }
                }
                is AiDeckSpec.Auto -> {}
            }
            val spec = message.spec.let {
                if (it is AiDeckSpec.Fixed) it.copy(printings = DeckPrintings.known(printingRegistry, it.printings)) else it
            }
            if (current.aiDeckSpec == spec) return@withLock
            current.aiDeckSpec = spec
            broadcastState(current)
        }
    }

    private fun handleSetFormat(session: WebSocketSession, message: ClientMessage.SetQuickGameLobbyFormat) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val host = current.players.firstOrNull { !it.isAi }
            if (host?.playerId != playerSession.playerId) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host can change the format")
                return@withLock
            }
            if (current.matchmade) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "A matchmade game's format is set by the queue")
                return@withLock
            }
            if (current.format == message.format && current.momirBasic == message.momirBasic) return@withLock
            // Momir Basic is a "custom format" entry in the same dropdown: picking it flips the
            // lobby into the deckbuilding-free Vanguard mode (mutually exclusive with a deck-format
            // restriction). Any other choice clears Momir and applies the constructed format.
            current.momirBasic = message.momirBasic
            // applyFormat re-derives the lobby's Rules axis from the new legality, so the two can't
            // drift apart on this lobby kind (which has no separate Rules control).
            current.applyFormat(if (message.momirBasic) null else message.format)
            // Re-validate every submitted deck under the new format. Submissions that no longer
            // pass un-ready the player so they have to update their deck or accept a new format.
            // Momir has no deckbuilding, so there is nothing to re-validate.
            if (!message.momirBasic) {
                for (player in current.players) {
                    if (player.isAi) continue
                    val deck = player.deckList ?: continue
                    if (deck.isEmpty()) continue // Random pool — format restriction doesn't apply.
                    val commanders = listOfNotNull(player.commander, player.secondCommander)
                    val result = if (current.usesCommanderRules && commanders.isNotEmpty()) {
                        deckValidator.validate(
                            DeckRequestConverter.toCommanderDeck(deck, commanders[0], commanders.getOrNull(1)).copy(
                                attractions = player.supplementary.attractions,
                                stickerSheets = player.supplementary.stickerSheets,
                            ),
                            message.format,
                            playingForAnte = current.playingForAnte,
                        )
                    } else {
                        deckValidator.validate(
                            DeckRequestConverter.mergeCommanders(deck, commanders), message.format,
                            playingForAnte = current.playingForAnte, supplementary = player.supplementary,
                        )
                    }
                    if (!result.valid) player.ready = false
                }
                // Same rule for the AI's hand-picked deck, except the AI has no ready flag to
                // clear: an illegal list is dropped back to Auto, which always builds something
                // legal for the new format. The host sees the seat's label change.
                val aiSpec = current.aiDeckSpec
                if (aiSpec is AiDeckSpec.Fixed && !validateAiDeck(aiSpec, message.format).valid) {
                    logger.info(
                        "Lobby {}: AI deck '{}' is not legal in {}; reverting the AI to Auto",
                        current.lobbyId,
                        aiSpec.label,
                        message.format?.displayName ?: "no format",
                    )
                    current.aiDeckSpec = AiDeckSpec.Auto
                }
            }
            broadcastState(current)
        }
    }

    private fun handleSetPublic(session: WebSocketSession, message: ClientMessage.SetQuickGameLobbyPublic) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            // Host-only: first non-AI player is the host (matches the leave/close convention).
            val host = current.players.firstOrNull { !it.isAi }
            if (host?.playerId != playerSession.playerId) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host can change visibility")
                return@withLock
            }
            if (current.matchmade) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "A matchmade game's visibility is set by the queue")
                return@withLock
            }
            // AI lobbies are single-player — there's no second seat to discover.
            val effective = message.isPublic && !current.vsAi
            if (current.isPublic == effective) return@withLock
            current.isPublic = effective
            broadcastState(current)
        }
    }

    private fun handleSetRanked(session: WebSocketSession, message: ClientMessage.SetQuickGameLobbyRanked) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val host = current.players.firstOrNull { !it.isAi }
            if (host?.playerId != playerSession.playerId) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host can change ranked")
                return@withLock
            }
            if (current.matchmade) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "A matchmade game's ranked setting is set by the queue")
                return@withLock
            }
            // Ranked is only offered for a standard 1v1 human-vs-human lobby.
            val effective = message.ranked && current.rankedEligible
            if (current.ranked == effective) return@withLock
            current.ranked = effective
            // Ranked games are never played for ante (CR 407).
            if (effective) {
                current.commanderVariant = CommanderVariant.NONE
                current.freeMulligans = null
            }
            if (effective && current.playingForAnte) {
                current.playingForAnte = false
                unreadyAnteDecks(current)
            }
            broadcastState(current)
        }
    }

    private fun handleVariant(session: WebSocketSession, variant: CommanderVariant) =
        changeCommanderSetting(session) { lobby ->
            if (lobby.commanderVariant == variant) return@changeCommanderSetting false
            lobby.commanderVariant = variant
            true
        }

    private fun handleFreeMulligans(session: WebSocketSession, count: Int) {
        if (count < Format.UNLIMITED_MULLIGANS) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Choose a nonnegative count or unlimited")
            return
        }
        changeCommanderSetting(session) { lobby ->
            if (lobby.freeMulligans == count) return@changeCommanderSetting false
            lobby.freeMulligans = count
            true
        }
    }

    private fun changeCommanderSetting(session: WebSocketSession, change: (QuickGameLobby) -> Boolean) {
        val player = sessionRegistry.getPlayerSession(session.id) ?: return
        val lobby = lobbyRepository.findContainingPlayer(player.playerId) ?: return
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            if (current.started || current.matchmade || current.ranked || !current.usesCommanderRules ||
                current.twoHeadedGiant || current.players.firstOrNull { !it.isAi }?.playerId != player.playerId
            ) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host of a casual Commander lobby can change Commander settings")
                return@withLock
            }
            if (!change(current)) return@withLock
            current.players.filterNot { it.isAi }.forEach { it.ready = false }
            broadcastState(current)
        }
    }

    private fun handleSetAnte(session: WebSocketSession, message: ClientMessage.SetQuickGameLobbyAnte) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val host = current.players.firstOrNull { !it.isAi }
            if (host?.playerId != playerSession.playerId) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Only the host can change ante")
                return@withLock
            }
            if (current.matchmade) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "A matchmade game's ante setting is set by the queue")
                return@withLock
            }
            if (message.playingForAnte && current.ranked) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Ranked games can't be played for ante")
                return@withLock
            }
            if (current.playingForAnte == message.playingForAnte) return@withLock
            current.playingForAnte = message.playingForAnte
            if (!message.playingForAnte) unreadyAnteDecks(current)
            broadcastState(current)
        }
    }

    /**
     * Ante just went off on [lobby]: CR 407.3 bars ante cards from decks and sideboards, so any human
     * whose submitted deck holds one is un-readied and told why — the same treatment a format change
     * gives a deck it makes illegal. Call under the lobby lock; the caller broadcasts.
     */
    private fun unreadyAnteDecks(lobby: QuickGameLobby) {
        for (player in lobby.players) {
            if (player.isAi) continue
            val deck = player.deckList ?: continue
            if (deck.isEmpty()) continue // Random pool — built at game start for the lobby as it is then.
            val anteCard = (deck.keys + player.sideboard.keys + listOfNotNull(player.companion))
                .firstOrNull { cardRegistry.getCard(it)?.requiresAnte == true } ?: continue
            player.ready = false
            sessionRegistry.getAllIdentities()
                .firstOrNull { it.playerId == player.playerId }
                ?.webSocketSession?.takeIf { it.isOpen }
                ?.let {
                    sender.sendError(
                        it,
                        ErrorCode.INVALID_DECK,
                        "The lobby no longer plays for ante — $anteCard can only be played in a game played for ante",
                    )
                }
        }
    }

    private fun handleSetSetCode(session: WebSocketSession, message: ClientMessage.SetQuickGameLobbySetCode) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val player = current.findPlayer(playerSession.playerId) ?: return@withLock
            val requested = message.setCodes.filter { it.isNotBlank() }.distinct()
            if (player.setCodes == requested) return@withLock
            player.setCodes = requested
            player.setCode = requested.singleOrNull()
            broadcastState(current)
        }
    }

    private fun handleCreate(session: WebSocketSession, message: ClientMessage.CreateQuickGameLobby) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        if (lobbyRepository.findContainingPlayer(playerSession.playerId) != null) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Already in a lobby")
            return
        }
        if (gamePlayHandler.seats.refuseAtGameLimit(session)) return
        if (message.vsAi && !aiGameManager.isEnabled) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "AI opponent is not enabled on this server")
            return
        }
        // A quick lobby's `vsAi` seats exactly one AI, and 2HG needs three to fill its four seats.
        // The AI itself is no obstacle — a Two-Headed Giant tournament lobby seats AI teammates and
        // opponents — so this is about which lobby can hold them, not about what the AI can play.
        if (message.twoHeadedGiant && message.vsAi) {
            sender.sendError(
                session,
                ErrorCode.INVALID_ACTION,
                "A quick game seats only one AI — create a Two-Headed Giant lobby to play a full table against them",
            )
            return
        }
        if (message.twoHeadedGiant && message.momirBasic) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Two-Headed Giant and Momir Basic cannot be combined")
            return
        }

        val lobby = QuickGameLobby(
            vsAi = message.vsAi,
            setCode = message.setCode,
            // AI lobbies are single-player — never publicly listed.
            isPublic = message.isPublic && !message.vsAi,
            // Momir Basic has no deck-construction restriction; the two flags are mutually exclusive.
            format = if (message.momirBasic) null else message.format,
            momirBasic = message.momirBasic,
            twoHeadedGiant = message.twoHeadedGiant,
        )
        // Ranked only applies to a standard 1v1 human-vs-human lobby (not AI / Two-Headed Giant).
        lobby.ranked = message.ranked && lobby.rankedEligible
        message.freeMulligans?.let { count ->
            if (count < Format.UNLIMITED_MULLIGANS || lobby.ranked ||
                !lobby.usesCommanderRules || lobby.twoHeadedGiant
            ) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Invalid free mulligan setting for this lobby")
                return
            }
            lobby.freeMulligans = count
        }
        // Ranked games are never played for ante (CR 407); ranked wins the conflict.
        lobby.playingForAnte = message.playingForAnte && !lobby.ranked
        lobby.players += QuickGameLobbyPlayer(
            playerId = playerSession.playerId,
            playerName = playerSession.playerName
        )
        if (message.vsAi) {
            lobby.players += QuickGameLobbyPlayer(
                playerId = com.wingedsheep.sdk.model.EntityId("ai-pending-${lobby.lobbyId}"),
                playerName = "AI Opponent",
                isAi = true,
                ready = true,
                // AI deck is generated at game start by AiGameManager, so an empty map is fine.
                deckList = emptyMap()
            )
        }
        lobbyRepository.save(lobby)
        markPlayerInLobby(playerSession.playerId, lobby.lobbyId)

        logger.info("Quick game lobby ${lobby.lobbyId} created by ${playerSession.playerName} (vsAi=${message.vsAi})")
        broadcastState(lobby)
    }

    /**
     * Seat two players the matchmaking queue paired into a fresh lobby for the queue's [key]. Returns
     * false, creating nothing, when either player is already in a lobby.
     *
     * A Constructed match stays in the lobby, where each player picks a deck and readies up. Random
     * deck and Momir Basic have nothing to pick — accepting the match was the ready check — so their
     * game starts here and the lobby is never shown. A Random deck pair opens boosters from one random
     * set, so both play the same sealed environment.
     */
    fun createMatchmadeLobby(
        players: List<Pair<com.wingedsheep.sdk.model.EntityId, String>>,
        key: QueueKey,
    ): Boolean {
        if (players.any { (id, _) -> lobbyRepository.findContainingPlayer(id) != null }) return false
        val lobby = QuickGameLobby(
            vsAi = false,
            setCode = null,
            format = key.format,
            momirBasic = key.mode == MatchmakingMode.MOMIR_BASIC,
        )
        lobby.matchmade = true
        lobby.ranked = key.ranked && lobby.rankedEligible
        val sharedSet = if (key.mode == MatchmakingMode.RANDOM_DECK) deckGenerator.randomSetCode() else null
        players.forEach { (id, name) ->
            lobby.players += QuickGameLobbyPlayer(
                playerId = id,
                playerName = name,
                // An empty list is "the server builds my deck" — see QuickGameLobbyPlayer.deckList.
                deckList = if (sharedSet != null) emptyMap() else null,
                setCode = sharedSet,
            )
        }
        lobbyRepository.save(lobby)
        players.forEach { (id, _) -> markPlayerInLobby(id, lobby.lobbyId) }
        logger.info(
            "Matchmade lobby ${lobby.lobbyId}: ${players.joinToString(" vs ") { it.second }} " +
                "(${key.mode}${key.format?.let { " ${it.displayName}" } ?: ""}, ranked=${lobby.ranked})",
        )
        if (key.mode == MatchmakingMode.CONSTRUCTED) {
            broadcastState(lobby)
        } else {
            lobbyRepository.withLock(lobby.lobbyId) { current ->
                if (current == null || current.started) return@withLock
                current.players.forEach { it.ready = true }
                current.started = true
                startGame(current)
            }
        }
        return true
    }

    /**
     * Start a rematch straight away: a fresh lobby with the finished game's settings and both seats'
     * same deck submissions, already readied, handed to the ordinary [startGame]. Locked like a
     * matchmade lobby so nobody else can wander in between. Returns false, creating nothing, when
     * either player is in a lobby again.
     *
     * A vs-AI recipe ([com.wingedsheep.gameserver.social.RematchRecipe.vsAi]) re-seats the AI and
     * hands [startGame] the decks the first game dealt, so a random pool or a generated AI deck is
     * replayed rather than re-rolled.
     */
    fun startRematch(
        recipe: com.wingedsheep.gameserver.social.RematchRecipe,
        tabs: Map<com.wingedsheep.sdk.model.EntityId, WebSocketSession> = emptyMap(),
    ): Boolean {
        if (recipe.seats.any { lobbyRepository.findContainingPlayer(it.playerId) != null }) return false
        if (recipe.vsAi && !aiGameManager.isEnabled) return false
        val lobby = QuickGameLobby(vsAi = recipe.vsAi, setCode = recipe.setCode, momirBasic = recipe.momirBasic)
        lobby.applyFormat(recipe.format)
        lobby.matchmade = true
        lobby.ranked = recipe.ranked && lobby.rankedEligible
        lobby.playingForAnte = recipe.playingForAnte && !lobby.ranked
        lobby.commanderVariant = recipe.commanderVariant
        lobby.freeMulligans = recipe.freeMulligans
        recipe.seats.forEach { lobby.players += it.copy(ready = true) }
        if (recipe.vsAi) {
            lobby.aiDeckSpec = recipe.aiDeckSpec
            lobby.players += QuickGameLobbyPlayer(
                playerId = com.wingedsheep.sdk.model.EntityId("ai-pending-${lobby.lobbyId}"),
                playerName = "AI Opponent",
                isAi = true,
                ready = true,
                deckList = emptyMap(),
            )
        }
        lobbyRepository.save(lobby)
        recipe.seats.forEach { markPlayerInLobby(it.playerId, lobby.lobbyId) }
        logger.info("Rematch lobby ${lobby.lobbyId}: ${recipe.seats.joinToString(" vs ") { it.playerName }}")
        return lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null || current.started) return@withLock false
            current.started = true
            startGame(current, recipe.decks, recipe.aiDeck, tabs)
        }
    }

    /**
     * Quietly drop [playerId]'s vs-AI lobby — they were warming up while queued and the queue just
     * found them a real opponent. Only ever touches a single-player lobby, so nobody else is told.
     */
    fun dissolvePracticeLobby(playerId: com.wingedsheep.sdk.model.EntityId) {
        val lobby = lobbyRepository.findContainingPlayer(playerId)?.takeIf { it.vsAi } ?: return
        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null || current.started) return@withLock
            current.players.forEach { clearPlayerLobbyMembership(it.playerId, current.lobbyId) }
            lobbyRepository.remove(current.lobbyId)
        }
    }

    private fun handleJoin(session: WebSocketSession, message: ClientMessage.JoinQuickGameLobby) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }

        // Unified join: if the code points at a tournament lobby instead of a quick-game lobby,
        // delegate to the tournament join handler. The home-screen "Join" field doesn't need to
        // know which kind of lobby is behind a given code.
        if (lobbyRepository.findById(message.lobbyId) == null
            && tournamentLobbyRepository.findLobbyById(message.lobbyId) != null) {
            joinTournamentLobbyCallback?.invoke(session, ClientMessage.JoinLobby(message.lobbyId))
            return
        }

        lobbyRepository.withLock(message.lobbyId) { lobby ->
            if (lobby == null) {
                sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Lobby not found: ${message.lobbyId}")
                return@withLock
            }
            // Allow re-join if the player was already in this lobby (idempotent reconnect).
            val existing = lobby.findPlayer(playerSession.playerId)
            if (existing == null) {
                if (lobby.vsAi) {
                    sender.sendError(session, ErrorCode.INVALID_ACTION, "This is a single-player lobby")
                    return@withLock
                }
                if (lobby.matchmade) {
                    sender.sendError(session, ErrorCode.INVALID_ACTION, "This lobby is a matchmade game")
                    return@withLock
                }
                if (lobby.isFull) {
                    sender.sendError(session, ErrorCode.GAME_FULL, "Lobby is full")
                    return@withLock
                }
                if (gamePlayHandler.seats.refuseAtGameLimit(session)) return@withLock
                lobby.players += QuickGameLobbyPlayer(
                    playerId = playerSession.playerId,
                    playerName = playerSession.playerName
                )
            }
            markPlayerInLobby(playerSession.playerId, lobby.lobbyId)
            broadcastState(lobby)
        }
    }

    private fun handleLeave(session: WebSocketSession) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: return
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: return

        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            // Host (first non-AI player) leaving closes the lobby for everyone.
            val firstHuman = current.players.firstOrNull { !it.isAi }
            if (current.matchmade) {
                // No host to wait on a replacement opponent: the pairing is over for both.
                logger.info("${playerSession.playerName} left matchmade lobby ${current.lobbyId}; closing")
                current.players.forEach { clearPlayerLobbyMembership(it.playerId, current.lobbyId) }
                broadcastClosed(current, "${playerSession.playerName} left the match")
                lobbyRepository.remove(current.lobbyId)
            } else if (firstHuman?.playerId == playerSession.playerId) {
                logger.info("Host ${playerSession.playerName} left lobby ${current.lobbyId}; closing for all")
                current.players.forEach { clearPlayerLobbyMembership(it.playerId, current.lobbyId) }
                broadcastClosed(current, "Host left the lobby")
                lobbyRepository.remove(current.lobbyId)
            } else {
                current.players.removeIf { it.playerId == playerSession.playerId }
                clearPlayerLobbyMembership(playerSession.playerId, current.lobbyId)
                broadcastState(current)
            }
        }
    }

    private fun markPlayerInLobby(playerId: com.wingedsheep.sdk.model.EntityId, lobbyId: String) {
        sessionRegistry.getAllIdentities()
            .firstOrNull { it.playerId == playerId }
            ?.let { it.currentQuickGameLobbyId = lobbyId }
    }

    private fun clearPlayerLobbyMembership(playerId: com.wingedsheep.sdk.model.EntityId, lobbyId: String) {
        sessionRegistry.getAllIdentities()
            .firstOrNull { it.playerId == playerId && it.currentQuickGameLobbyId == lobbyId }
            ?.let { it.currentQuickGameLobbyId = null }
    }

    private fun handleSubmitDeck(session: WebSocketSession, message: ClientMessage.SubmitQuickGameLobbyDeck) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }
        // Empty deck = "random pool" — skip validation. The commander field, if any, is meaningless
        // without an accompanying deck list and gets dropped at the lobby layer below.
        val companion = message.companion?.takeIf { it.isNotBlank() && message.deckList.isNotEmpty() }
        val supplementary = if (message.deckList.isNotEmpty()) SupplementaryDecks.from(message.attractions, message.stickerSheets)
            else SupplementaryDecks()
        if (message.deckList.isNotEmpty()) {
            // Commander-aware path: the wire format `deckList` represents the *full* deck (matches
            // the saved-deck "merged" view the picker emits), but `Deck.cards` follows the server
            // convention where the commander lives in `Deck.commander` and is NOT counted in
            // `cards`. Strip one copy here so the validator (which re-adds it) doesn't trip the
            // singleton check on the commander itself.
            DeckRequestConverter.countError(message.deckList, message.sideboard.orEmpty())?.let {
                sender.sendError(session, ErrorCode.INVALID_DECK, it.errors.first().message)
                return
            }
            supplementary.issues(cardRegistry, emptyList(), lobby.format).firstOrNull()?.let {
                sender.sendError(session, ErrorCode.INVALID_DECK, it.message)
                return
            }
            val result = if (message.commander != null) {
                val deck = DeckRequestConverter.toCommanderDeck(
                    deckList = message.deckList,
                    commander = message.commander,
                    secondCommander = message.secondCommander,
                    sideboard = message.sideboard.orEmpty(),
                    companion = companion,
                )
                deckValidator.validate(deck, lobby.format, playingForAnte = lobby.playingForAnte)
            } else if (companion != null || !message.sideboard.isNullOrEmpty()) {
                // The structured path is the one that reads a companion and its sideboard (the
                // sideboard is checked for ante cards, CR 407.3).
                deckValidator.validate(
                    DeckRequestConverter.toDeck(
                        message.deckList,
                        sideboard = message.sideboard.orEmpty(), companion = companion,
                    ),
                    lobby.format,
                    playingForAnte = lobby.playingForAnte,
                )
            } else {
                deckValidator.validate(
                    deckList = message.deckList,
                    format = lobby.format,
                    playingForAnte = lobby.playingForAnte,
                )
            }
            if (!result.valid) {
                sender.sendError(
                    session,
                    ErrorCode.INVALID_DECK,
                    result.errors.firstOrNull()?.message ?: "Invalid deck"
                )
                return
            }
        }

        // A sideboard belongs to a submitted deck; for a random pool it is meaningless (a Limited
        // sideboard is the pool minus the maindeck, derived at game start). Unknown card names are
        // dropped here rather than at game start, where they would throw out of GameInitializer.
        val sanitizedSideboard = if (message.deckList.isNotEmpty()) {
            SideboardSanitizer.sanitize(message.sideboard.orEmpty(), cardRegistry).also { result ->
                if (result.hasDrops) {
                    logger.info(
                        "Lobby ${lobby.lobbyId}: dropped ${result.dropped.size} unknown sideboard " +
                            "card(s) from ${playerSession.playerName}'s submission: ${result.dropped}",
                    )
                }
            }.kept
        } else {
            emptyMap()
        }

        // The format the client says the deck was built for, kept only when the deck is legal there —
        // an Auto AI builds its own deck for it, so a claim the deck doesn't back is dropped.
        val declaredFormat = message.deckFormat
            ?.takeIf { message.deckList.isNotEmpty() }
            ?.let { name -> DeckFormat.entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } }
            ?.takeIf { !it.isCommanderShape && deckValidator.validate(message.deckList, it, supplementary = supplementary).valid }

        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val player = current.findPlayer(playerSession.playerId) ?: return@withLock
            // No-op if the same deck is being resubmitted: avoids ping-pong with the picker
            // (which can re-emit its current value on every render) and keeps the ready flag
            // sticky as long as the player's chosen deck hasn't actually changed. The sideboard is
            // part of "the same deck" — editing only the sideboard still has to resubmit.
            val secondCommander = message.secondCommander.takeIf { message.commander != null }
            val printings = DeckPrintings.resolve(
                printingRegistry, message.cardEntries,
                message.commander, message.commanderPrinting,
                secondCommander, message.secondCommanderPrinting,
            )
            if (player.deckList == message.deckList &&
                player.commander == message.commander &&
                player.secondCommander == secondCommander &&
                player.sideboard == sanitizedSideboard &&
                player.companion == companion &&
                player.supplementary == supplementary &&
                player.deckFormat == declaredFormat &&
                player.printings == printings
            ) {
                return@withLock
            }
            player.deckList = message.deckList
            player.sideboard = sanitizedSideboard
            // For random-pool submissions the commander field is meaningless; drop it so a stale
            // commander from a prior submission doesn't leak into the game start.
            player.commander = if (message.deckList.isNotEmpty()) message.commander else null
            player.secondCommander = if (message.deckList.isNotEmpty()) secondCommander else null
            player.companion = companion
            player.supplementary = supplementary
            player.deckFormat = declaredFormat
            player.printings = printings
            // Submitting a *new* deck un-readies the player so they have to confirm again.
            player.ready = false
            broadcastState(current)
        }
    }

    private fun handleSetReady(session: WebSocketSession, message: ClientMessage.SetQuickGameLobbyReady) {
        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: run {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected"); return
        }
        val lobby = lobbyRepository.findContainingPlayer(playerSession.playerId) ?: run {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a lobby"); return
        }

        lobbyRepository.withLock(lobby.lobbyId) { current ->
            if (current == null) return@withLock
            val player = current.findPlayer(playerSession.playerId) ?: return@withLock
            // Momir Basic has no deckbuilding (fixed 60 basics), so there is nothing to pick before
            // readying. For every other lobby, ready-up requires a submitted deck (null = nothing
            // chosen yet).
            if (message.ready && !current.momirBasic && player.deckList == null) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Pick a deck before readying up")
                return@withLock
            }
            // The host may have changed formats since this deck was submitted.
            if (message.ready && !current.momirBasic) {
                player.supplementary.issues(cardRegistry, emptyList(), current.format).firstOrNull()?.let {
                    sender.sendError(session, ErrorCode.INVALID_DECK, it.message)
                    return@withLock
                }
            }
            // A host-supplied AI deck under Commander rules has to name its commander; the
            // generated paths pick their own, so only a Fixed spec can be missing one.
            val aiDeck = current.aiDeckSpec
            if (message.ready && current.vsAi && current.usesCommanderRules &&
                aiDeck is AiDeckSpec.Fixed && aiDeck.commanders.isEmpty()
            ) {
                sender.sendError(
                    session,
                    ErrorCode.INVALID_ACTION,
                    "Pick a Commander deck for the AI before readying up",
                )
                return@withLock
            }
            player.ready = message.ready
            broadcastState(current)
            if (current.allReady() && !current.started) {
                current.started = true
                startGame(current)
            }
        }
    }

    /**
     * Returns false when the game could not start (the lobby was closed with the reason).
     *
     * [pinnedDecks] / [pinnedAiDeck] are a vs-AI Play Again's decks as the first game dealt them:
     * a seat (or the AI) found there plays that deck instead of resolving its submission again.
     *
     * [tabs] is the tab each player asked from, where the game should open; without one it opens in
     * their home tab.
     */
    private fun startGame(
        lobby: QuickGameLobby,
        pinnedDecks: Map<com.wingedsheep.sdk.model.EntityId, GeneratedDeck> = emptyMap(),
        pinnedAiDeck: GeneratedDeck? = null,
        tabs: Map<com.wingedsheep.sdk.model.EntityId, WebSocketSession> = emptyMap(),
    ): Boolean {
        // The one Rules × Table conflict, read from the single statement of it.
        lobby.rulesTableConflict?.let { conflict ->
            logger.warn("Lobby ${lobby.lobbyId}: $conflict")
            broadcastClosed(lobby, conflict)
            lobbyRepository.remove(lobby.lobbyId)
            return false
        }

        // Ranked play only counts when every human seat is a signed-in account (no guests). A guest may
        // have joined a public ranked lobby since the host toggled it on; rather than block the start we
        // downgrade to a casual game and play on.
        if (lobby.ranked) {
            val humans = lobby.players.filter { !it.isAi }
            if (!lobby.rankedEligible || humans.any { userIdOf(it.playerId) == null }) {
                logger.info("Quick lobby ${lobby.lobbyId}: starting unranked — not all players signed in")
                lobby.ranked = false
            }
        }

        val gameSession = GameSession(
            cardRegistry = cardRegistry,
            useHandSmoother = gameProperties.handSmoother.enabled,
            debugMode = gameProperties.debugMode,
            printingRegistry = printingRegistry,
            tokenArtRegistry = tokenArtRegistry,
            // Four seats for Two-Headed Giant (CR 810), two otherwise.
            maxPlayers = lobby.maxPlayers,
        )
        // A validated ranked lobby: this game adjusts both players' ELO for the derived mode.
        if (lobby.ranked) {
            gameSession.ranked = true
            gameSession.rankedMode = com.wingedsheep.gameserver.ranking.Ranked
                .modeForQuickGame(lobby.rules, lobby.format, lobby.momirBasic)
        }
        // CR 407 — ranked games are never played for ante (the handlers already keep the two apart).
        gameSession.playingForAnte = lobby.playingForAnte && !gameSession.ranked
        // Commander rules run on the engine's Commander format; everything else falls through to
        // Standard. Brawl-specific tweaks (60 cards, alternative life total) are Phase 4 territory —
        // Phase 1 covers Commander.
        if (lobby.usesCommanderRules) {
            gameSession.engineFormat = Format.Commander(
                freeMulligans = lobby.freeMulligans.takeUnless { lobby.ranked }
            )
        }
        // Two-Headed Giant: run under the team format and forward the seat→team partition. The
        // engine stamps TeamComponent and sets up shared life / turns / combat (Phases 1–5).
        if (lobby.twoHeadedGiant) {
            gameSession.engineFormat = Format.TwoHeadedGiant()
            gameSession.teams = lobby.teamAssignment()
        }
        val humanPlayers = lobby.players.filter { !it.isAi }
        // Rematches lock the lobby like matchmaking, but carry the original host’s deck selection.
        if (lobby.usesCommanderRules && !gameSession.ranked && !lobby.twoHeadedGiant) {
            gameSession.commanderVariant = lobby.commanderVariant
            if (lobby.commanderVariant == CommanderVariant.ARCHENEMY) {
                gameSession.engineFormat = Format.Commander(
                    startingLife = 60, freeMulligans = lobby.freeMulligans,
                )
                gameSession.startingPlayerId = humanPlayers.first().playerId
            }
        }
        // Each player can pick their own set for a Random pool. Every seat that left it on "Any
        // set" — and the AI on its default — shares one set, resolved ONCE here: a set a human
        // pinned if there is one, else a single random roll. Rolling per seat handed two players on
        // "Random deck > Any set" decks from two different sets.
        val sharedRandomSet = lobby.pinnedRandomSetCode() ?: deckGenerator.randomSetCode()
        gameSession.quickGameSetCode = sharedRandomSet
        // Momir Basic: both seats play the fixed 60-basic deck and the avatar flips creatures from
        // the whole card base (every set). The engine reads `eligibleCreatureNames` from this format
        // at game init and when the avatar's "{X}, Discard a card" ability resolves.
        // Momir Basic has no deckbuilding and so no sideboard; every seat shares one generated
        // wishboard instead, so a Learn creature or wish the avatar flips has something to fetch.
        val momirWishboard = if (lobby.momirBasic) MomirBasicSetup.wishboard() else emptyMap()
        if (lobby.momirBasic) {
            val pool = MomirBasicSetup.allCreaturePool()
            gameSession.engineFormat = Format.MomirBasic(eligibleCreatureNames = pool)
            logger.info("Momir Basic lobby ${lobby.lobbyId}: ${pool.size} eligible creatures (all sets)")
        }
        gameSession.publicSpectate = lobby.isPublic && !lobby.vsAi

        // Every seat's deck is resolved *before* anyone is seated. Under Commander rules a deck with
        // no designated commander can't be seated at all — GameInitializer requires one — and
        // discovering that halfway through the seating loop would leave the seats already wired
        // pointing at a game that never starts.
        //
        // For Momir Basic every seat plays the same fixed 60 basics. Otherwise: a human's own
        // submitted deck, or (for a Random pool, and for the AI seat's spec) whatever the resolver
        // builds under the lobby's format — which for a commander shape now includes picking the
        // commander.
        val humanDecks = humanPlayers.associate { lobbyPlayer ->
            pinnedDecks[lobbyPlayer.playerId]?.let { return@associate lobbyPlayer.playerId to it }
            // Momir Basic has no deckbuilding: the fixed 60 basics are substituted at seating time.
            if (lobby.momirBasic) return@associate lobbyPlayer.playerId to GeneratedDeck(emptyMap(), sideboard = momirWishboard)
            // A seat that pinned its own sets keeps them; one on "Any set" draws from the shared set.
            val resolved = resolveDeck(lobbyPlayer, sharedRandomSet, lobby.format, lobby.usesCommanderRules)
            lobbyPlayer.playerId to resolved.copy(
                deckList = EasterEggDeckInjector.maybeInjectEasterEggs(
                    lobbyPlayer.playerName,
                    resolved.deckList,
                    gameProperties.easterEggs.enabled,
                ),
                // A submitted deck names its own commander on the lobby seat; a generated one names
                // it on the resolved deck. The pair travels together (CR 702.124): a second
                // commander from one source never joins a first from the other.
                commander = lobbyPlayer.commander ?: resolved.commander,
                secondCommander = if (lobbyPlayer.commander != null) lobbyPlayer.secondCommander else resolved.secondCommander,
            )
        }
        val aiDeck = when {
            !lobby.vsAi -> null
            pinnedAiDeck != null -> pinnedAiDeck
            lobby.momirBasic -> GeneratedDeck(MomirBasicSetup.fixedBasicDeck, sideboard = momirWishboard)
            // An Auto AI facing a submitted deck plays out of that deck's sets — a sibling starter
            // when there is one — instead of a pool rolled from an unrelated set.
            else -> randomDeckResolver.resolveAgainst(
                lobby.aiDeckSpec,
                lobby.format,
                sharedRandomSet,
                lobby.usesCommanderRules,
                opponentDeck = lobby.submittedHumanDeck(),
                opponentDeckFormat = lobby.submittedHumanDeckFormat(),
            )
        }

        if (lobby.usesCommanderRules && !lobby.momirBasic) {
            val seatWithoutCommander = humanPlayers.firstOrNull { humanDecks[it.playerId]?.commander == null }
            if (seatWithoutCommander != null) {
                logger.warn(
                    "Lobby ${lobby.lobbyId}: no commander for ${seatWithoutCommander.playerName} at ${lobby.format} game start",
                )
                broadcastClosed(
                    lobby,
                    "${seatWithoutCommander.playerName}'s deck has no commander designated — pick a deck with a commander to play ${lobby.format?.displayName ?: "Commander"}",
                )
                lobbyRepository.remove(lobby.lobbyId)
                return false
            }
            if (aiDeck != null && aiDeck.commander == null) {
                logger.error("Lobby ${lobby.lobbyId}: could not build a ${lobby.format?.displayName ?: "Commander"} deck for the AI seat")
                broadcastClosed(lobby, "Could not build a Commander deck for the AI — pick one for it and try again")
                lobbyRepository.remove(lobby.lobbyId)
                return false
            }
        }

        for (lobbyPlayer in humanPlayers) {
            val humanDeck = humanDecks.getValue(lobbyPlayer.playerId)
            val identity = sessionRegistry.getIdentityByPlayerId(lobbyPlayer.playerId)?.takeIf { it.isConnected }
            if (identity == null) {
                logger.error("Lobby ${lobby.lobbyId}: lost session for ${lobbyPlayer.playerName} on game start")
                broadcastClosed(lobby, "A player disconnected before the game started")
                lobbyRepository.remove(lobby.lobbyId)
                return false
            }
            val playerSession = gamePlayHandler.seats.sessionForNewGame(identity, tabs[identity.playerId])
            // Pass the commanders only under Commander rules, and strip one copy of each out of the
            // wire deck list so the engine sees `cards` (= library) excluding them, matching the
            // `Deck.cards` convention. Any other game has no command zone: a saved deck's commanders
            // are shuffled in with the rest of it.
            val commanders = if (lobby.usesCommanderRules) humanDeck.commanders else emptyList()
            // Momir Basic ignores any submitted deck: every seat plays the same fixed 60 basics.
            val engineDeckList = when {
                lobby.momirBasic -> MomirBasicSetup.fixedBasicDeck
                lobby.usesCommanderRules -> DeckRequestConverter.stripCommanders(humanDeck.deckList, commanders)
                else -> DeckRequestConverter.mergeCommanders(humanDeck.deckList, humanDeck.commanders)
            }
            // The seat's cards outside the game: its submitted sideboard, the rest of a random
            // sealed pool, a random constructed deck's wishboard, or Momir's shared wishboard.
            // The art picked for a submitted deck. A random pool brings its own printings.
            val printings = if (lobby.momirBasic || lobbyPlayer.deckList.isNullOrEmpty()) emptyMap() else lobbyPlayer.printings
            gameSession.addPlayer(
                playerSession,
                DeckPrintings.apply(engineDeckList, printings),
                commanderCardNames = commanders,
                commanderPrintings = printings,
                sideboard = DeckPrintings.apply(humanDeck.sideboard, printings),
                // A companion comes only with a submitted deck — and Momir Basic plays a fixed one.
                companion = if (lobby.momirBasic) null else lobbyPlayer.companion?.takeIf { lobbyPlayer.deckList?.isNotEmpty() == true },
                supplementary = if (lobby.momirBasic) SupplementaryDecks() else lobbyPlayer.supplementary,
            )
            // Persistence info so a mid-game reconnect can find the player by token.
            gameSession.setPlayerPersistenceInfo(playerSession.playerId, playerSession.playerName, identity.token)
            identity.joinGame(gameSession.sessionId)
        }

        gameRepository.save(gameSession)

        if (aiDeck != null) {
            // AI is added by AiGameManager, from the deck resolved above — the deck-source policy
            // lives next to the lobby state that configures it, not inside AiGameManager.
            aiGameManager.createAiOpponent(
                gameSession = gameSession,
                setCode = sharedRandomSet,
                onActionReady = { id, action, interactionEpoch ->
                    gamePlayHandler.handleAiAction(gameSession, id, action, interactionEpoch)
                },
                onMulliganKeep = { id -> gamePlayHandler.handleAiMulliganKeep(gameSession, id) },
                onMulliganTake = { id -> gamePlayHandler.handleAiMulliganTake(gameSession, id) },
                onBottomCards = { id, cardIds -> gamePlayHandler.handleAiBottomCards(gameSession, id, cardIds) },
                deckOverride = if (lobby.usesCommanderRules) aiDeck.deckList
                    else DeckRequestConverter.mergeCommanders(aiDeck.deckList, aiDeck.commanders),
                sideboard = aiDeck.sideboard,
                // Outside Commander rules a host-picked deck's commanders are in its library instead.
                commanderCardNames = if (lobby.usesCommanderRules) aiDeck.commanders else emptyList(),
                printings = (lobby.aiDeckSpec as? AiDeckSpec.Fixed)?.printings?.takeIf { !lobby.momirBasic }.orEmpty(),
                supplementary = (lobby.aiDeckSpec as? AiDeckSpec.Fixed)?.supplementary
                    ?.takeIf { !lobby.momirBasic } ?: SupplementaryDecks(),
            )
        }

        // Tell players the game has been created (so the client can switch overlays) before mulligan kicks in.
        for (lobbyPlayer in humanPlayers) {
            val seat = gameSession.getPlayerSession(lobbyPlayer.playerId)?.takeIf { it.isConnected }
            if (seat != null) sender.send(seat.webSocketSession, ServerMessage.GameCreated(gameSession.sessionId))
            // The lobby was on the home tab; when the game isn't, that tab has to leave it all the same.
            sessionRegistry.getIdentityByPlayerId(lobbyPlayer.playerId)?.webSocketSession
                ?.takeIf { it.isOpen && it.id != seat?.webSocketSession?.id }
                ?.let { sender.send(it, ServerMessage.QuickGameLobbyClosed(reason = null)) }
        }

        gamePlayHandler.startGame(gameSession)
        logger.info("Quick lobby ${lobby.lobbyId} → game ${gameSession.sessionId} started")
        val rematch = if (aiDeck != null) {
            com.wingedsheep.gameserver.social.RematchRecipe.ofVsAi(lobby, humanDecks, aiDeck, sharedRandomSet)
        } else {
            com.wingedsheep.gameserver.social.RematchRecipe.of(lobby)
        }
        rematch?.let {
            rematchRecipes.record(gameSession.sessionId, it)
            gameSession.playAgainVsAi = it.vsAi
        }
        // The lobby has done its job; remove it so the same player can create another later.
        lobby.players.forEach { clearPlayerLobbyMembership(it.playerId, lobby.lobbyId) }
        lobbyRepository.remove(lobby.lobbyId)
        return true
    }

    /**
     * Re-send the current lobby state to a reconnecting player. Called by [ConnectionHandler]
     * after a successful reconnect, when the player's identity still has a `currentQuickGameLobbyId`.
     */
    fun handleReconnect(session: WebSocketSession, playerId: com.wingedsheep.sdk.model.EntityId, lobbyId: String) {
        val lobby = lobbyRepository.findById(lobbyId)
        if (lobby == null) {
            // Lobby is gone (host left, server restarted, etc.) — clear stale identity pointer
            // and send a closed-message so the client can fall back to the home screen cleanly.
            sessionRegistry.getAllIdentities()
                .firstOrNull { it.playerId == playerId && it.currentQuickGameLobbyId == lobbyId }
                ?.let { it.currentQuickGameLobbyId = null }
            sender.send(session, ServerMessage.QuickGameLobbyClosed("Lobby no longer exists"))
            return
        }
        // Send just this player the current snapshot.
        sender.send(session, stateFor(lobby, playerId))
    }

    /** The signed-in account id behind a lobby seat, or null for a guest. */
    private fun userIdOf(playerId: com.wingedsheep.sdk.model.EntityId): java.util.UUID? =
        sessionRegistry.getAllIdentities().firstOrNull { it.playerId == playerId }?.userId

    private fun resolveDeck(
        player: QuickGameLobbyPlayer,
        randomFallbackSet: String,
        format: DeckFormat?,
        commanderRules: Boolean,
    ): GeneratedDeck {
        val submitted = player.deckList ?: emptyMap()
        if (submitted.isEmpty()) {
            // Player chose Random. Under a constructed format that means a legal 60-card deck built
            // from the format's pool — the same thing the AI seat's Auto gets — not a sealed pool
            // that ignores the restriction their opponent's list was validated against. Under a
            // commander shape it means a generated deck *and* its commander, so "Random" is a legal
            // Commander seat rather than one the engine refuses at init. Without a format it stays a
            // sealed pool from their own set choice, falling back to the caller's pre-resolved set
            // (shared by every "Any set" seat and the AI, so the whole table plays one set).
            return randomDeckResolver.randomDeck(format, player.setCodes, randomFallbackSet, commanderRules)
        }
        return GeneratedDeck(submitted, sideboard = player.sideboard)
    }

    private fun broadcastState(lobby: QuickGameLobby) {
        for (player in lobby.players) {
            if (player.isAi) continue
            val ws = sessionRegistry
                .getAllIdentities()
                .firstOrNull { it.playerId == player.playerId }
                ?.webSocketSession ?: continue
            sender.send(ws, stateFor(lobby, player.playerId))
        }
    }

    private fun stateFor(lobby: QuickGameLobby, playerId: com.wingedsheep.sdk.model.EntityId) =
        ServerMessage.QuickGameLobbyState(
            lobbyId = lobby.lobbyId,
            vsAi = lobby.vsAi,
            setCode = lobby.setCode,
            players = lobby.players.mapIndexed { i, p -> p.toView(lobby, i) },
            youPlayerId = playerId,
            canStart = lobby.allReady(),
            isPublic = lobby.isPublic,
            format = lobby.format,
            rules = lobby.rules.name,
            momirBasic = lobby.momirBasic,
            twoHeadedGiant = lobby.twoHeadedGiant,
            maxPlayers = lobby.maxPlayers,
            ranked = lobby.ranked,
            rankedEligible = lobby.rankedEligible,
            aiDeck = if (lobby.vsAi) AiDeckSpecView.of(lobby.aiDeckSpec) else null,
            matchmade = lobby.matchmade,
            playingForAnte = lobby.playingForAnte,
            commanderVariant = lobby.commanderVariant,
            freeMulligans = lobby.freeMulligans,
        )

    private fun broadcastClosed(lobby: QuickGameLobby, reason: String) {
        for (player in lobby.players) {
            if (player.isAi) continue
            val ws = sessionRegistry
                .getAllIdentities()
                .firstOrNull { it.playerId == player.playerId }
                ?.webSocketSession ?: continue
            sender.send(ws, ServerMessage.QuickGameLobbyClosed(reason))
        }
    }

    private fun QuickGameLobbyPlayer.toView(lobby: QuickGameLobby, seatIndex: Int): ServerMessage.QuickGameLobbyPlayerView {
        // The client submits a commander deck's library, so count its commanders back in: the row
        // says 100 for a deck the player knows as 100 cards, with one commander or two.
        val total = deckList?.let { list ->
            list.values.sum() + listOfNotNull(commander, secondCommander).count { it !in list }
        } ?: 0
        // Momir Basic has no deckbuilding: every seat plays the fixed 60 basics, so it always counts
        // as "deck selected" and shows a fixed label rather than the deck-picker states.
        val label = when {
            lobby.momirBasic -> "Momir Basic (${MomirBasicSetup.COPIES_PER_BASIC * MomirBasicSetup.BASIC_LAND_NAMES.size} lands)"
            // The AI seat holds no deck list of its own — it plays whatever the host's
            // `aiDeckSpec` resolves to at game start — so it labels from the spec instead.
            isAi -> aiDeckLabel(lobby)
            deckList == null -> "Choosing…"
            deckList!!.isEmpty() -> if (setCodes.isNotEmpty()) "Random Pool (${setCodes.joinToString(", ")})" else "Random Pool"
            else -> "Custom ($total)"
        }
        return ServerMessage.QuickGameLobbyPlayerView(
            playerId = playerId,
            playerName = playerName,
            isAi = isAi,
            ready = ready,
            deckSelected = lobby.momirBasic || deckList != null,
            deckCardCount = if (lobby.momirBasic) MomirBasicSetup.COPIES_PER_BASIC * MomirBasicSetup.BASIC_LAND_NAMES.size else total,
            deckLabel = label,
            setCode = setCode,
            setCodes = setCodes,
            randomDeck = !lobby.momirBasic && !isAi && deckList?.isEmpty() == true,
            teamIndex = lobby.teamIndexOf(seatIndex),
        )
    }

    /** Player-list label for the AI seat, describing what the host chose for it. */
    private fun aiDeckLabel(lobby: QuickGameLobby): String = when (val spec = lobby.aiDeckSpec) {
        is AiDeckSpec.Auto -> autoAiDeckLabel(lobby)
        is AiDeckSpec.Sets ->
            if (spec.setCodes.isEmpty()) autoAiDeckLabel(lobby) else "Built from ${spec.setCodes.joinToString(", ")}"
        is AiDeckSpec.Fixed -> "${spec.label} (${spec.cardCount})"
    }

    /**
     * What "let the server decide" resolves to, named by the axis that decides it. A lobby can run
     * Commander with no deck-legality restriction at all, and "sealed" would be a lie there.
     */
    private fun autoAiDeckLabel(lobby: QuickGameLobby): String {
        val shape = when {
            lobby.format != null -> lobby.format!!.displayName
            lobby.usesCommanderRules -> "Commander"
            else -> "sealed"
        }
        // Once the human has picked a deck, Auto means "out of that deck's sets" — say which.
        val humanDeck = lobby.submittedHumanDeck()
        val matched = randomDeckResolver.matchingSets(humanDeck)
        // A constructed list with no set identity is matched by format instead — name the format.
        val tier = randomDeckResolver.matchedFormat(
            humanDeck, lobby.submittedHumanDeckFormat(), lobby.format, lobby.usesCommanderRules,
        )
        return when {
            tier != null -> "Auto (${tier.displayName})"
            matched.isEmpty() -> "Auto ($shape)"
            lobby.format != null || lobby.usesCommanderRules -> "Auto ($shape · ${matched.joinToString(", ")})"
            else -> "Auto (${matched.joinToString(", ")})"
        }
    }

    /** The first human seat's submitted decklist — null while it is choosing or on Random. */
    private fun QuickGameLobby.submittedHumanDeck(): Map<String, Int>? =
        players.firstNotNullOfOrNull { player -> player.deckList?.takeIf { !player.isAi && it.isNotEmpty() } }

    /** The format the seat behind [submittedHumanDeck] declared its deck was built for, or null. */
    private fun QuickGameLobby.submittedHumanDeckFormat(): DeckFormat? =
        players.firstOrNull { !it.isAi && !it.deckList.isNullOrEmpty() }?.deckFormat

    private fun validateAiDeck(
        spec: AiDeckSpec.Fixed,
        format: com.wingedsheep.sdk.core.DeckFormat?,
    ) = spec.validate(deckValidator, format, format?.isCommanderShape == true)
}
