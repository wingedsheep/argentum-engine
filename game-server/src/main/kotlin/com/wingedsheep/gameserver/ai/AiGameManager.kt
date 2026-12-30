package com.wingedsheep.gameserver.ai

import com.wingedsheep.gameserver.deck.SupplementaryDecks
import com.wingedsheep.ai.AiPlayerController
import com.wingedsheep.ai.jev.JevAiPlayerController
import com.wingedsheep.ai.engine.EngineAiPlayerController
import com.wingedsheep.ai.llm.LlmAiPlayerController
import com.wingedsheep.ai.llm.LlmClient
import com.wingedsheep.gameserver.config.GameProperties
import com.wingedsheep.ai.engine.SealedDeckGenerator
import com.wingedsheep.ai.engine.deck.GeneratedDeck
import com.wingedsheep.gameserver.session.GameSession
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.gameserver.session.PlayerSession
import com.wingedsheep.gameserver.session.SessionRegistry
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.model.EntityId
import org.slf4j.LoggerFactory
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private val logger = LoggerFactory.getLogger(AiGameManager::class.java)

/**
 * Manages the lifecycle of AI opponents in games.
 *
 * Supports built-in and externally supplied AI modes:
 * - **engine** (default): Built-in rules-engine AI. No API key needed. Fast, deterministic.
 * - **llm**: LLM-based AI via OpenAI-compatible API. Requires API key.
 * - any unique mode registered by an [AiControllerProvider].
 */
