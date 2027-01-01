package com.wingedsheep.gym

import com.wingedsheep.ai.engine.AutomaticResolutionLimitException
import com.wingedsheep.ai.engine.DecisionResponder
import com.wingedsheep.ai.engine.GameSimulator
import com.wingedsheep.ai.engine.SimulationResult
import com.wingedsheep.ai.engine.TrivialDecisions
import com.wingedsheep.ai.engine.requireNoAutomaticResolutionStop
import com.wingedsheep.ai.engine.evaluation.BoardEvaluator
import com.wingedsheep.ai.engine.evaluation.CompositeBoardEvaluator
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.evaluation.CardAdvantage
import com.wingedsheep.ai.engine.evaluation.LifeDifferential
import com.wingedsheep.ai.engine.evaluation.Tempo
import com.wingedsheep.ai.engine.evaluation.ThreatAssessment
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.MulliganHandler
import com.wingedsheep.engine.legalactions.EnumerationMode
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId

/**
 * A stateful game environment for AI agents, MCTS, and reinforcement learning.
 *
 * Wraps the rules engine's immutable [GameState] + [ActionProcessor] into a
 * mutable environment with a simple `reset` / `step` / `legalActions` API.
 *
 * ## Key properties
 *
 * - **Forkable for MCTS:** [fork] creates a new environment pointing at the same
 *   immutable [GameState]. Since state is never mutated in place, forking is free.
 * - **Decision-aware:** When an action pauses for a [PendingDecision], the environment
 *   exposes it via [pendingDecision] and [decisionOptions]. The caller submits a
 *   [SubmitDecision] action through [step] to continue.
 * - **No server dependencies:** Runs entirely within the rules-engine module.
 *
 * ## Usage
 *
 * ```kotlin
 * val env = GameEnvironment.create(cardRegistry)
 * env.reset(GameConfig(
 *     players = listOf(PlayerConfig("Alice", deck1), PlayerConfig("Bob", deck2)),
 *     skipMulligans = true
 * ))
 *
 * while (!env.isTerminal) {
 *     val actions = env.legalActions()
 *     val chosen = actions.random() // or policy network, MCTS, etc.
 *     val result = env.step(chosen.action)
 * }
 *
 * println("Winner: ${env.winnerId}")
 * ```
 *
 * ## MCTS usage
 *
 * ```kotlin
 * fun mcts(env: GameEnvironment, iterations: Int): LegalAction {
 *     val actions = env.legalActions()
 *     val scores = DoubleArray(actions.size)
 *     repeat(iterations) { i ->
 *         val idx = i % actions.size
 *         val child = env.fork()
 *         child.step(actions[idx].action)
 *         scores[idx] += rollout(child)
 *     }
 *     return actions[scores.indices.maxBy { scores[it] }]
 * }
 *
 * fun rollout(env: GameEnvironment): Double {
 *     val playerId = env.agentToAct ?: return env.evaluate(env.playerIds[0])
 *     while (!env.isTerminal) {
 *         val actions = env.legalActions()
 *         env.step(actions.random().action)
 *     }
 *     return env.evaluate(playerId)
 * }
 * ```
 */
