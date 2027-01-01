package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.state.components.identity.entryChoices
import com.wingedsheep.engine.core.BeginFirstTurnContinuation
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.EffectProgram
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.LeylineDecisionContinuation
import com.wingedsheep.engine.core.LeylinePhaseContinuation
import com.wingedsheep.engine.core.OpeningHandDecisionContinuation
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.ProgramOrigin
import com.wingedsheep.engine.core.RestartAgendaContinuation
import com.wingedsheep.engine.core.TakeOpeningHandActionsContinuation
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.handlers.effects.SuppliedEntryCounter
import com.wingedsheep.engine.handlers.effects.ZoneEntryOptions
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.MulliganStateComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.BeginOnBattlefield
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * Resumes the opening-hand phase that runs once mulligans and bottoming are done (CR 103.6).
 *
 *  1. [OpeningHandDecisionContinuation]: the player's picks are queued as a
 *     [TakeOpeningHandActionsContinuation].
 *  2. [TakeOpeningHandActionsContinuation]: each card is revealed and its payoff run, or routed from
 *     hand to battlefield through [ZoneTransitionService] so the standard zone-change pipeline
 *     (controller assignment, [com.wingedsheep.engine.handlers.effects.PermanentEntryTracker], ETB
 *     replacements from other on-battlefield permanents, ZoneChangeEvent emission) fires. The
 *     latter enters with any printed counters, pauses for the card's own [EntersWithChoice]
 *     replacement if it has one (Leyline of Transformation: "As this enchantment enters, choose a
 *     creature type"), then runs its "if you do" rider (Gemstone Caverns: "exile a card from your
 *     hand").
 *  3. [LeylinePhaseContinuation], parked beneath both: asks the next player through
 *     [com.wingedsheep.engine.handlers.MulliganHandler.askNextOpeningHandQuestion], or begins the
 *     first turn when everyone has answered.
 */
class LeylineContinuationResumer(
    private val services: EngineServices
) : ContinuationResumerModule, AutoResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(OpeningHandDecisionContinuation::class, ::resumeOpeningHandDecision),
        resumer(LeylineDecisionContinuation::class, ::resumeLeylineDecision),
        resumer(RestartAgendaContinuation::class, ::resumeRestartAgenda)
    )

    /** One choice for a restarted game's conspiracies. [com.wingedsheep.engine.core.GameRestarter] asks for the next. */
    private fun resumeRestartAgenda(
        state: GameState,
        continuation: RestartAgendaContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val chosen = (response as? OptionChosenResponse)?.let { continuation.options.getOrNull(it.optionIndex) }
            ?: return ExecutionResult.error(state, "Expected one of the offered options")
        return checkForMore(services.gameRestarter.withAgenda(state, continuation, chosen), emptyList())
    }

    override fun autoResumers(): List<AutoResumer<*>> = listOf(
        autoResumer(LeylinePhaseContinuation::class) { state, _, events, checkForMore ->
            continueLeylinePhase(state, events, checkForMore)
        },
        autoResumer(TakeOpeningHandActionsContinuation::class) { state, continuation, events, checkForMore ->
            takeNextOpeningHandAction(state, continuation, events, checkForMore)
        },
        autoResumer(BeginFirstTurnContinuation::class) { state, _, events, checkForMore ->
            mergeAndContinue(
                services.mulliganHandler.startFirstTurn(state, emptyList(), services.turnManager, untapStep = true),
                events, checkForMore
            )
        }
    )

    private fun resumeOpeningHandDecision(
        state: GameState,
        continuation: OpeningHandDecisionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected a card selection for the opening-hand question")
        }
        val playerId = continuation.playerId
        val answered = state.updateEntity(playerId) { container ->
            val mullState = container.get<MulliganStateComponent>() ?: MulliganStateComponent()
            container.with(mullState.copy(openingHandAsked = true, pendingLeylineCardIds = emptyList()))
        }
        return checkForMore(
            answered.pushContinuation(TakeOpeningHandActionsContinuation(playerId, response.selectedCards)), emptyList()
        )
    }

    private fun resumeLeylineDecision(
        state: GameState,
        continuation: LeylineDecisionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for leyline decision")
        }
        val playerId = continuation.playerId
        // Whether the player said yes or no, the choice for this specific card is resolved.
        var next = state.updateEntity(playerId) { container ->
            val mullState = container.get<MulliganStateComponent>() ?: return@updateEntity container
            container.with(mullState.copy(pendingLeylineCardIds = mullState.pendingLeylineCardIds - continuation.leylineCardId))
        }
        // A game saved before the phase was parked beneath its questions has to pick it up here.
        if (next.peekContinuation() != LeylinePhaseContinuation) next = next.pushContinuation(LeylinePhaseContinuation)
        if (response.choice) {
            next = next.pushContinuation(TakeOpeningHandActionsContinuation(playerId, listOf(continuation.leylineCardId)))
        }
        return checkForMore(next, emptyList())
    }

    private fun takeNextOpeningHandAction(
        state: GameState,
        continuation: TakeOpeningHandActionsContinuation,
        events: List<GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val playerId = continuation.playerId
        val hand = state.getHand(playerId)
        val left = continuation.cardIds.dropWhile { it !in hand }
        val cardId = left.firstOrNull() ?: return checkForMore(state, events)
        val parked = state.pushContinuation(continuation.copy(cardIds = left.drop(1)))
        val reveal = openingHandRevealOf(parked, cardId)
        return if (reveal != null) revealFromOpeningHand(parked, playerId, cardId, reveal, events, checkForMore)
            else beginOnBattlefield(parked, playerId, cardId, events, checkForMore)
    }

    /**
     * "Yes" to a begin-on-battlefield action (CR 103.6a): route the card from hand to the battlefield
     * through the standard zone-change pipeline, with any [BeginOnBattlefield.counters] as part of
     * its entry. Owner == controller for these starts; the card already exists with its
     * CardComponent + OwnerComponent (it was instantiated at init).
     *
     * What follows is queued as frames rather than run inline, so that a pause anywhere resumes it in
     * order: the rest of the walk already waits at the bottom of [state]'s stack, then the card's "if
     * you do" rider ([BeginOnBattlefield.then], an [EffectProgram] with the card as source and its
     * owner as controller), and the card's own as-enters choice, if it has one, on top — the choice
     * is part of the entry, so it is made before the rider runs. With no choice, the frames are
     * drained at once.
     */
    private fun beginOnBattlefield(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        events: List<GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val start = beginOnBattlefieldOf(state, cardId)
        val transition = services.zones.moveToZone(
            state = state,
            entityId = cardId,
            destinationZone = Zone.BATTLEFIELD,
            options = ZoneEntryOptions(
                controllerId = playerId,
                entryCounters = start?.counters.orEmpty().map { (type, count) ->
                    SuppliedEntryCounter(counterType = type, count = count)
                },
                entryCounterSourceId = cardId,
                entryCounterEffectControllerId = playerId,
            )
        )
        val allEvents = events + transition.events

        var parked = transition.state
        start?.then?.let { rider ->
            val context = EffectContext(sourceId = cardId, controllerId = playerId)
            parked = parked.pushContinuation(
                EffectProgram.queued(listOf(rider), context, ProgramOrigin.BuiltBy("BeginOnBattlefield", null))
            )
        }

        pauseForEntersWithChoice(
            parked, playerId, cardId, transition.events
        )?.let { return ExecutionResult.propagatePause(it.state, events + it.events) }
        return checkForMore(parked, allEvents)
    }

    /**
     * A leyline that just entered from the opening hand still makes its own "as this enters,
     * choose …" choice (CR 614.12) — the card is on the battlefield, but the chosen value has to be
     * recorded before anything reads it. Reuses the shared on-battlefield entry seam
     * ([PermanentEntryReplacements.pauseForEntersWithChoice], also used by played lands and
     * definition-minted tokens), whose resumer stores the value, chains to any further choice, and
     * fires the entry's ETB triggers off a synthesized [ZoneChangeEvent].
     *
     * Because that resumer owns the entry triggers, [transitionEvents] is forwarded *without* the
     * entry [ZoneChangeEvent]. The settle boundary runs trigger detection over a paused resume's
     * events, so carrying it would fire every enters-the-battlefield trigger twice.
     *
     * The card's rider and the rest of the walk already wait on [state]'s stack, so they resume once
     * the choice (and any chained choice) resolves.
     *
     * @return the paused result, or `null` when the card has no as-enters choice (or it can't be
     *   presented) and the walk should simply continue.
     */
    private fun pauseForEntersWithChoice(
        state: GameState,
        playerId: EntityId,
        leylineCardId: EntityId,
        transitionEvents: List<GameEvent>
    ): ExecutionResult? {
        val cardComponent = state.getEntity(leylineCardId)?.get<CardComponent>() ?: return null
        val cardDef = services.cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return null
        val firstChoice = cardDef.entryChoices(state, leylineCardId, playerId, services.predicateEvaluator.conditions)
            .sortedBy { it.choiceType.ordinal }
            .firstOrNull() ?: return null

        return PermanentEntryReplacements.pauseForEntersWithChoice(
            state = state,
            entityId = leylineCardId,
            controllerId = playerId,
            cardComponent = cardComponent,
            choice = firstChoice,
            fromZone = Zone.HAND,
            entryOldObject = transitionEvents.filterIsInstance<ZoneChangeEvent>().firstOrNull { it.entityId == leylineCardId }?.oldObject,
            entryNewObject = transitionEvents.filterIsInstance<ZoneChangeEvent>().firstOrNull { it.entityId == leylineCardId }?.newObject,
            carryEvents = transitionEvents.filterNot {
                it is ZoneChangeEvent && it.entityId == leylineCardId
            },
            cardNameOptions = if (firstChoice.choiceType.isCardName) {
                PermanentEntryReplacements.cardNameOptions(state, services.cardRegistry, playerId, firstChoice)
            } else emptyList(),
        )
    }

    /** The card's opening-hand reveal payoff, or null when its opening-hand action is a leyline start. */
    private fun openingHandRevealOf(state: GameState, cardId: EntityId): Effect? {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        val script = services.cardRegistry.getCard(cardComponent.cardDefinitionId)?.script ?: return null
        return script.openingHandReveal?.takeUnless { script.beginOnBattlefield != null }
    }

    private fun beginOnBattlefieldOf(state: GameState, cardId: EntityId): BeginOnBattlefield? {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        return services.cardRegistry.getCard(cardComponent.cardDefinitionId)?.script?.beginOnBattlefield
    }

    /**
     * "You may reveal this card from your opening hand. If you do, …" (CR 103.6b): reveal the card
     * to every player — it stays in hand — then run the card's payoff with the card as source and
     * its owner as controller. The payoff is normally a delayed trigger, which CR 603.7a lets a
     * player action create.
     *
     * The rest of the walk already waits on [state]'s stack, so it goes on after the payoff even
     * should that ever pause for a decision.
     */
    private fun revealFromOpeningHand(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        effect: Effect,
        before: List<GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val card = state.getEntity(cardId)?.get<CardComponent>()
        val name = card?.name ?: "Unknown"
        val revealed = CardsRevealedEvent(
            revealingPlayerId = playerId,
            cardIds = listOf(cardId),
            cardNames = listOf(name),
            imageUris = listOf(card?.imageUri),
            source = name,
            revealToSelf = false
        )
        val result = services.effectExecutorRegistry
            .execute(state, effect, EffectContext(sourceId = cardId, controllerId = playerId))
            .orNothing()
            .toExecutionResult()
        return mergeAndContinue(result, before + revealed, checkForMore)
    }

    /** Ask the next player about their opening hand, or finish the phase. */
    private fun continueLeylinePhase(
        state: GameState,
        events: List<GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        services.mulliganHandler.askNextOpeningHandQuestion(state)?.let { asked ->
            return ExecutionResult.propagatePause(asked.state, events + asked.events)
        }
        return mergeAndContinue(
            services.mulliganHandler.beginFirstTurn(state, emptyList(), services.turnManager),
            events, checkForMore
        )
    }
}