@Service
class AiGameManager(
    private val gameProperties: GameProperties,
    private val sessionRegistry: SessionRegistry,
    private val deckGenerator: SealedDeckGenerator,
    private val cardRegistry: CardRegistry,
    private val llmCostTracker: com.wingedsheep.gameserver.tournament.llm.LlmCostTracker,
    private val aiInsightService: AiInsightService,
    controllerProviders: List<AiControllerProvider> = emptyList(),
) {
    private val controllerProviders = AiControllerProviderRegistry(controllerProviders)
    /**
     * The live AI sessions of each game, keyed game → AI player. A multiplayer pod seats more than
     * one AI (an FFA table, a Two-Headed Giant team), so this is per *seat* and not per game: keyed
     * by game alone, the second AI wired into a pod replaced the first, and [cleanupGame] shut down
     * one of them and leaked the rest.
     */
    private val activeSessions = ConcurrentHashMap<String, ConcurrentHashMap<EntityId, AiWebSocketSession>>()

    /** Register [session] as [aiPlayerId]'s live session in [gameSessionId], shutting down any predecessor. */
    private fun trackSession(gameSessionId: String, aiPlayerId: EntityId, session: AiWebSocketSession) {
        val previous = activeSessions
            .computeIfAbsent(gameSessionId) { ConcurrentHashMap() }
            .put(aiPlayerId, session)
        previous?.shutdown()
    }

    @PostConstruct
    fun logConfig() {
        val ai = gameProperties.ai
        if (!ai.enabled) {
            logger.info("AI opponent: disabled")
            return
        }
        if (ai.isEngineMode) {
            logger.info("AI opponent: enabled | mode=engine (built-in)")
        } else if (ai.isLlmMode) {
            val provider = if (ai.baseUrl.contains("openrouter")) "OpenRouter" else "Local (${ai.baseUrl})"
            logger.info("AI opponent: enabled | mode=llm | provider={} | model={} | deckbuilding-model={}",
                provider, ai.model, ai.effectiveDeckbuildingModel)
        } else {
            requireExternalProvider(ai.mode)
            logger.info("AI opponent: enabled | mode={} (external)", ai.mode)
        }
    }

    companion object {
        /**
         * The AI's table identities: a name and the preset portrait it sits behind, so an AI seat shows
         * a face on the match intro and at the table instead of its initial. Every avatar is one of
         * [com.wingedsheep.gameserver.profile.Avatars.aiIds], painted for that persona.
         */
        internal val AI_PERSONAS = listOf(
            AiPersona("Cruel Optimus", "ai-cruel-optimus"),
            AiPersona("Thought Harvester", "ai-thought-harvester"),
            AiPersona("The Stack Tyrant", "ai-stack-tyrant"),
            AiPersona("Mindripper Prime", "ai-mindripper-prime"),
            AiPersona("Soulless Topdeckr", "ai-soulless-topdeckr"),
            AiPersona("The Unblinkable", "ai-the-unblinkable"),
            AiPersona("Dread Calculus", "ai-dread-calculus"),
            AiPersona("Synapse Ravager", "ai-synapse-ravager"),
            AiPersona("Neural Butcher", "ai-neural-butcher"),
            AiPersona("The Iron Oracle", "ai-iron-oracle"),
            AiPersona("Phyrexian Brainframe", "ai-phyrexian-brainframe"),
            AiPersona("Darksteel Nemesis", "ai-darksteel-nemesis"),
            AiPersona("Voltaic Mastermind", "ai-voltaic-mastermind"),
            AiPersona("Myr Overlord", "ai-myr-overlord"),
            AiPersona("Blightsteel Brain", "ai-blightsteel-brain"),
        )

        fun randomAiPersona(): AiPersona = AI_PERSONAS.random()
    }

    val isEnabled: Boolean get() {
        if (!gameProperties.ai.enabled) return false
        val ai = gameProperties.ai
        if (ai.isEngineMode) return true
        if (ai.isLlmMode) return ai.effectiveApiKey.isNotBlank()
        return controllerProviders[ai.mode] != null
    }

    /**
     * Master AI toggle, ignoring the LLM-key gate that [isEnabled] also applies. Use this
     * for code paths that force engine mode (e.g. dev scenarios) and so don't need a key
     * even when the server's global config is LLM.
     */
    val aiEnabledToggle: Boolean get() = gameProperties.ai.enabled

    /**
     * Look up the LLM model override for an AI player by querying its identity in the SessionRegistry.
     * The override is stored on `PlayerIdentity.aiModelOverride` so it survives server restart.
     */
    private fun lookupModelOverride(aiPlayerId: EntityId): String? {
        return sessionRegistry.getAllIdentities()
            .firstOrNull { it.playerId == aiPlayerId }
            ?.aiModelOverride
    }

    /**
     * Create the appropriate AI controller based on configuration.
     *
     * @param modelOverride If non-null, overrides the server's configured model for LLM mode.
     *        An override needs an API key to mean anything, so the two bring-up paths that have a
     *        caller to report to reject an uncredentialed one up front (see
     *        [requireCredentialedOverride]); the paths that recover or re-wire an *existing* AI
     *        drop the override instead — see [usableModelOverride].
     */
    private fun createController(
        aiPlayerId: EntityId,
        gameSession: GameSession? = null,
        modelOverride: String? = null
    ): AiPlayerController {
        val ai = gameProperties.ai
        // A per-player model override explicitly requests the built-in LLM even when the
        // server-wide mode is external.
        if (modelOverride == null && !ai.isEngineMode && !ai.isLlmMode) {
            return requireExternalProvider(ai.mode).create(
                AiControllerContext(
                    playerId = aiPlayerId,
                    gameSessionId = gameSession?.sessionId,
                    snapshot = { gameSession?.getAiRuntimeSnapshot() },
                )
            )
        }
        // A model override implicitly requests LLM mode for this player,
        // regardless of the server's global mode setting.
        val aiConfig = ai.toAiConfig().let { cfg ->
            if (modelOverride != null) cfg.copy(model = modelOverride, mode = "llm") else cfg
        }
        // Local testing mode only, and null everywhere else: the LLM controller's engine fallback
        // gets one too, so a fallback decision doesn't silently vanish from the panel.
        val insightSink = gameSession?.sessionId?.let { aiInsightService.sinkFor(it, aiPlayerId) }
        return if (aiConfig.isEngineMode) {
            EngineAiPlayerController(
                cardRegistry = cardRegistry,
                playerId = aiPlayerId,
                gameStateProvider = { gameSession?.getStateSnapshot() },
                insightSink = insightSink,
            )
        } else {
            val engineFallback = EngineAiPlayerController(
                cardRegistry = cardRegistry,
                playerId = aiPlayerId,
                gameStateProvider = { gameSession?.getStateSnapshot() },
                insightSink = insightSink,
            )
            // Attribute in-game LLM token usage + cost to this game session, so the LLM-tournament
            // can report cost per game. No-op when there's no game (e.g. placeholder identities).
            val gameId = gameSession?.sessionId
            val usageSink: ((com.wingedsheep.ai.llm.LlmUsage) -> Unit)? =
                if (gameId != null) { usage -> llmCostTracker.record(gameId, usage) } else null
            val llmClient = LlmClient(aiConfig, usageSink)
            LlmAiPlayerController(aiConfig, llmClient, aiPlayerId, fallback = engineFallback)
        }
    }

    private fun requireExternalProvider(mode: String): AiControllerProvider =
        requireNotNull(controllerProviders[mode]) {
            "Unknown game.ai.mode '$mode'; expected ${controllerProviders.supportedModes().sorted().joinToString()}"
        }

    /**
     * Reject a per-player LLM model override that no key can serve.
     *
     * Only for the paths that *mint* an AI ([createAiOpponent], [createAiIdentity]): there is a live
     * caller to hand the error to, nothing exists yet to be left half-built, and silently seating a
     * model-labelled AI that is really the engine fallback would make an LLM tournament a lie about
     * what it compared.
     */
    private fun requireCredentialedOverride(modelOverride: String?) {
        require(modelOverride == null || gameProperties.ai.effectiveApiKey.isNotBlank()) {
            "A per-player LLM model override requires an API key"
        }
    }

    /**
     * The same check for the paths that adopt an AI that already exists — [rehydrateAiIdentity] on
     * startup and [wireAiForGame] at match start — where throwing costs more than degrading.
     *
     * Rehydration runs inside [com.wingedsheep.gameserver.persistence.SessionRecoveryService]'s
     * `@PostConstruct`, so an override persisted while a key was configured would fail bean
     * initialisation and take the whole server down on the next restart after the key went away.
     * Wiring runs after both seats have already been told the match is starting, so throwing leaves
     * a live table whose AI never acts. Both drop the override and fall back to the server-wide
     * mode, which is what the LLM controller's engine fallback did anyway — loudly, so the operator
     * can see that a model-specific AI is no longer playing its model.
     */
    private fun usableModelOverride(modelOverride: String?, context: String): String? {
        if (modelOverride == null || gameProperties.ai.effectiveApiKey.isNotBlank()) return modelOverride
        logger.warn(
            "Ignoring LLM model override '{}' while {}: no API key is configured. " +
                "This AI falls back to game.ai.mode={}.",
            modelOverride, context, gameProperties.ai.mode
        )
        return null
    }

    private fun com.wingedsheep.gameserver.config.AiProperties.toAiConfig() = com.wingedsheep.ai.llm.AiConfig(
        enabled = enabled, mode = mode, baseUrl = baseUrl,
        apiKey = apiKey, openRouterApiKey = openRouterApiKey,
        model = model, deckbuildingModel = deckbuildingModel,
        reasoningEffort = reasoningEffort, maxRetries = maxRetries,
        timeoutMs = timeoutMs, thinkingDelayMs = thinkingDelayMs
    )

    /**
     * The only place an [AiWebSocketSession] is constructed.
     *
     * There are four bring-up paths (fresh opponent, placeholder identity, rehydrated identity,
     * re-wire at match start), and per-seat wiring added later has twice been attached to some of
     * them and not the rest — the local testing mode's step gate went in at [registerAiSession] and
     * was silently absent from [wireAiForGame], which is the path a normal game against the AI
     * actually takes. Funnelling every construction through here is what stops the next addition
     * from repeating that.
     *
     * A null [gameSession] means a placeholder seat that is not attached to a game yet: no
     * callbacks, and no step gate to hang one on.
     */
    private fun buildAiSession(
        aiPlayerId: EntityId,
        controller: AiPlayerController,
        gameSession: GameSession?,
        onActionReady: (EntityId, GameAction, String?) -> Unit = { _, _, _ -> },
        onMulliganKeep: (EntityId) -> Unit = { _ -> },
        onMulliganTake: (EntityId) -> Unit = { _ -> },
        onBottomCards: (EntityId, List<EntityId>) -> Unit = { _, _ -> },
    ): AiWebSocketSession {
        // The AI may know every opponent's registered decklist — a deliberate design decision. It
        // is read lazily (a seat is wired before every opponent has registered a deck) and stays
        // server-side: the controller holds it as search knowledge, never in a client message.
        if (gameSession != null) {
            controller.setOpponentDeckListSource { seat ->
                if (seat == aiPlayerId) null else gameSession.getStartingDeckCardCounts(seat)
            }
        }
        return AiWebSocketSession(
            aiPlayerId = aiPlayerId,
            controller = controller,
            thinkingDelayMs = gameProperties.ai.thinkingDelayMs,
            onActionReady = onActionReady,
            onMulliganKeep = onMulliganKeep,
            onMulliganTake = onMulliganTake,
            onBottomCards = onBottomCards,
            allowActionsOnlyFallback = controller is EngineAiPlayerController || controller is LlmAiPlayerController || controller is JevAiPlayerController,
            actionGate = gameSession?.let { aiInsightService.gateFor(it.sessionId) },
        )
    }

    /**
     * Wire the AI plumbing common to every bring-up path: synthetic [AiWebSocketSession],
     * its [PlayerSession]/[PlayerIdentity], registration with [SessionRegistry] +
     * [activeSessions] + [aiPlayerIds].
     *
     * Each caller is responsible for the game-state side (deck list, [GameSession.addPlayer]
     * vs [GameSession.associatePlayer], persistence info) since those vary per flow.
     */
    private fun registerAiSession(
        gameSession: GameSession,
        aiPlayerId: EntityId,
        playerName: String,
        avatar: String? = null,
        controller: AiPlayerController,
        modelOverride: String? = null,
        onActionReady: (EntityId, GameAction, String?) -> Unit,
        onMulliganKeep: (EntityId) -> Unit,
        onMulliganTake: (EntityId) -> Unit,
        onBottomCards: (EntityId, List<EntityId>) -> Unit,
    ): Pair<PlayerSession, PlayerIdentity> {
        val aiSession = buildAiSession(
            aiPlayerId = aiPlayerId,
            controller = controller,
            gameSession = gameSession,
            onActionReady = onActionReady,
            onMulliganKeep = onMulliganKeep,
            onMulliganTake = onMulliganTake,
            onBottomCards = onBottomCards,
        )

        val playerSession = PlayerSession(
            webSocketSession = aiSession,
            playerId = aiPlayerId,
            playerName = playerName,
            avatar = avatar,
        )

        val identity = PlayerIdentity(
            token = "ai-token-${UUID.randomUUID().toString().take(8)}",
            playerId = aiPlayerId,
            playerName = playerName,
            isAi = true,
            aiModelOverride = modelOverride
        )
        identity.avatar = avatar
        identity.webSocketSession = aiSession
        identity.currentGameSessionId = gameSession.sessionId
        sessionRegistry.register(identity, aiSession, playerSession)

        trackSession(gameSession.sessionId, aiPlayerId, aiSession)
        aiPlayerIds.add(aiPlayerId)
        return playerSession to identity
    }

    /**
     * Create an AI opponent and add it to the game session.
     *
     * @param gameSession The game session to add the AI to.
     * @param onActionReady Callback invoked (async) with the action and its snapshot interaction epoch.
     *        This MUST NOT be called while holding stateLock.
     * @param onMulliganKeep Callback for AI keeping hand.
     * @param onMulliganTake Callback for AI taking mulligan.
     * @param onBottomCards Callback for AI choosing bottom cards.
     * @return The AI player's EntityId and PlayerSession.
     */
    fun createAiOpponent(
        gameSession: GameSession,
        setCode: String? = null,
        onActionReady: (EntityId, GameAction, String?) -> Unit,
        onMulliganKeep: (EntityId) -> Unit,
        onMulliganTake: (EntityId) -> Unit,
        onBottomCards: (EntityId, List<EntityId>) -> Unit,
        /**
         * Fixed deck (card name → count) the AI must play instead of a generated sealed pool. Used
         * by deckless formats such as Momir Basic, where every seat plays the same 60 basics.
         * Null = the existing behaviour (generate a random sealed deck for [setCode]).
         */
        deckOverride: Map<String, Int>? = null,
        /**
         * The commander to place in the command zone when [deckOverride] is a commander deck, or both
         * halves of a partner pair (CR 702.124b).
         */
        commanderCardNames: List<String> = emptyList(),
        /**
         * The AI's cards outside the game (CR 400.11a) to go with [deckOverride] — a generated
         * deck's leftover pool or wishboard, Momir's shared wishboard. Ignored without an override:
         * a deck generated here brings the rest of its own sealed pool.
         */
        sideboard: Map<String, Int> = emptyMap(),
        /** The printings the host picked for the AI's deck and commanders, card name → printing. */
        printings: Map<String, com.wingedsheep.sdk.model.PrintingRef> = emptyMap(),
        supplementary: SupplementaryDecks = SupplementaryDecks(),
    ): PlayerSession {
        require(isEnabled) { "AI is not enabled. Set game.ai.enabled=true." }

        val aiPlayerId = EntityId("ai-${UUID.randomUUID().toString().take(8)}")
        val persona = randomAiPersona()
        val aiName = persona.displayName + if (gameProperties.ai.mode.trim().equals("jev", ignoreCase = true)) " (Jev)" else ""

        val controller = createController(aiPlayerId, gameSession)

        val (playerSession, identity) = registerAiSession(
            gameSession = gameSession,
            aiPlayerId = aiPlayerId,
            playerName = aiName,
            avatar = persona.avatar,
            controller = controller,
            onActionReady = onActionReady,
            onMulliganKeep = onMulliganKeep,
            onMulliganTake = onMulliganTake,
            onBottomCards = onBottomCards,
        )

        // Deckless formats (Momir Basic) supply a fixed deck; otherwise quick games generate a
        // sealed deck, using the same set as the human player when one was provided.
        val generated = deckOverride?.let { GeneratedDeck(it, sideboard = sideboard) }
            ?: deckGenerator.generateDeck(setCode ?: deckGenerator.randomSetCode())
        val aiDeck = generated.deckList
        gameSession.addPlayer(
            playerSession,
            com.wingedsheep.gameserver.deck.DeckPrintings.apply(aiDeck, printings),
            commanderCardNames = commanderCardNames,
            sideboard = generated.sideboard,
            commanderPrintings = printings,
            supplementary = supplementary,
        )

        // Give the AI knowledge of its deck composition
        controller.setDeckList(aiDeck)

        // Store persistence info
        gameSession.setPlayerPersistenceInfo(aiPlayerId, aiName, identity.token, isAi = true)

        logger.info("Created AI opponent ({}) for game {} [mode={}]",
            aiPlayerId.value, gameSession.sessionId, gameProperties.ai.mode)
        return playerSession
    }

    /**
     * Wire an AI opponent into an existing dev-scenario seat.
     *
     * Unlike [createAiOpponent], this does NOT generate a fresh `ai-<uuid>` entity or call
     * `gameSession.addPlayer(...)` — the player entity (with all its zones and life total) was
     * already built by [com.wingedsheep.gameserver.controller.DevScenarioController]'s
     * `ScenarioBuilder` and lives in the injected GameState under the supplied [aiPlayerId].
     *
     * Dev scenarios always use the in-process engine AI, never the LLM controller: scenarios
     * have no deck list to ground prompts against, the engine AI reads zones straight from
     * GameState, and we don't want test runs to need API keys or burn LLM tokens.
     *
     * @return the AI's [PlayerSession] (also added to [GameSession.players]).
     */
    fun wireAiForDevScenario(
        gameSession: GameSession,
        aiPlayerId: EntityId,
        playerName: String,
        onActionReady: (EntityId, GameAction, String?) -> Unit,
        onMulliganKeep: (EntityId) -> Unit,
        onMulliganTake: (EntityId) -> Unit,
        onBottomCards: (EntityId, List<EntityId>) -> Unit
    ): PlayerSession {
        // Only check the master toggle — engine AI doesn't need the LLM API key that
        // [isEnabled] also gates on, so dev scenarios run even when the server is
        // configured for LLM mode without a key.
        require(gameProperties.ai.enabled) { "AI is not enabled. Set game.ai.enabled=true." }

        val controller = EngineAiPlayerController(
            cardRegistry = cardRegistry,
            playerId = aiPlayerId,
            gameStateProvider = { gameSession.getStateSnapshot() },
            // Scenarios are the sharpest use of the local testing mode — a hand-built position is
            // exactly where you want to read what the AI made of it.
            insightSink = aiInsightService.sinkFor(gameSession.sessionId, aiPlayerId),
        )

        val (playerSession, identity) = registerAiSession(
            gameSession = gameSession,
            aiPlayerId = aiPlayerId,
            playerName = playerName,
            controller = controller,
            onActionReady = onActionReady,
            onMulliganKeep = onMulliganKeep,
            onMulliganTake = onMulliganTake,
            onBottomCards = onBottomCards,
        )

        // Add the AI to gameSession.players so player1/player2 accessors and broadcastStateUpdate see it.
        // (No addPlayer — that requires a deck list, but the dev scenario already injected the full state.)
        gameSession.associatePlayer(playerSession)
        gameSession.setPlayerPersistenceInfo(aiPlayerId, playerName, identity.token, isAi = true)

        logger.info("Wired AI ({}) into dev scenario {} [engine mode forced]",
            aiPlayerId.value, gameSession.sessionId)
        return playerSession
    }

    /**
     * Create an AI PlayerIdentity for use in a tournament lobby.
     * The AI session is created with no-op callbacks initially — they'll be wired
     * when a tournament match starts via [wireAiForGame].
     *
     * @param modelOverride Optional LLM model override for this specific AI player.
     * @return The AI PlayerIdentity, registered in SessionRegistry.
     */
    fun createAiIdentity(modelOverride: String? = null): PlayerIdentity {
        require(isEnabled) { "AI is not enabled. Set game.ai.enabled=true." }
        requireCredentialedOverride(modelOverride)

        val aiPlayerId = EntityId("ai-${UUID.randomUUID().toString().take(8)}")
        val aiProperties = gameProperties.ai

        // Use a placeholder controller — will be replaced when match starts
        val controller = createController(aiPlayerId, modelOverride = modelOverride)

        // No game yet, so no callbacks and no step gate — [wireAiForGame] replaces this session
        // wholesale once a match starts.
        val aiSession = buildAiSession(aiPlayerId, controller, gameSession = null)

        val effectiveModel = modelOverride ?: if (gameProperties.ai.isLlmMode) gameProperties.ai.model else null
        val modelSuffix = effectiveModel?.substringAfterLast('/')?.let { " ($it)" } ?: ""
        val suffix = if (gameProperties.ai.mode.trim().equals("jev", ignoreCase = true) && modelOverride == null) " (Jev)" else modelSuffix
        val persona = randomAiPersona()
        val aiName = persona.displayName + suffix
        val identity = PlayerIdentity(
            token = "ai-token-${UUID.randomUUID().toString().take(8)}",
            playerId = aiPlayerId,
            playerName = aiName,
            isAi = true,
            aiModelOverride = modelOverride
        )
        identity.avatar = persona.avatar
        identity.webSocketSession = aiSession

        val playerSession = PlayerSession(
            webSocketSession = aiSession,
            playerId = aiPlayerId,
            playerName = aiName,
            avatar = persona.avatar,
        )
        sessionRegistry.register(identity, aiSession, playerSession)

        // Track this AI identity so we know which players are AI
        aiPlayerIds.add(aiPlayerId)

        val modelInfo = if (modelOverride != null) "model=$modelOverride" else "model=${aiProperties.model}"
        logger.info("Created AI identity: {} ({}) [mode={}, {}]", identity.playerName, aiPlayerId.value, aiProperties.mode, modelInfo)
        return identity
    }

    /**
     * Re-establish in-memory AI tracking for a [PlayerIdentity] that was loaded from
     * Redis on server startup. The persisted identity has `isAi = true` and (optionally)
     * an `aiModelOverride`, but no live [AiWebSocketSession] (those aren't persisted).
     *
     * This adds the player back to [aiPlayerIds], creates a fresh placeholder
     * [AiWebSocketSession] with no-op callbacks (real ones get wired by `wireAiForGame`
     * when a match starts), and re-registers it in [SessionRegistry] so message routing
     * and `identity.isConnected` work again.
     */
    fun rehydrateAiIdentity(identity: PlayerIdentity) {
        require(identity.isAi) { "rehydrateAiIdentity called on non-AI identity ${identity.playerName}" }
        if (!isEnabled) {
            logger.warn("AI is disabled but recovered AI identity {}; AI players will not act.",
                identity.playerName)
            return
        }

        val aiPlayerId = identity.playerId
        val aiProperties = gameProperties.ai

        val modelOverride = usableModelOverride(
            identity.aiModelOverride,
            "rehydrating AI identity ${identity.playerName}"
        )
        val controller = createController(aiPlayerId, modelOverride = modelOverride)
        // Replaced when a match (or draft) wires this AI, so no callbacks and no step gate here.
        val aiSession = buildAiSession(aiPlayerId, controller, gameSession = null)

        identity.webSocketSession = aiSession
        val playerSession = PlayerSession(
            webSocketSession = aiSession,
            playerId = aiPlayerId,
            playerName = identity.playerName,
            avatar = identity.avatar,
        )
        sessionRegistry.register(identity, aiSession, playerSession)

        aiPlayerIds.add(aiPlayerId)

        logger.info("Rehydrated AI identity: {} ({}) [model={}]",
            identity.playerName, aiPlayerId.value, modelOverride ?: aiProperties.model)
    }

    /**
     * Wire an AI player's session for a specific tournament match.
     * Replaces the no-op callbacks with ones that feed actions into the given GameSession.
     */
    fun wireAiForGame(
        gameSession: GameSession,
        aiPlayerId: EntityId,
        deckList: Map<String, Int>?,
        onActionReady: (EntityId, GameAction, String?) -> Unit,
        onMulliganKeep: (EntityId) -> Unit,
        onMulliganTake: (EntityId) -> Unit,
        onBottomCards: (EntityId, List<EntityId>) -> Unit
    ) {
        val identity = sessionRegistry.getAllIdentities().find { it.playerId == aiPlayerId }
        val oldSession = identity?.webSocketSession as? AiWebSocketSession
        if (oldSession != null) {
            oldSession.shutdown()
        }

        val aiProperties = gameProperties.ai
        val modelOverride = usableModelOverride(
            lookupModelOverride(aiPlayerId),
            "wiring AI ${aiPlayerId.value} for game ${gameSession.sessionId}"
        )
        val controller = createController(aiPlayerId, gameSession, modelOverride)

        // Give the AI knowledge of its deck composition
        if (deckList != null) {
            controller.setDeckList(deckList)
        }

        val newSession = buildAiSession(
            aiPlayerId = aiPlayerId,
            controller = controller,
            gameSession = gameSession,
            onActionReady = onActionReady,
            onMulliganKeep = onMulliganKeep,
            onMulliganTake = onMulliganTake,
            onBottomCards = onBottomCards,
        )

        // Update identity and registry to use the new session
        identity?.webSocketSession = newSession
        if (identity != null) {
            val playerSession = PlayerSession(
                webSocketSession = newSession,
                playerId = aiPlayerId,
                playerName = identity.playerName,
                avatar = identity.avatar,
            )
            sessionRegistry.setPlayerSession(newSession.id, playerSession)
        }

        // The transport delta cache belongs to the previous virtual session. A replacement
        // AiWebSocketSession has no synchronized ClientGameState yet, so force its first update
        // to be a full masked StateUpdate rather than a delta based on stale transport history.
        gameSession.clearLastSentState(aiPlayerId)

        trackSession(gameSession.sessionId, aiPlayerId, newSession)
        logger.info("Wired AI {} for game {} [mode={}]", aiPlayerId.value, gameSession.sessionId, aiProperties.mode)
    }

    /**
     * Adjust the per-decision thinking delay of an AI player's live session. Used by the
     * LLM-tournament pacing control to speed up / slow down an in-progress AI-vs-AI game.
     * No-op if the player isn't an AI or has no live session.
     */
    fun setThinkingDelay(aiPlayerId: EntityId, thinkingDelayMs: Long) {
        val ws = sessionRegistry.getAllIdentities()
            .firstOrNull { it.playerId == aiPlayerId }
            ?.webSocketSession as? AiWebSocketSession
        ws?.thinkingDelayMs = thinkingDelayMs
    }

    /** Set of all AI player IDs (persists across matches within a tournament). */
    private val aiPlayerIds = ConcurrentHashMap.newKeySet<EntityId>()

    /**
     * Check if a player is an AI.
     */
    fun isAiPlayer(playerId: EntityId): Boolean = playerId in aiPlayerIds

    /**
     * Whether AI seat [aiPlayerId] of [gameSessionId] wants to act in the window the auto-pass loop
     * is about to pass for it ([com.wingedsheep.ai.AiPlayerController.wantsPriority]).
     */
    fun aiWantsPriority(gameSessionId: String, aiPlayerId: EntityId, state: com.wingedsheep.engine.state.GameState): Boolean =
        activeSessions[gameSessionId]?.get(aiPlayerId)?.wantsPriority(state) == true

    /**
     * Clean up AI resources when a game ends.
     */
    fun cleanupGame(gameSessionId: String) {
        val sessions = activeSessions.remove(gameSessionId) ?: return
        sessions.values.forEach { it.shutdown() }
        logger.info("Cleaned up {} AI session(s) for game {}", sessions.size, gameSessionId)
    }

    /**
     * Check if a game has an AI player.
     */
    fun hasAiPlayer(gameSessionId: String): Boolean =
        activeSessions[gameSessionId]?.isNotEmpty() == true

}

/** An AI seat's table identity: its name (shown with the `[AI]` tag) and its preset portrait. */
data class AiPersona(val name: String, val avatar: String) {
    val displayName: String get() = "[AI] $name"
}
