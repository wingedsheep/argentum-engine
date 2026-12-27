package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.copiableDoubleFacedComponent
import com.wingedsheep.engine.handlers.effects.copy.CopyExceptionApplier
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfChosenPermanentEffect
import kotlin.reflect.KClass

/**
 * Executor for CreateTokenCopyOfChosenPermanentEffect.
 *
 * Finds permanents matching the filter that the controller controls,
 * presents a selection decision, then creates a token copy of the chosen permanent.
 */
class CreateTokenCopyOfChosenPermanentExecutor(
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler? = null,
    private val decisionHandler: DecisionHandler = DecisionHandler(),
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<CreateTokenCopyOfChosenPermanentEffect> {

    override val effectType: KClass<CreateTokenCopyOfChosenPermanentEffect> =
        CreateTokenCopyOfChosenPermanentEffect::class

    override fun execute(
        state: GameState,
        effect: CreateTokenCopyOfChosenPermanentEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        val sourceId = context.sourceId
        val sourceName = sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }

        // Find matching permanents the controller controls
        val filter = effect.filter.youControl()
        val candidates = BattlefieldFilterUtils.findMatchingOnBattlefield(
            state, filter, PredicateContext(controllerId = controllerId),
            predicateEvaluator = predicateEvaluator
        )

        if (candidates.isEmpty()) {
            return EffectResult.success(state)
        }

        // Re-run after a token-substitution question: the permanent was already chosen.
        val alreadyChosen = context.pipeline.chosenValues[CHOSEN_PERMANENT_KEY]
            ?.let { id -> candidates.firstOrNull { it.value == id } }
        if (alreadyChosen != null || candidates.size == 1) {
            // Auto-select the only option
            return createTokenCopy(
                state, alreadyChosen ?: candidates.first(), controllerId, staticAbilityHandler, cardRegistry,
                predicateEvaluator = predicateEvaluator, effect = effect, context = context
            )
        }

        // Present choice to the player
        val continuation = CreateTokenCopyOfChosenContinuation(
            controllerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            effect = effect,
            effectContext = context,
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = "Choose a ${effect.filter.description} you control to copy",
            options = candidates,
            minSelections = 1,
            maxSelections = 1,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            useTargetingUI = true,
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    companion object {
        /** Records the chosen permanent so a re-run after a token-substitution question skips the choice. */
        private const val CHOSEN_PERMANENT_KEY = "__tokenCopyOfChosenPermanent"

        /**
         * Create a token copy of the chosen permanent, used by both the executor
         * (auto-select) and the continuation resumer.
         *
         * With the resolving [effect] and its [context], a token-substitution replacement
         * (Holo-Engineer) gets a look at the copy first; a substitution question re-runs [effect]
         * with the chosen permanent remembered, so the player isn't asked to choose it again.
         */
        fun createTokenCopy(
            state: GameState,
            chosenId: EntityId,
            controllerId: EntityId,
            staticAbilityHandler: StaticAbilityHandler? = null,
            cardRegistry: CardRegistry? = null,
            predicateEvaluator: PredicateEvaluator,
            effect: CreateTokenCopyOfChosenPermanentEffect,
            context: EffectContext,
        ): EffectResult {
            val chosenCard = state.getEntity(chosenId)?.copiableCardComponent() ?: return EffectResult.success(state)
            // "Created under your control instead" (Crafty Cutpurse) before any other token
            // replacement. A redirect question re-runs [effect] with the chosen permanent remembered.
            val remembered = context.copy(pipeline = context.pipeline.copy(
                chosenValues = context.pipeline.chosenValues + (CHOSEN_PERMANENT_KEY to chosenId.value)
            ))
            val tokenControllerId = when (val redirect = TokenCreationReplacementHelper.redirectController(
                state, controllerId, chosenCard, remembered, effect, predicateEvaluator
            )) {
                is TokenControllerRedirect.Resolved -> redirect.controllerId
                is TokenControllerRedirect.Ask -> return redirect.result
            }
            val prospective = chosenCard.copy(ownerId = tokenControllerId, isDoubleFaced = false)
            val count = TokenCreationReplacementHelper.applyCountReplacements(
                TokenEntryGroups.boardBefore(state, remembered), tokenControllerId, 1, prospective, predicateEvaluator
            )
            TokenCreationReplacementHelper.substituteIfReplaced(
                state, prospective, tokenControllerId, count, remembered, effect,
                predicateEvaluator, staticAbilityHandler, cardRegistry,
            )?.let { return it }
            return createTokens(
                state, tokenControllerId, staticAbilityHandler, cardRegistry, predicateEvaluator, effect, remembered, count
            )
        }

        /**
         * Create [count] copies of the permanent [context] remembers as chosen. The tokens still owed
         * after one paused for a choice as it entered are created by re-entering here, [firstIndex]
         * being the creation-order index of the first of them.
         */
        fun createTokens(
            state: GameState,
            controllerId: EntityId,
            staticAbilityHandler: StaticAbilityHandler?,
            cardRegistry: CardRegistry?,
            predicateEvaluator: PredicateEvaluator,
            effect: CreateTokenCopyOfChosenPermanentEffect,
            context: EffectContext,
            count: Int,
            firstIndex: Int = 0,
        ): EffectResult {
            // The board before the creation event: see CreateTokenCopyOfTargetExecutor.
            val board = TokenEntryGroups.boardBefore(state, context)
            // An earlier token of the event may have devoured the permanent it copies.
            val chosenContainer = context.pipeline.chosenValues[CHOSEN_PERMANENT_KEY]
                ?.let { id -> board.getEntity(EntityId(id)) }
                ?: return EffectResult.success(state)
            val chosenCard = chosenContainer.copiableCardComponent()
                ?: return EffectResult.success(state)

            // Copy the chosen permanent's CardComponent. `isDoubleFaced` is cleared, not inherited:
            // a token is not a card (CR 111.1) — see CreateTokenCopyOfTargetExecutor.
            val tokenCard = chosenCard.copy(ownerId = controllerId, isDoubleFaced = false)

            val cappedCount = GameLimits.cappedTokenCount(count, "chosen-copy tokens")
            val mintedEntry = cardRegistry?.let { MintedEntry(it, predicateEvaluator) }
            mintedEntry?.prepare(state, effect, context, controllerId, List(firstIndex + cappedCount) { tokenCard })
                ?.let { return it }

            var newState = state
            val events = mutableListOf<GameEvent>()
            for (index in firstIndex until firstIndex + cappedCount) {
                val stateBeforeToken = newState
                val (tokenId, stateWithId) = stateBeforeToken.newEntity()

                var container = ComponentContainer.of(
                    tokenCard,
                    TokenComponent,
                    ControllerComponent(controllerId),
                    SummoningSicknessComponent
                )
                // Toxic N / bushido N ride components, not the CardComponent — carry them over too.
                container = CopyExceptionApplier.withKeywordComponents(container, chosenContainer, CopyExceptions.None, cardRegistry)

                // CR 707.8a: a token copy of a double-faced permanent has both faces and enters
                // with the same face up as the source.
                chosenContainer.copiableDoubleFacedComponent {
                    it.copy(ownerId = controllerId, isDoubleFaced = false)
                }?.let { container = container.with(it) }

                // Add static abilities from the card definition
                if (staticAbilityHandler != null) {
                    container = staticAbilityHandler.addContinuousEffectComponent(container)
                    container = staticAbilityHandler.addReplacementEffectComponent(container)
                }

                newState = stateWithId.withEntity(tokenId, container)
                if (mintedEntry?.refused(newState, tokenId, controllerId, tokenCard, index, context, board) == true) {
                    newState = stateBeforeToken
                    continue
                }
                if (cardRegistry != null) newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.applyBeforeEntry(newState, tokenId, cardRegistry, predicateEvaluator, board)
                // A battlefield-entry replacement sends it elsewhere instead (Hallowed Moonlight).
                val diverted = TokenEntryRedirect.divert(newState, tokenId, board, predicateEvaluator, cardRegistry)
                if (diverted != null) {
                    newState = diverted.state
                    events += diverted.event
                    continue
                }
                newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
                    .place(newState, controllerId, tokenId)

                // A token copy honors global "[filter] enter tapped" replacements (Authority of the
                // Consuls taps an opponent's token copy of a creature).
                newState = com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                    .applyCreatedTokenEntryTap(newState, tokenId, controllerId, beforeEntry = board, predicateEvaluator = predicateEvaluator)
                val (arrived, arrivalEvents) = mintedEntry?.arrive(newState, tokenId, controllerId, index, context, board)
                    ?: (newState to emptyList())
                newState = arrived

                // As-enters "enters with counters" (CR 614.1c): the copied card's own EntersWithCounters
                // (a copy of a creature that "enters with a +1/+1 counter") plus global grants from other
                // permanents (Gev, Scaled Scorch). Fall back to the global-only path when no registry is
                // available (the token's own definition can't be resolved without it).
                val (stateWithCounters, ownCounterEvents) = if (cardRegistry != null) {
                    EntersWithReplacements.applyOnEntry(newState, tokenId, controllerId, cardRegistry, predicateEvaluator = predicateEvaluator, replacementSourceState = board)
                } else {
                    EntersWithReplacements.applyGlobal(newState, tokenId, controllerId, cardRegistry, predicateEvaluator = predicateEvaluator, replacementSourceState = board)
                }
                newState = stateWithCounters
                val counterEvents = arrivalEvents + ownCounterEvents

                // As-enters "choose X as this enters" (CR 614.12) + granted riot (CR 702.136): pause for
                // the player's decision. The entry ZoneChangeEvent is omitted on a pause (the choice resumer
                // synthesizes it after the choice resolves so ETB triggers fire once); counters ride
                // along, and the tokens still owed are created once the choice is made.
                if (cardRegistry != null) {
                    val choicePlan = TokenEntryReplacements.firstEntersWithChoice(newState, tokenId, board, cardRegistry, predicateEvaluator = predicateEvaluator)
                    if (choicePlan != null) {
                        val remaining = firstIndex + cappedCount - (index + 1)
                        val pausedState = if (remaining == 0) newState else newState.pushContinuation(
                            CreateTokenCopyRemainingContinuation(effect, context, controllerId, remaining, firstIndex = index + 1)
                        )
                        val paused = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
                            .pauseForEntersWithChoice(
                                state = pausedState,
                                entityId = tokenId,
                                controllerId = controllerId,
                                cardComponent = tokenCard,
                                choice = choicePlan.choice,
                                fromZone = null,
                                carryEvents = events + counterEvents,
                                syntheticRiot = choicePlan.syntheticRiot,
                                syntheticRiotRemaining = choicePlan.syntheticRiotRemaining,
                                entryGroup = TokenEntryGroups.group(context),
                            )
                        if (paused != null) return EffectResult.from(paused)
                    }
                }

                val event = ZoneChangeEvent(
                    entityId = tokenId,
                    entityName = tokenCard.name,
                    fromZone = null,
                    toZone = Zone.BATTLEFIELD,
                    ownerId = controllerId,
                    oldObject = null,
                    newObject = newState.objectRef(tokenId)
                )

                // CR 714.2b/714.3a: a token copy of a Saga enters as a Saga with its on-enter lore
                // counter. BattlefieldEntry.place skips enters-with-counters setup, so apply the shared
                // Saga-entry helper (as the standard moveToZone pipeline does). No-op for non-Sagas.
                val (sagaState, sagaEvents) = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                    .applySagaEntryIfNeeded(newState, tokenId, predicateEvaluator, replacementSourceState = board)

                // CR 306.5b: likewise a token copy of a planeswalker enters with the copied printed
                // loyalty (a copiable value, CR 707.2), or state-based actions (CR 704.5i) bin it on
                // arrival. No-op for non-planeswalkers.
                val (loyaltyState, loyaltyEvents) = cardRegistry?.let { registry ->
                    com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                        .applyIntrinsicEntryCountersIfNeeded(sagaState, tokenId, controllerId, registry, predicateEvaluator = predicateEvaluator, replacementSourceState = board)
                } ?: (sagaState to emptyList())

                newState = loyaltyState
                events += listOf(event) + counterEvents + sagaEvents + loyaltyEvents
            }
            return EffectResult.success(newState, events)
        }
    }
}
