package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.MulliganStateComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * Handles mulligan-related actions during game setup.
 *
 * The mulligan process follows the London Mulligan rule:
 * 1. Players draw 7 cards
 * 2. Each player (in turn order) decides to keep or mulligan
 * 3. If mulligan: shuffle hand into library, draw 7 again
 * 4. After all players keep, each player who mulliganed puts N cards
 *    on the bottom of their library (where N counts only mulligans beyond the free allowance)
 *
 * ## Usage
 * The handler processes three action types:
 * - [TakeMulligan]: Player shuffles hand back and redraws
 * - [KeepHand]: Player accepts current hand
 * - [BottomCards]: Player puts cards on bottom after keeping
 */
class MulliganHandler(
    /**
     * Card registry used to look up [com.wingedsheep.sdk.model.CardDefinition]s during the
     * leyline phase. Mulligan and bottoming themselves don't need the registry — it's only
     * consulted when scanning a player's opening hand for leyline-marked cards once all
     * players have kept and bottomed.
     */
    private val cardRegistry: CardRegistry? = null,
    /**
     * Runs the remaining instructions of an ability that restarted the game (CR 726.4) before the
     * new game's first turn — see [beginFirstTurn].
     */
    private val effectExecutor: ((GameState, Effect, EffectContext) -> EffectResult)? = null,
    /**
     * Evaluates a begin-on-battlefield action's [com.wingedsheep.sdk.model.BeginOnBattlefield.onlyIf]
     * ("and you're not the starting player") when the opening hands are scanned. Without it a
     * conditional action is never offered.
     */
    private val conditionEvaluator: ConditionEvaluator? = null
) {

    /**
     * Check if the game is still in mulligan phase.
     */
    fun isInMulliganPhase(state: GameState): Boolean {
        return state.turnOrder.any { playerId ->
            val mullState = getMulliganState(state, playerId)
            !mullState.hasKept
        }
    }

    /**
     * Check if any players need to bottom cards after keeping.
     */
    fun needsBottomCards(state: GameState): Boolean {
        return state.turnOrder.any { playerId ->
            val mullState = getMulliganState(state, playerId)
            mullState.hasKept && mullState.cardsToBottom > 0
        }
    }

    /** Backup Plan returns unchosen hands before any mulligan or opening-hand action. */
    private fun chooseOpeningHand(
        state: GameState,
        playerId: EntityId,
        handIndex: Int,
        mullState: MulliganStateComponent,
    ): Pair<GameState, List<GameEvent>>? {
        if (handIndex !in 0..mullState.extraHands) return null
        var selected = state
        val events = mutableListOf<GameEvent>()
        if (mullState.extraHands > 0) {
            val start = if (handIndex == 0) 0 else mullState.startingHandSize + 7 * (handIndex - 1)
            val count = if (handIndex == 0) mullState.startingHandSize else 7
            val hand = ZoneKey(playerId, Zone.HAND)
            val library = ZoneKey(playerId, Zone.LIBRARY)
            for ((index, id) in state.getZone(hand).withIndex()) {
                if (index in start until start + count) continue
                val oldObject = selected.removeFromZone(hand, id).objectRef(id)
                selected = selected.moveToZone(id, hand, library)
                events += ZoneChangeEvent(
                    entityId = id,
                    entityName = selected.getEntity(id)?.get<CardComponent>()?.name ?: "Unknown",
                    fromZone = Zone.HAND,
                    toZone = Zone.LIBRARY,
                    ownerId = playerId,
                    oldObject = oldObject,
                    newObject = selected.objectRef(id)
                )
            }
            selected = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                .clearLibraryReveals(selected, playerId)
            val cards = selected.getZone(library)
            val (order, next) = selected.nextRandom { shuffle(cards) }
            selected = next.reorderZone(library, order).updateEntity(playerId) {
                it.with(mullState.copy(extraHands = 0))
            }
            events += LibraryShuffledEvent(playerId, ShuffleCause.GAME_SETUP)
        }
        return selected to events
    }

    /**
     * Handle a TakeMulligan action.
     */
    fun handleTakeMulligan(
        state: GameState,
        action: TakeMulligan
    ): ExecutionResult {
        val playerId = action.playerId
        val mullState = getMulliganState(state, playerId)

        // Validate player can mulligan
        if (mullState.hasKept) {
            return ExecutionResult.error(state, "Player has already kept their hand")
        }

        if (!mullState.canMulligan) {
            return ExecutionResult.error(state, "Cannot mulligan - hand size would be 0")
        }

        val (chosen, handEvents) = chooseOpeningHand(state, playerId, action.handIndex, mullState)
            ?: return ExecutionResult.error(state, "Invalid opening hand")
        val events = handEvents.toMutableList()
        var newState = chosen

        // Exiling a hand is a separate action available while a mulligan is still possible.
        if (action.exileAndRedraw && !canExileAndRedraw(newState, playerId)) {
            return ExecutionResult.error(state, "No card in hand permits an exile and redraw")
        }
        val destination = if (action.exileAndRedraw) Zone.EXILE else Zone.LIBRARY
        val destinationKey = ZoneKey(playerId, destination)
        val handKey = ZoneKey(playerId, Zone.HAND)
        val libraryKey = ZoneKey(playerId, Zone.LIBRARY)
        val hand = newState.getZone(handKey)

        for (cardId in hand) {
            newState = newState.removeFromZone(handKey, cardId)
            val oldObjectRef = newState.objectRef(cardId)
            newState = newState.addToZone(destinationKey, cardId)
            events.add(ZoneChangeEvent(
                entityId = cardId,
                entityName = newState.getEntity(cardId)?.get<CardComponent>()?.name ?: "Unknown",
                fromZone = Zone.HAND,
                toZone = destination,
                ownerId = playerId,
                oldObject = oldObjectRef,
                newObject = newState.objectRef(cardId)
            ))
        }

        if (!action.exileAndRedraw) {
            // 2. Shuffle library (clearing any per-card reveals first)
            newState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                .clearLibraryReveals(newState, playerId)
            val (shuffledLibrary, shuffledState) = newState.nextRandom { shuffle(newState.getZone(libraryKey)) }
            newState = shuffledState.reorderZone(libraryKey, shuffledLibrary)
            events.add(LibraryShuffledEvent(playerId, ShuffleCause.MULLIGAN))

            // 3. Update mulligan count
            val newMullState = mullState.takeMulligan()
            newState = newState.updateEntity(playerId) { container ->
                container.with(newMullState)
            }
        }

        val drawCount = if (action.exileAndRedraw) hand.size else mullState.startingHandSize
        val drawnCardIds = mutableListOf<EntityId>()

        repeat(drawCount) {
            val library = newState.getZone(libraryKey)
            if (library.isNotEmpty()) {
                val cardId = library.first()
                drawnCardIds.add(cardId)
                newState = newState.removeFromZone(libraryKey, cardId)
                val oldObjectRef = newState.objectRef(cardId)
                newState = newState.addToZone(handKey, cardId)

                events.add(ZoneChangeEvent(
                    entityId = cardId,
                    entityName = newState.getEntity(cardId)
                        ?.get<CardComponent>()?.name ?: "Unknown",
                    fromZone = Zone.LIBRARY,
                    toZone = Zone.HAND,
                    ownerId = playerId,
                    oldObject = oldObjectRef,
                    newObject = newState.objectRef(cardId)
                ))
            }
        }

        if (drawnCardIds.isNotEmpty()) {
            val cardNames = drawnCardIds.map { newState.getEntity(it)?.get<CardComponent>()?.name ?: "Card" }
            events.add(CardsDrawnEvent(playerId, drawnCardIds.size, drawnCardIds, cardNames))
        }

        return ExecutionResult.success(newState, events)
    }

    /**
     * Handle a KeepHand action.
     */
    fun handleKeepHand(
        state: GameState,
        action: KeepHand
    ): ExecutionResult {
        val playerId = action.playerId
        val mullState = getMulliganState(state, playerId)

        // Validate player hasn't already kept
        if (mullState.hasKept) {
            return ExecutionResult.error(state, "Player has already kept their hand")
        }

        val (selected, events) = chooseOpeningHand(state, playerId, action.handIndex, mullState)
            ?: return ExecutionResult.error(state, "Invalid opening hand")
        val newMullState = mullState.keep()
        val newState = selected.updateEntity(playerId) { container ->
            container.with(newMullState)
        }

        return ExecutionResult.success(newState, events)
    }

    /**
     * Handle a BottomCards action.
     */
    fun handleBottomCards(
        state: GameState,
        action: BottomCards
    ): ExecutionResult {
        val playerId = action.playerId
        val mullState = getMulliganState(state, playerId)

        if (!mullState.hasKept && !needsEarlyBottom(state, playerId)) {
            return ExecutionResult.error(state, "Player has not kept their hand yet")
        }

        // Validate correct number of cards
        if (action.cardIds.distinct().size != action.cardIds.size || action.cardIds.size != mullState.cardsToBottom) {
            return ExecutionResult.error(
                state,
                "Must put exactly ${mullState.cardsToBottom} cards on bottom, got ${action.cardIds.size}"
            )
        }

        // Validate cards are in player's hand
        val hand = state.getHand(playerId).toSet()
        val invalidCards = action.cardIds.filter { it !in hand }
        if (invalidCards.isNotEmpty()) {
            return ExecutionResult.error(state, "Cards not in hand: $invalidCards")
        }

        val events = mutableListOf<GameEvent>()
        var newState = state
        val handKey = ZoneKey(playerId, Zone.HAND)
        val libraryKey = ZoneKey(playerId, Zone.LIBRARY)

        // Move cards to bottom of library (in order specified)
        for (cardId in action.cardIds) {
            newState = newState.removeFromZone(handKey, cardId)
            // Add to bottom of library (end of list, since first() = top)
            val oldObjectRef = newState.objectRef(cardId)
            newState = newState.addToZone(libraryKey, cardId)

            events.add(ZoneChangeEvent(
                entityId = cardId,
                entityName = newState.getEntity(cardId)
                    ?.get<CardComponent>()?.name ?: "Unknown",
                fromZone = Zone.HAND,
                toZone = Zone.LIBRARY,
                ownerId = playerId,
                oldObject = oldObjectRef,
                newObject = newState.objectRef(cardId)
            ))
        }

        // A pre-keep action uses the reduced hand. A subsequent real mulligan must still
        // count every previous mulligan, including the one just paid for.
        val clearedMullState = if (mullState.hasKept) mullState.copy(mulligansTaken = 0)
            else mullState.copy(bottomedBeforeDecision = true)
        newState = newState.updateEntity(playerId) { container ->
            container.with(clearedMullState)
        }

        return ExecutionResult.success(newState, events)
    }

    private fun getMulliganState(state: GameState, playerId: EntityId): MulliganStateComponent {
        return state.getEntity(playerId)
            ?.get<MulliganStateComponent>()
            ?: MulliganStateComponent()
    }

    // =========================================================================
    // Leyline phase
    // =========================================================================

    /**
     * Populate each player's [MulliganStateComponent.pendingLeylineCardIds] by scanning
     * their opening hand for cards with an opening-hand action (CR 103.6): either a
     * [com.wingedsheep.sdk.model.CardScript.beginOnBattlefield] whose `onlyIf` holds now, or a
     * [com.wingedsheep.sdk.model.CardScript.openingHandReveal] payoff. Idempotent — sets `leylinePhaseStarted = true` so re-entry into the mulligan
     * completion path doesn't re-scan.
     *
     * Returns the updated state. Callers should then call [askNextOpeningHandQuestion].
     */
    fun initiateLeylinePhase(state: GameState): GameState {
        val registry = cardRegistry ?: return state
        var newState = state
        for (playerId in newState.turnOrder) {
            val mullState = getMulliganState(newState, playerId)
            if (mullState.leylinePhaseStarted) continue

            val hand = newState.getHand(playerId)
            val leylineCardIds = hand.filter { cardId ->
                val cardComponent = newState.getEntity(cardId)?.get<CardComponent>() ?: return@filter false
                val cardDef = registry.getCard(cardComponent.cardDefinitionId) ?: return@filter false
                val start = cardDef.script.beginOnBattlefield
                if (start != null) beginOnBattlefieldOffered(newState, start, playerId, cardId)
                else cardDef.script.openingHandReveal != null
            }

            val updatedMullState = mullState.copy(
                leylinePhaseStarted = true,
                pendingLeylineCardIds = leylineCardIds
            )
            newState = newState.updateEntity(playerId) { container ->
                container.with(updatedMullState)
            }
        }
        return newState
    }

    /**
     * Whether [start]'s condition lets [playerId] take the action with [cardId]. It is read once,
     * when the walk begins — before the first turn, with the starting player active.
     */
    private fun beginOnBattlefieldOffered(
        state: GameState,
        start: com.wingedsheep.sdk.model.BeginOnBattlefield,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val condition = start.onlyIf ?: return true
        val evaluator = conditionEvaluator ?: return false
        return evaluator.evaluate(state, condition, EffectContext(sourceId = cardId, controllerId = playerId))
    }

    /**
     * Ask the next player about their opening hand (CR 103.6: once mulligans are done, the starting
     * player takes their opening-hand actions first, then each other player in turn order), or
     * return null when everyone still in the game has answered.
     *
     * Every player is asked exactly once, whatever they hold: a question that came only with a
     * qualifying card, or once per card, would tell the table what is in a hidden hand. A player
     * with nothing to use gets an empty selection, whose only answer is the empty one.
     *
     * A [LeylinePhaseContinuation] is parked beneath the question, so the walk goes on after the
     * answer, and also when the player leaves the game instead of answering.
     */
    fun askNextOpeningHandQuestion(state: GameState): ExecutionResult? {
        for (playerId in state.apnapOrder) {
            val mullState = getMulliganState(state, playerId)
            if (mullState.openingHandQuestionPerCard) {
                val cardId = mullState.pendingLeylineCardIds.firstOrNull() ?: continue
                createLeylineDecision(state.pushContinuation(LeylinePhaseContinuation), playerId, cardId)?.let { return it }
            } else if (!mullState.openingHandAsked) {
                return createOpeningHandDecision(state.pushContinuation(LeylinePhaseContinuation), playerId, mullState.pendingLeylineCardIds)
            }
        }
        return null
    }

    /**
     * Try to advance the game past the mulligan/leyline setup.
     *
     * Called from [com.wingedsheep.engine.handlers.actions.mulligan.KeepHandHandler] and
     * [com.wingedsheep.engine.handlers.actions.mulligan.BottomCardsHandler] once their own
     * work completes. Three outcomes:
     *  - Mulligans/bottoming still pending → return the carried-through events; the next
     *    KeepHand / BottomCards action will resume the flow.
     *  - A player has yet to answer for their opening hand → pause with that question.
     *  - Setup is done → call [TurnManager.advanceStep] to start turn 1.
     *
     * Centralising the logic here keeps the two handlers from drifting and gives the leyline
     * phase a single point of truth.
     */
    fun tryAdvancePastMulliganPhase(
        state: GameState,
        events: List<GameEvent>,
        turnManager: TurnManager
    ): ExecutionResult {
        if (isInMulliganPhase(state) || needsBottomCards(state)) {
            return ExecutionResult.success(state, events)
        }

        val stateWithLeylineScan = initiateLeylinePhase(state)
        askNextOpeningHandQuestion(stateWithLeylineScan)?.let { asked ->
            return ExecutionResult.propagatePause(asked.state, events + asked.events)
        }

        return beginFirstTurn(stateWithLeylineScan, events, turnManager)
    }

    /**
     * The pre-game procedure is over: start the first turn. In a restarted game, the ability that
     * restarted it first finishes resolving and its remaining instructions are followed — Karn
     * Liberated puts the cards it left in exile onto the battlefield (CR 726.4). Nobody has priority
     * while they run, and whatever they trigger goes on the stack the first time a player would
     * receive priority, in the first upkeep.
     *
     * The turn-start snapshot is taken after them, so a permanent put onto the battlefield this way
     * has been under its controller's control continuously since their first turn began.
     *
     * If the instructions stop to ask a question, a [BeginFirstTurnContinuation] parked beneath
     * them starts the turn once they finish.
     */
    fun beginFirstTurn(state: GameState, events: List<GameEvent>, turnManager: TurnManager): ExecutionResult {
        val followUp = state.restartFollowUp
        val executor = effectExecutor
        if (followUp == null || executor == null) return startFirstTurn(state, events, turnManager)

        val parked = state.copy(restartFollowUp = null).pushContinuation(BeginFirstTurnContinuation)
        val result = executor(parked, followUp.effect, followUp.context)
        if (result.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(result.state, events + result.events)
        }
        val unparked = if (result.state.peekContinuation() == BeginFirstTurnContinuation) {
            result.state.popContinuation().second
        } else result.state
        return startFirstTurn(unparked, events + result.events, turnManager, untapStep = true)
    }

    /**
     * Begin the first turn, recording who controls what as it begins, and move on to its upkeep.
     *
     * The first turn's untap step is normally empty — nothing is on the battlefield yet. After a
     * restart's instructions have put permanents there it is not, so with [untapStep] it is
     * performed: those permanents untap and stop being summoning sick (CR 502.3, 302.6).
     */
    fun startFirstTurn(
        state: GameState,
        events: List<GameEvent>,
        turnManager: TurnManager,
        untapStep: Boolean = false,
    ): ExecutionResult {
        // Permanents put onto the battlefield before the game's first turn (Leylines, a Karn
        // restart) were put there during no one's turn, so they don't open turn 1's record.
        var current = ControlHistory.beginTurn(state.turnOrder.fold(state) { s, pid ->
            s.updateEntity(pid) {
                it.without<com.wingedsheep.engine.state.components.player.NontokenPermanentsPutOntoBattlefieldThisTurnComponent>()
            }
        })
        current = turnManager.startVariants(current)
        val stepEvents = mutableListOf<GameEvent>()
        if (untapStep) {
            val untap = turnManager.beginningPhaseManager.performUntapStep(current)
            if (untap.outcome !is Outcome.Done) return untap.copy(events = events + untap.events)
            current = untap.newState
            stepEvents += untap.events
        }
        val advanceResult = turnManager.advanceStep(current)
        return ExecutionResult.success(advanceResult.newState, events + stepEvents + advanceResult.events)
    }

    /** Ask [playerId] which of [cardIds], the cards in their opening hand with an action, to use. */
    private fun createOpeningHandDecision(state: GameState, playerId: EntityId, cardIds: List<EntityId>): ExecutionResult {
        val cards = cardIds.mapNotNull { id -> state.getEntity(id)?.get<CardComponent>()?.let { id to it } }
        val reveals = cards.count { (_, card) -> isOpeningHandReveal(card) }
        val single = cards.singleOrNull()?.second?.name
        // Only the decider reads any of this. Everyone else sees that a selection is open.
        val prompt = when {
            cards.isEmpty() -> "Use a card from your opening hand?"
            reveals == cards.size -> "Reveal ${single ?: "any of these cards"} from your opening hand?"
            reveals == 0 -> "Begin the game with ${single ?: "any of these cards"} on the battlefield?"
            else -> "Use any of these cards from your opening hand?"
        }
        return state.suspendForDecision(
            question = { id -> SelectCardsDecision(
                id = id,
                playerId = playerId,
                prompt = prompt,
                // No source: naming a card would give away what the question is about.
                context = DecisionContext(phase = DecisionPhase.CASTING),
                options = cards.map { it.first },
                minSelections = 0,
                maxSelections = cards.size,
                // A player takes their actions in any order they like (CR 103.6).
                ordered = cards.size > 1,
                declineLabel = when {
                    cards.isEmpty() -> "No card to use"
                    reveals == cards.size -> "Don't reveal"
                    else -> "Keep in hand"
                },
                optionHints = cards.associate { (id, card) -> id to openingHandText(card) }.ifEmpty { null },
                openingHand = true,
            ) },
            answer = OpeningHandDecisionContinuation(playerId)
        )
    }

    // A card offers the reveal (CR 103.6b) only when it has no begin-on-battlefield action;
    // no printed card carries both.
    private fun isOpeningHandReveal(card: CardComponent): Boolean {
        val script = cardRegistry?.getCard(card.cardDefinitionId)?.script ?: return false
        return script.beginOnBattlefield == null && script.openingHandReveal != null
    }

    /** The card's own opening-hand line, which names any condition, counter or rider it adds. */
    private fun openingHandText(card: CardComponent): String {
        val lines = card.oracleText.lines().filter { it.isNotBlank() }
        return lines.firstOrNull { "opening hand" in it } ?: lines.firstOrNull()
            ?: "If this card is in your opening hand, you may begin the game with it on the battlefield."
    }

    /**
     * Suspend for a specific leyline card in a player's opening hand: the question games asked once
     * per card before [MulliganStateComponent.openingHandQuestionPerCard] was retired. Only replays
     * recorded then still reach it.
     *
     * Returns null when the card no longer has a [CardComponent] (defensive — shouldn't happen).
     */
    private fun createLeylineDecision(state: GameState, playerId: EntityId, leylineCardId: EntityId): ExecutionResult? {
        val card = state.getEntity(leylineCardId)?.get<CardComponent>() ?: return null
        val cardName = card.name
        val isReveal = isOpeningHandReveal(card)
        val question = { decisionId: String -> YesNoDecision(
            id = decisionId,
            playerId = playerId,
            prompt = if (isReveal) "Reveal $cardName from your opening hand?"
                else "Begin the game with $cardName on the battlefield?",
            context = DecisionContext(
                sourceId = leylineCardId,
                sourceName = cardName,
                phase = DecisionPhase.CASTING,
                // Declining keeps the card in a hidden hand; the question must not name it.
                sourceIsPrivate = true,
            ),
            yesText = if (isReveal) "Reveal" else "Yes",
            noText = if (isReveal) "Don't reveal" else "No",
            hint = openingHandText(card)
        ) }
        val continuation = LeylineDecisionContinuation(
            playerId = playerId,
            leylineCardId = leylineCardId,
            cardName = cardName
        )
        return state.suspendForDecision(question, continuation)
    }

    companion object {
        // Usually the London bottom can wait until keep. With a pre-keep action the
        // distinction is observable (CR 103.5b), so complete the previous mulligan first.
        fun needsEarlyBottom(state: GameState, playerId: EntityId): Boolean =
            state.getEntity(playerId)?.get<MulliganStateComponent>()?.let {
                !it.hasKept && it.canMulligan && it.cardsToBottom > 0 && hasRedrawCard(state, playerId)
            } == true

        fun canExileAndRedraw(state: GameState, playerId: EntityId): Boolean =
            state.getEntity(playerId)?.get<MulliganStateComponent>()?.let {
                it.canMulligan && it.cardsToBottom == 0 && hasRedrawCard(state, playerId)
            } == true

        private fun hasRedrawCard(state: GameState, playerId: EntityId): Boolean =
            state.getHand(playerId).any { id ->
                state.getEntity(id)?.get<CardComponent>()?.baseFlags?.contains(AbilityFlag.EXILE_HAND_BEFORE_MULLIGAN) == true
            }

        /**
         * Opening hands are still being decided (CR 103.5): some player has yet to keep, or has kept
         * a mulligan hand and not yet put its cards on the bottom. Nobody has priority until they
         * are settled, so only mulligan decisions (and a concession) can be made.
         */
        fun openingHandsPending(state: GameState): Boolean = nextOpeningHandDecider(state) != null

        /**
         * The player whose opening-hand decision comes next, in turn order from the starting
         * player (CR 103.5), or `null` once every hand is settled. The mulligan actions carry no
         * priority, so this is who a host offers them to.
         */
        fun nextOpeningHandDecider(state: GameState): EntityId? = state.turnOrder.firstOrNull { playerId ->
            val mullState = state.getEntity(playerId)?.get<MulliganStateComponent>() ?: return@firstOrNull false
            !mullState.hasKept || mullState.cardsToBottom > 0
        }
    }
}
