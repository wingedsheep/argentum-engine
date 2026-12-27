package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.copiableDoubleFacedComponent
import com.wingedsheep.engine.handlers.effects.copy.CopyExceptionApplier
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.CreateTokenCopyRemainingContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantKeywordExecutor
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfEquippedCreatureEffect
import kotlin.reflect.KClass

/**
 * Executor for CreateTokenCopyOfEquippedCreatureEffect.
 * Creates a token that's a copy of the creature equipped by the source equipment.
 *
 * The source must have an AttachedToComponent pointing to a creature.
 * The token copies the creature's CardComponent. Optionally:
 * - Removes legendary supertype if [CreateTokenCopyOfEquippedCreatureEffect.removeLegendary] is true
 * - Grants haste if [CreateTokenCopyOfEquippedCreatureEffect.grantHaste] is true
 */
class CreateTokenCopyOfEquippedCreatureExecutor(
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler? = null,
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<CreateTokenCopyOfEquippedCreatureEffect> {

    override val effectType: KClass<CreateTokenCopyOfEquippedCreatureEffect> =
        CreateTokenCopyOfEquippedCreatureEffect::class

    override fun execute(
        state: GameState,
        effect: CreateTokenCopyOfEquippedCreatureEffect,
        context: EffectContext
    ): EffectResult {
        val equippedCard = equipped(state, context)?.copiableCardComponent()
            ?: return EffectResult.success(state) // Not equipped, do nothing

        // "Created under your control instead" (Crafty Cutpurse, Gather Specimens) before any other
        // token replacement, judged on the copied creature's copiable values.
        val controllerId = when (val redirect = TokenCreationReplacementHelper.redirectController(
            state, context.controllerId, equippedCard, context, effect, predicateEvaluator
        )) {
            is TokenControllerRedirect.Resolved -> redirect.controllerId
            is TokenControllerRedirect.Ask -> return redirect.result
        }

        val tokenCard = tokenCharacteristics(equippedCard, effect, controllerId)
        val count = TokenCreationReplacementHelper.applyCountReplacements(
            TokenEntryGroups.boardBefore(state, context), controllerId, 1, tokenCard, predicateEvaluator
        )

        // "If one or more tokens would be created under your control, that many … are created
        // instead" (Holo-Engineer) replaces the copy too. "That token gains haste" still reaches
        // the substitutes — they are the tokens the instruction created.
        TokenCreationReplacementHelper.substituteIfReplaced(
            state, tokenCard, controllerId, count, context, effect,
            predicateEvaluator, staticAbilityHandler, cardRegistry,
        )?.let { substituted ->
            if (!effect.grantHaste || substituted.outcome !is com.wingedsheep.engine.core.Outcome.Done) return substituted
            var hasted = substituted.state
            val hasteEvents = substituted.updatedCollections[com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS].orEmpty()
                .flatMap { tokenId ->
                    val grant = GrantKeywordExecutor().execute(hasted,
                        GrantKeywordEffect(Keyword.HASTE.name, EffectTarget.SpecificEntity(tokenId), Duration.Permanent), context)
                    hasted = grant.state
                    grant.events
                }
            return substituted.copy(state = hasted, events = substituted.events + hasteEvents)
        }

        return createTokens(state, effect, context, controllerId, count)
    }

    /** The creature the source was attached to before the creation event; a token of it may have devoured that one since. */
    private fun equipped(state: GameState, context: EffectContext): ComponentContainer? {
        val board = TokenEntryGroups.boardBefore(state, context)
        val attachedTo = context.sourceId?.let { board.getEntity(it) }?.get<AttachedToComponent>() ?: return null
        return board.getEntity(attachedTo.targetId)
    }

    private fun exceptionsOf(effect: CreateTokenCopyOfEquippedCreatureEffect) = CopyExceptions(
        removedSupertypes = if (effect.removeLegendary) setOf(Supertype.LEGENDARY) else emptySet(),
    )

    /**
     * The equipped creature's copiable values as the token has them. `isDoubleFaced` is cleared, not
     * inherited: a token is not a card (CR 111.1) — see CreateTokenCopyOfTargetExecutor.
     */
    private fun tokenCharacteristics(
        equippedCard: CardComponent, effect: CreateTokenCopyOfEquippedCreatureEffect, controllerId: EntityId,
    ): CardComponent = CopyExceptionApplier.apply(equippedCard, exceptionsOf(effect))
        .copy(ownerId = controllerId, isDoubleFaced = false)

    /**
     * Create [count] copies of the equipped creature. The tokens still owed after one paused for a
     * choice as it entered are created by re-entering here, [firstIndex] being the creation-order
     * index of the first of them.
     */
    fun createTokens(
        state: GameState,
        effect: CreateTokenCopyOfEquippedCreatureEffect,
        context: EffectContext,
        controllerId: EntityId,
        count: Int,
        firstIndex: Int = 0,
    ): EffectResult {
        val equippedContainer = equipped(state, context) ?: return EffectResult.success(state)
        val equippedCard = equippedContainer.copiableCardComponent() ?: return EffectResult.success(state)
        val exceptions = exceptionsOf(effect)
        val tokenCard = tokenCharacteristics(equippedCard, effect, controllerId)

        val cappedCount = GameLimits.cappedTokenCount(count, "equipped-copy tokens")
        val mintedEntry = MintedEntry(cardRegistry, predicateEvaluator)
        mintedEntry.prepare(state, effect, context, controllerId, List(firstIndex + cappedCount) { tokenCard })?.let { return it }

        // The board before the creation event: see CreateTokenCopyOfTargetExecutor.
        val board = TokenEntryGroups.boardBefore(state, context)
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (index in firstIndex until firstIndex + cappedCount) {
            val stateBeforeToken = newState
            val (tokenId, stateWithId) = stateBeforeToken.newEntity()
            newState = stateWithId

            val components = mutableListOf<Component>(
                tokenCard,
                TokenComponent,
                ControllerComponent(controllerId),
                SummoningSicknessComponent
            )

            // CR 707.8a: a token copy of a double-faced permanent has both faces and enters
            // with the same face up as the source.
            equippedContainer.copiableDoubleFacedComponent {
                CopyExceptionApplier.apply(it, exceptions).copy(ownerId = controllerId, isDoubleFaced = false)
            }?.let { components.add(it) }

            var container = ComponentContainer.of(*components.toTypedArray())
            // Toxic N / bushido N ride components, not the CardComponent — carry them over too.
            container = CopyExceptionApplier.withKeywordComponents(container, equippedContainer, CopyExceptions.None, cardRegistry)

            // Add static abilities from the card definition
            if (staticAbilityHandler != null) {
                container = staticAbilityHandler.addContinuousEffectComponent(container)
                container = staticAbilityHandler.addReplacementEffectComponent(container)
            }

            newState = newState.withEntity(tokenId, container)
            if (mintedEntry.refused(newState, tokenId, controllerId, tokenCard, index, context, board)) {
                newState = stateBeforeToken
                continue
            }

            // Add to battlefield
            newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.applyBeforeEntry(newState, tokenId, cardRegistry, predicateEvaluator, board)
            // A battlefield-entry replacement sends it elsewhere instead (Hallowed Moonlight).
            val diverted = TokenEntryRedirect.divert(newState, tokenId, board, predicateEvaluator, cardRegistry)
            if (diverted != null) {
                newState = diverted.state
                events += diverted.event
                continue
            }
            newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
                .place(newState, controllerId, tokenId)

            // Helm grants haste separately from its copy exception, so it survives face changes
            // without becoming part of the token's copiable text.
            val hasteEvents = if (effect.grantHaste) {
                val grant = GrantKeywordExecutor().execute(newState,
                    GrantKeywordEffect(Keyword.HASTE.name, EffectTarget.SpecificEntity(tokenId), Duration.Permanent), context)
                newState = grant.state
                grant.events
            } else emptyList()

            // A token copy honors global "[filter] enter tapped" replacements (Authority of the
            // Consuls / Dauntless Dismantler on an opponent's token copy).
            newState = com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                .applyCreatedTokenEntryTap(newState, tokenId, controllerId, beforeEntry = board, predicateEvaluator = predicateEvaluator)
            val (arrived, arrivalEvents) = mintedEntry.arrive(newState, tokenId, controllerId, index, context, board)
            newState = arrived

            // As-enters "enters with counters" (CR 614.1c): the copied creature's own EntersWithCounters
            // (a copy of a creature that "enters with a +1/+1 counter") plus global grants from other
            // permanents (Gev, Scaled Scorch). BattlefieldEntry.place skips this, so apply it here.
            val (afterCounters, entryCounterEvents) = com.wingedsheep.engine.handlers.effects.EntersWithReplacements
                .applyOnEntry(newState, tokenId, controllerId, cardRegistry, predicateEvaluator = predicateEvaluator, replacementSourceState = board)
            newState = afterCounters
            val counterEvents = hasteEvents + arrivalEvents + entryCounterEvents

            // As-enters "choose X as this enters" (CR 614.12) + granted riot (CR 702.136): pause for the
            // player's decision. The entry ZoneChangeEvent is omitted on a pause (the choice resumer
            // synthesizes it after the choice resolves so ETB triggers fire once); counters ride along as
            // carryEvents, and the tokens still owed are created once the choice is made.
            val choicePlan = com.wingedsheep.engine.handlers.effects.token.TokenEntryReplacements
                .firstEntersWithChoice(newState, tokenId, board, cardRegistry, predicateEvaluator = predicateEvaluator)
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

            val entry = ZoneChangeEvent(
                entityId = tokenId,
                entityName = tokenCard.name,
                fromZone = null,
                toZone = Zone.BATTLEFIELD,
                ownerId = controllerId,
                oldObject = null,
                newObject = newState.objectRef(tokenId)
            )

            // CR 714.2b/714.3a: if the copied permanent is a Saga (e.g. an Enchantment Creature — Saga),
            // the token enters as a Saga with its on-enter lore counter. BattlefieldEntry.place skips
            // enters-with-counters setup, so apply the shared Saga-entry helper. No-op for non-Sagas.
            val (sagaState, sagaEvents) = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                .applySagaEntryIfNeeded(newState, tokenId, predicateEvaluator, replacementSourceState = board)

            // CR 306.5b: the equipped creature can be a planeswalker card animated by its own ability
            // (Gideon Blackblade) — the copy keeps the printed planeswalker types and loyalty (copiable
            // values, CR 707.2) but not the animation, so it needs its loyalty counters or state-based
            // actions (CR 704.5i) bin it on arrival. No-op for non-planeswalkers.
            val (loyaltyState, loyaltyEvents) = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                .applyIntrinsicEntryCountersIfNeeded(sagaState, tokenId, controllerId, cardRegistry, predicateEvaluator = predicateEvaluator, replacementSourceState = board)

            newState = loyaltyState
            events += counterEvents + entry + sagaEvents + loyaltyEvents
        }
        return EffectResult.success(newState, events)
    }
}