class GameEnvironment private constructor(
    /**
     * The card-definition authority used by this environment and every [fork].
     *
     * External search and observation adapters often need card definitions alongside the
     * environment's state. They should derive that dependency here instead of accepting a second
     * registry that might disagree with the one used by action processing and legal enumeration.
     */
    val cardRegistry: CardRegistry,
    private val processor: ActionProcessor,
    private val enumerator: LegalActionEnumerator,
    private val evaluator: BoardEvaluator,
    private val simulator: GameSimulator
) {
    // =========================================================================
    // State
    // =========================================================================

    /** Current immutable game state. */
    var state: GameState = GameState()
        private set

    /** Player entity IDs in turn order, set after [reset]. */
    var playerIds: List<EntityId> = emptyList()
        private set

    /** Cumulative events since the last [reset]. */
    var events: List<GameEvent> = emptyList()
        private set

    /** Events from the most recent [step] or [stepExactlyOne] call. */
    var lastStepEvents: List<GameEvent> = emptyList()
        private set

    /** Total number of actions submitted since [reset]. */
    var stepCount: Int = 0
        private set

    /**
     * Why the engine rejected the most recent submission, or `null` when it was accepted.
     *
     * An illegal action leaves the state untouched, which on its own is indistinguishable from an
     * action that legitimately changed nothing (declaring no attackers, passing priority). Callers
     * that must not swallow a rejection read this: the HTTP transport turns it into a 400, and MCTS
     * asserts on it, since a rejected decision edge would otherwise become a child node identical to
     * its parent and be searched as if it were progress.
     *
     * [step] is the only way to learn of its own rejection. [stepExactlyOne] also writes this field,
     * but its typed [ExactlyOneSubmissionResult.Rejected] is the better read: it carries the
     * offending action alongside the reason, and it cannot be forgotten the way a field can.
     */
    var lastRejection: String? = null
        private set

    // =========================================================================
    // Queries
    // =========================================================================

    /** True if the game has ended (someone won, drew, or decked out). */
    val isTerminal: Boolean get() = state.gameOver

    /** The winner's entity ID, or null if the game is ongoing or a draw. */
    val winnerId: EntityId? get() = state.winnerId

    /**
     * The player who currently needs to act: the one with a pending decision, the next to decide
     * on an opening hand (nobody has priority before the first turn), or the priority holder.
     */
    val agentToAct: EntityId?
        get() = state.pendingDecision?.playerId
            ?: MulliganHandler.nextOpeningHandDecider(state)
            ?: state.priorityPlayerId

    /** Non-null when the engine is paused waiting for a player decision. */
    val pendingDecision: PendingDecision? get() = state.pendingDecision

    /** Current turn number. */
    val turnNumber: Int get() = state.turnNumber

    // =========================================================================
    // Core API
    // =========================================================================

    /**
     * Initialize a new game and return the opening state.
     *
     * Replaces any existing game state. With a mulligan phase the first actions are each player's
     * keep or mulligan, then the cards they put on the bottom ([legalActions] offers them). Set
     * [GameConfig.skipMulligans] to `true` for training runs where you don't want the mulligan
     * phase: every hand is kept and the game opens at the opening-hand actions (CR 103.6) or the
     * first upkeep, as it would after the last keep. Every seat is asked about its opening hand;
     * a seat with no card to use has one answer, which is given here as [step] would.
     */
    fun reset(config: GameConfig): StepResult {
        val initializer = GameInitializer(cardRegistry)
        val initResult = initializer.initializeGame(config)
        val begun = answerForced(processor.beginGame(initResult.state, initResult.events))
        state = begun.state
        playerIds = initResult.playerIds
        events = begun.events
        lastStepEvents = begun.events
        lastRejection = null
        stepCount = 0
        return buildStepResult(begun.events)
    }

    /** [begun] with each question that has only one legal answer answered. */
    private tailrec fun answerForced(begun: ExecutionResult): ExecutionResult {
        val decision = begun.state.pendingDecision ?: return begun
        val answer = TrivialDecisions.responseFor(decision) ?: return begun
        val next = processor.process(begun.state, SubmitDecision(decision.playerId, answer)).result
        check(next.error == null) { "Forced answer to ${decision.prompt} was rejected: ${next.error}" }
        return answerForced(next.copy(events = begun.events + next.events))
    }

    /**
     * Submit an action and advance the game state.
     *
     * This processes the action through the engine and auto-resolves trivial
     * decisions (single-target, forced selections, mana autopay). It stops when:
     * - A non-trivial [PendingDecision] needs player input
     * - Priority returns to a player with meaningful choices
     * - The game ends
     *
     * @param action Any [GameAction] — typically a [LegalAction.action] from [legalActions],
     *               or a [SubmitDecision] when responding to a [pendingDecision].
     * @return [StepResult] with the new state, events, rewards, and termination flag.
     * @throws IllegalStateException if the game hasn't been started via [reset].
     * @throws AutomaticResolutionLimitException if automatic resolution exhausts its progress
     * guard; the environment is left at the pre-step state.
     */
    fun step(action: GameAction): StepResult {
        check(playerIds.isNotEmpty()) { "Call reset() before step()" }

        val simResult = if (action is SubmitDecision) {
            simulator.simulateDecision(state, action.response)
        } else {
            simulator.simulate(state, action)
        }.requireNoAutomaticResolutionStop("Gym step")

        state = simResult.state
        events = events + simResult.events
        lastStepEvents = simResult.events
        lastRejection = (simResult as? SimulationResult.Illegal)?.reason
        stepCount++

        return buildStepResult(simResult.events)
    }

    /**
     * Submit exactly one [action] through [ActionProcessor] and install its direct result.
     *
     * Unlike [step], this does not run simulator-driven automatic resolution: it never
     * synthesizes an additional [GameAction], decision response, or priority pass. The submitted
     * action may itself legitimately resolve the stack or advance the game (for example,
     * [PassPriority]). [ActionProcessor] remains the authoritative action boundary: it performs
     * the submitted action atomically and any resulting [PendingDecision] remains for the caller.
     * A rejected action is returned as [ExactlyOneSubmissionResult.Rejected], rather than being
     * represented as a game reward or outcome.
     */
    fun stepExactlyOne(action: GameAction): ExactlyOneSubmissionResult {
        check(playerIds.isNotEmpty()) { "Call reset() before stepExactlyOne()" }

        val result = processor.process(state, action).result
        stepCount++
        val rejection = result.error
        if (rejection != null) {
            lastStepEvents = result.events
            lastRejection = rejection
            return ExactlyOneSubmissionResult.Rejected(action, rejection)
        }

        state = result.state
        events = events + result.events
        lastStepEvents = result.events
        lastRejection = null
        return ExactlyOneSubmissionResult.Applied(buildStepResult(result.events))
    }

    /**
     * Enumerate all legal actions for the player who needs to act.
     *
     * Uses [EnumerationMode.ACTIONS_ONLY] to skip expensive auto-tap preview
     * computation (not needed for AI/MCTS).
     *
     * A forced-play decision exposes its normal cast/land templates. For other decisions this
     * returns an empty list — use
     * [decisionOptions] instead to get the available decision responses,
     * or construct a [SubmitDecision] manually.
     *
     * @return Legal actions for [agentToAct], or empty if no one has priority.
     */
    fun legalActions(): List<LegalAction> {
        val playerId = agentToAct ?: return emptyList()
        if (state.pendingDecision != null && state.pendingDecision !is com.wingedsheep.engine.core.PlayCardDecision) return emptyList()
        if (state.gameOver) return emptyList()
        return enumerator.enumerate(state, playerId, EnumerationMode.ACTIONS_ONLY)
    }

    /**
     * Evaluate the current board state from a player's perspective.
     *
     * Uses the engine's built-in composite evaluator (life, board presence,
     * card advantage, threats, tempo). Returns [Double.MAX_VALUE]/2 for wins,
     * -[Double.MAX_VALUE]/2 for losses.
     *
     * For terminal states, prefer checking [winnerId] directly.
     *
     * @param playerId The player whose perspective to evaluate from.
     * @return A score where higher is better for [playerId].
     */
    fun evaluate(playerId: EntityId): Double {
        return evaluator.evaluate(state, state.projectedState, playerId)
    }

    /**
     * Create a new environment forked from the current state.
     *
     * Since [GameState] is immutable, this is essentially free — the new
     * environment references the same state object. Mutations via [step]
     * on either environment are independent.
     *
     * This is the primary mechanism for MCTS tree expansion.
     */
    fun fork(): GameEnvironment {
        val forked = GameEnvironment(cardRegistry, processor, enumerator, evaluator, simulator)
        forked.state = state
        forked.playerIds = playerIds
        forked.events = emptyList() // forked environments start with clean event history
        forked.lastStepEvents = emptyList()
        forked.stepCount = stepCount
        return forked
    }

    /**
     * Restore this environment to a previously-captured [state] and roster.
     *
     * Intended for MCTS rollouts and the snapshot/restore flow in
     * `MultiEnvService`. Because [GameState] is fully immutable, this is an
     * O(1) reference swap — no deep copy.
     *
     * @param state The game state to install.
     * @param playerIds The player turn order associated with [state].
     * @param stepCount Optional step-counter to restore; defaults to 0.
     */
    fun restore(state: GameState, playerIds: List<EntityId>, stepCount: Int = 0) {
        this.state = state
        this.playerIds = playerIds
        this.events = emptyList()
        this.lastStepEvents = emptyList()
        this.lastRejection = null
        this.stepCount = stepCount
    }

    /**
     * Get the terminal reward for each player.
     *
     * - Win = +1.0
     * - Loss = -1.0
     * - Draw / ongoing = 0.0
     */
    fun terminalRewards(): Map<EntityId, Double> {
        if (!isTerminal) return playerIds.associateWith { 0.0 }
        return playerIds.associateWith { pid ->
            when (winnerId) {
                pid -> 1.0
                null -> 0.0 // draw
                else -> -1.0
            }
        }
    }

    // =========================================================================
    // Convenience
    // =========================================================================

    /**
     * Play a complete game with the given action selectors.
     *
     * Each selector maps a player ID to a function that picks an action from the
     * legal action list, or picks a decision response for pending decisions.
     * For players not in [agents], the built-in heuristic AI is used.
     *
     * @param config Game configuration.
     * @param agents Per-player action selectors.
     * @param maxSteps Safety limit to prevent infinite games (default 2000).
     * @return Final [StepResult] with terminal rewards.
     */
    fun playGame(
        config: GameConfig,
        agents: Map<EntityId, ActionSelector> = emptyMap(),
        maxSteps: Int = 2000
    ): StepResult {
        reset(config)

        while (!isTerminal && stepCount < maxSteps) {
            val player = agentToAct ?: break
            val selector = agents[player]

            val action = if (pendingDecision is PlayCardDecision) {
                val decision = pendingDecision as PlayCardDecision
                val actions = legalActions().filter { it.affordable && !it.hasUnfillableTargetRequirement }
                val chosen = selector?.selectAction(state, actions) ?: actions.first().action
                SubmitDecision(player, PlayCardResponse(decision.id, chosen))
            } else if (pendingDecision != null) {
                val decision = pendingDecision!!
                // A selector signals "I don't handle decisions" by throwing
                // UnsupportedOperationException (see RandomActionSelector); fall back to the
                // built-in responder in that case, as its contract promises.
                val response = try {
                    selector?.respondToDecision(state, decision)
                } catch (e: UnsupportedOperationException) {
                    null
                } ?: defaultDecisionResponder.respond(state, decision, player)
                SubmitDecision(player, response)
            } else {
                val actions = legalActions()
                if (actions.isEmpty()) break
                selector?.selectAction(state, actions) ?: actions.first { it.affordable }.action
            }

            step(action)
        }

        return buildStepResult(lastStepEvents)
    }

    // =========================================================================
    // Internal
    // =========================================================================

    private val defaultDecisionResponder: DecisionResponder by lazy {
        DecisionResponder(simulator, evaluator)
    }

    private fun buildStepResult(stepEvents: List<GameEvent>): StepResult {
        return StepResult(
            state = state,
            events = stepEvents,
            reward = terminalRewards(),
            terminated = isTerminal,
            truncated = false,
            agentToAct = agentToAct,
            pendingDecision = pendingDecision,
            info = StepInfo(
                turnNumber = turnNumber,
                stepCount = stepCount,
                winnerId = winnerId,
                phase = state.phase,
                step = state.step
            )
        )
    }

    companion object {
        /**
         * Create a new [GameEnvironment] with the default evaluator.
         *
         * @param cardRegistry Registry containing all card definitions to be used.
         * @param evaluator Board evaluator for [evaluate] calls. Defaults to the
         *                  engine's composite evaluator (life, board, cards, threats, tempo).
         */
        fun create(
            cardRegistry: CardRegistry,
            evaluator: BoardEvaluator = defaultEvaluator()
        ): GameEnvironment {
            val services = EngineServices(cardRegistry)
            val processor = ActionProcessor(services, computeUndo = false)
            val enumerator = services.legalActionEnumerator
            val simulator = GameSimulator(cardRegistry, processor, enumerator)
            return GameEnvironment(cardRegistry, processor, enumerator, evaluator, simulator)
        }

        /**
         * Default composite evaluator matching [com.wingedsheep.ai.engine.AIPlayer.defaultEvaluator].
         */
        fun defaultEvaluator(): BoardEvaluator = CompositeBoardEvaluator(
            listOf(
                1.0 to LifeDifferential,
                1.5 to BoardPresence,
                1.0 to CardAdvantage,
                1.2 to ThreatAssessment,
                0.6 to Tempo
            )
        )
    }
}
