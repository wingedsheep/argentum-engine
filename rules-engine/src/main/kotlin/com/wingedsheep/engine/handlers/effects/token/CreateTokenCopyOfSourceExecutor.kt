package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.copiableDoubleFacedComponent
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.departedSourceCopiableContainer
import com.wingedsheep.engine.handlers.effects.copy.CopyExceptionApplier
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfSourceEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for CreateTokenCopyOfSourceEffect.
 * Creates a token that's a copy of the source permanent (the permanent with this ability).
 *
 * The token copies the source's CardComponent (name, mana cost, types, stats, keywords, colors)
 * and uses the same cardDefinitionId so the engine picks up triggered/static abilities automatically.
 *
 * Because a copy has the copied card's abilities (CR 707.2), each token runs the copied card's
 * "enters with counters" (self + global — CR 614.1c) and "as this enters, choose …" (CR 614.12)
 * replacements, plus any granted riot (CR 702.136), via the shared [TokenEntryReplacements] /
 * [PermanentEntryReplacements] pipeline. A token owing an as-enters choice pauses; the rest of the
 * batch resumes through a
 * [com.wingedsheep.engine.core.CreateTokenCopyRemainingContinuation].
 */
class CreateTokenCopyOfSourceExecutor(
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler? = null,
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<CreateTokenCopyOfSourceEffect> {

    override val effectType: KClass<CreateTokenCopyOfSourceEffect> = CreateTokenCopyOfSourceEffect::class

    override fun execute(
        state: GameState,
        effect: CreateTokenCopyOfSourceEffect,
        context: EffectContext
    ): EffectResult {
        // "Created under your control instead" (Crafty Cutpurse, Gather Specimens) before any other
        // token replacement, judged on the copy's characteristics. No source to copy, no tokens.
        val sourceCard = copySource(state, context)?.copiableCardComponent()
        val controllerId = if (sourceCard == null) context.controllerId
        else when (val redirect = TokenCreationReplacementHelper.redirectController(
            state, context.controllerId, sourceCopyCharacteristics(sourceCard, effect, context, context.controllerId),
            context, effect, predicateEvaluator
        )) {
            is TokenControllerRedirect.Resolved -> redirect.controllerId
            is TokenControllerRedirect.Ask -> return redirect.result
        }
        // Token-count replacements (Doubling Season, Parallel Lives) apply to token copies too.
        // Applied once here, never by the token-by-token resume that re-enters createTokens.
        val prospective = sourceCard?.let { sourceCopyCharacteristics(it, effect, context, controllerId) }
            ?: return createTokens(state, effect, context, controllerId, effect.count)
        val count = TokenCreationReplacementHelper.applyCountReplacements(
            TokenEntryGroups.boardBefore(state, context), controllerId, effect.count, prospective, predicateEvaluator
        )
        // "If one or more tokens would be created under your control, that many … are created
        // instead" (Holo-Engineer) replaces token copies too; the copy's characteristics are what
        // its filter reads. The end-step exile rider still applies to the substitutes.
        TokenCreationReplacementHelper.substituteIfReplaced(
            state, prospective, controllerId, count, context, effect,
            predicateEvaluator, staticAbilityHandler, cardRegistry,
            riders = TokenRiders(exileAtStep = effect.exileAtStep),
        )?.let { return it }
        return createTokens(state, effect, context, controllerId, count)
    }

    /** The source whose copiable values the tokens copy — the live object, or its last-known state. */
    private fun copySource(state: GameState, context: EffectContext): ComponentContainer? {
        val sourceId = context.sourceId ?: return null
        return context.departedSourceCopiableContainer(state) ?: state.getEntity(sourceId)
    }

    /** The token copy's characteristics: the source's copiable values plus the "except …" clause. */
    private fun sourceCopyCharacteristics(
        sourceCard: CardComponent,
        effect: CreateTokenCopyOfSourceEffect,
        context: EffectContext,
        controllerId: EntityId,
    ): CardComponent =
        CopyExceptionApplier.apply(sourceCard, effect.copyExceptions, context.resolvingTriggeredAbility)
            .copy(ownerId = controllerId, isDoubleFaced = false)

    /**
     * Create [count] token copies of the effect's source. Split out of [execute] so the
     * enters-with-choice batch continuation can re-enter here to create the tokens still owed after
     * one paused for a player decision.
     */
    fun createTokens(
        state: GameState,
        effect: CreateTokenCopyOfSourceEffect,
        context: EffectContext,
        controllerId: EntityId,
        count: Int,
        firstIndex: Int = 0,
    ): EffectResult {
        val sourceId = context.sourceId
            ?: return EffectResult.success(state)
        val sourceContainer = copySource(state, context)
            ?: return EffectResult.success(state)

        val sourceCard = sourceContainer.copiableCardComponent()
            ?: return EffectResult.success(state)

        // The board before the creation event: see CreateTokenCopyOfTargetExecutor.
        val board = TokenEntryGroups.boardBefore(state, context)
        var newState = state
        val events = mutableListOf<GameEvent>()
        val createdTokens = mutableListOf<EntityId>()

        // The "except …" clause (CR 707.9b) — "it's not legendary", "it's an artifact in addition to
        // its other types", "it's 1/1" — in the shared vocabulary, applied by the one engine-side
        // implementation. Hoisted out of the loop: the view rebuilds itself on every read.
        val exceptions = effect.copyExceptions
        // Copy the source's CardComponent, re-homing the token to the controller. `isDoubleFaced`
        // is cleared, not inherited: a token is not a card (CR 111.1), so it never answers a
        // "double-faced card" question — see CreateTokenCopyOfTargetExecutor.
        val tokenCard = sourceCopyCharacteristics(sourceCard, effect, context, controllerId)

        val cappedCount = com.wingedsheep.engine.core.GameLimits.cappedTokenCount(count, "source-copy tokens")
        val mintedEntry = MintedEntry(cardRegistry, predicateEvaluator)
        mintedEntry.prepare(state, effect, context, controllerId, List(firstIndex + cappedCount) { tokenCard })?.let { return it }
        for (index in 0 until cappedCount) {
            val stateBeforeToken = newState
            val (tokenId, stateWithId) = newState.newEntity()
            newState = stateWithId

            val components = mutableListOf<Component>(
                tokenCard,
                TokenComponent,
                ControllerComponent(controllerId),
                SummoningSicknessComponent,
                EnteredThisTurnComponent
            )
            // CR 707.8a: a token copy of a double-faced permanent has both faces and enters
            // with the same face up as the source. Counters
            // are intentionally not copied (handled by the absence of CountersComponent copy
            // throughout this executor).
            sourceContainer.copiableDoubleFacedComponent {
                CopyExceptionApplier.apply(it, exceptions, context.resolvingTriggeredAbility).copy(ownerId = controllerId, isDoubleFaced = false)
            }?.let { components.add(it) }

            var container = ComponentContainer.of(*components.toTypedArray())
            // Toxic N / bushido N ride components, not the CardComponent — carry them over too.
            container = CopyExceptionApplier.withKeywordComponents(container, sourceContainer, exceptions, cardRegistry)

            // Add static abilities from the card definition (uses cardDefinitionId lookup)
            if (staticAbilityHandler != null) {
                container = staticAbilityHandler.addContinuousEffectComponent(container)
                container = staticAbilityHandler.addReplacementEffectComponent(container)
            }

            newState = newState.withEntity(tokenId, container)
            if (mintedEntry.refused(newState, tokenId, controllerId, tokenCard, firstIndex + index, context, board)) {
                newState = stateBeforeToken
                continue
            }

            // Add to battlefield
            newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.applyBeforeEntry(newState, tokenId, cardRegistry, predicateEvaluator, board)
            // A battlefield-entry replacement sends it elsewhere instead (Hallowed Moonlight).
            val diverted = TokenEntryRedirect.divert(newState, tokenId, board, predicateEvaluator, cardRegistry)
            if (diverted != null) {
                newState = diverted.state
                events.add(diverted.event)
                continue
            }
            newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
                .place(newState, controllerId, tokenId)

            // A token copy honors global "[filter] enter tapped" replacements (Authority of the
            // Consuls / Dauntless Dismantler on an opponent's token copy).
            newState = com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                .applyCreatedTokenEntryTap(newState, tokenId, controllerId, beforeEntry = board, predicateEvaluator = predicateEvaluator)
            val (arrived, arrivalEvents) = mintedEntry.arrive(newState, tokenId, controllerId, firstIndex + index, context, board)
            newState = arrived
            events.addAll(arrivalEvents)

            // As-enters "enters with counters" (CR 614.1c): the copied card's own EntersWithCounters
            // (a copy of a creature that "enters with a +1/+1 counter") plus global grants from other
            // permanents (Gev, Scaled Scorch). BattlefieldEntry.place skips this, so apply it here.
            val (afterCounters, counterEvents) = EntersWithReplacements.applyOnEntry(
                newState, tokenId, controllerId, cardRegistry,
                predicateEvaluator = predicateEvaluator, replacementSourceState = board
            )
            newState = afterCounters
            events.addAll(counterEvents)

            // As-enters "choose X as this enters" (CR 614.12) + granted riot (CR 702.136/702.136b):
            // pause for the player's decision. The entry ZoneChangeEvent is deliberately omitted on a
            // pause — the choice resumer synthesizes it after the choice resolves so ETB triggers fire
            // once. Counters already added ride along as carryEvents; the rest of the batch resumes
            // below the choice's continuation.
            val choicePlan = TokenEntryReplacements.firstEntersWithChoice(newState, tokenId, board, cardRegistry, predicateEvaluator = predicateEvaluator)
            if (choicePlan != null) {
                val remaining = cappedCount - (index + 1)
                var pausedState = newState
                if (remaining > 0) {
                    pausedState = newState.pushContinuation(
                        com.wingedsheep.engine.core.CreateTokenCopyRemainingContinuation(
                            effect = effect,
                            context = context,
                            controllerId = controllerId,
                            remaining = remaining,
                            firstIndex = firstIndex + index + 1,
                        )
                    )
                }
                val paused = PermanentEntryReplacements.pauseForEntersWithChoice(
                    state = pausedState,
                    entityId = tokenId,
                    controllerId = controllerId,
                    cardComponent = tokenCard,
                    choice = choicePlan.choice,
                    fromZone = null,
                    carryEvents = events,
                    syntheticRiot = choicePlan.syntheticRiot,
                    syntheticRiotRemaining = choicePlan.syntheticRiotRemaining,
                    entryGroup = TokenEntryGroups.group(context),
                )
                if (paused != null) return EffectResult.from(paused)
                // null → choice couldn't be presented; complete this token's entry normally.
            }

            // CR 714.2b/714.3a: a token copy of a Saga enters as a Saga and gets its on-enter lore
            // counter. BattlefieldEntry.place skips enters-with-counters setup, so apply the shared
            // Saga-entry helper (as the standard moveToZone pipeline does). No-op for non-Sagas.
            val (sagaState, sagaEvents) = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                .applySagaEntryIfNeeded(newState, tokenId, predicateEvaluator, replacementSourceState = board)
            newState = sagaState
            events.addAll(sagaEvents)

            // CR 306.5b: likewise a token copy of a planeswalker enters with the copied printed
            // loyalty (a copiable value, CR 707.2), or state-based actions (CR 704.5i) bin it on
            // arrival. No-op for non-planeswalkers.
            val (loyaltyState, loyaltyEvents) = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                .applyIntrinsicEntryCountersIfNeeded(newState, tokenId, controllerId, cardRegistry, predicateEvaluator = predicateEvaluator, replacementSourceState = board)
            newState = loyaltyState
            events.addAll(loyaltyEvents)

            events.add(
                ZoneChangeEvent(
                    entityId = tokenId,
                    entityName = tokenCard.name,
                    fromZone = null,
                    toZone = Zone.BATTLEFIELD,
                    ownerId = controllerId,
                    oldObject = null,
                    newObject = newState.objectRef(tokenId)
                )
            )
            createdTokens.add(tokenId)

            // If exileAtStep is set, create a delayed trigger to exile this created token
            // (Stormsplitter: "exile it at the beginning of the next end step").
            val exileStep = effect.exileAtStep
            if (exileStep != null) {
                val (delayedTriggerId, stateWithRoutingId) = newState.newRoutingId()
                newState = stateWithRoutingId.addDelayedTrigger(
                    DelayedTriggeredAbility(
                        id = delayedTriggerId,
                        effect = MoveToZoneEffect(EffectTarget.SpecificEntity(tokenId), Zone.EXILE),
                        fireAtStep = exileStep,
                        sourceId = sourceId,
                        objectReferences = context.objectReferences,
                        sourceName = sourceCard.name,
                        // The creating ability's controller, even when the copy went to someone else.
                        controllerId = context.controllerId
                    )
                )
            }
        }

        return EffectResult.success(newState, events)
    }
}
