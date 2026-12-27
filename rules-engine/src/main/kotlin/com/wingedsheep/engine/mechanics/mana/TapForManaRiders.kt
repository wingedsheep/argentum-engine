package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.event.SourceTriggerDoublers
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.PendingReplacementRider
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.AdditionalManaOnTap
import com.wingedsheep.sdk.scripting.BonusManaRecipient
import com.wingedsheep.sdk.scripting.TappedForManaType
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet

/**
 * The non-mana half of "whenever a [permanent] is tapped for mana, …" ([AdditionalManaOnSourceTap.rider])
 * for sources tapped to pay a cost: Overabundance's damage, Winter's Night's "doesn't untap".
 * [ManaSolver] already credits the payer's bonus mana, so only the rider runs here, plus the bonus a
 * borrowed permanent's own controller adds ([BonusManaRecipient.PERMANENT_CONTROLLER], and the
 * [AdditionalManaOnTap] of Auras on it), which is no part of the payment. A manual activation does it all in `ManaAbilityResolutionPipeline`.
 */
internal object TapForManaRiders {

    fun run(
        state: GameState,
        sourceId: EntityId,
        tapperId: EntityId,
        production: ManaProduction?,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    ): Pair<GameState, List<GameEvent>> {
        val (paid, auraEvents) = addBorrowedAuraMana(state, sourceId, tapperId, cardRegistry, predicateEvaluator, effectExecutor)
        val (ridden, riderEvents) = runSourceTapStatics(paid, sourceId, tapperId, production, cardRegistry, predicateEvaluator, effectExecutor)
        return ridden to auraEvents + riderEvents
    }

    /**
     * What the Auras on a borrowed permanent add for its controller (Dawn's Reflection on a land
     * tapped through Piracy). Nothing here can pause a payment, so the choice of an any-color bonus is
     * queued: it is asked before anyone gets priority, and the payer couldn't spend that mana anyway.
     */
    private fun addBorrowedAuraMana(
        state: GameState,
        sourceId: EntityId,
        tapperId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    ): Pair<GameState, List<GameEvent>> {
        if (!BorrowedManaAbilities.hasAny(state, tapperId)) return state to emptyList()
        val recipient = state.projectedState.getController(sourceId)?.takeIf { it != tapperId } ?: return state to emptyList()
        val doublers = SourceTriggerDoublers(cardRegistry, predicateEvaluator, predicateEvaluator.conditions)
        var current = state
        val events = mutableListOf<GameEvent>()
        for (auraId in state.getBattlefield()) {
            val aura = state.getEntity(auraId)?.takeIf { it.get<AttachedToComponent>()?.targetId == sourceId } ?: continue
            val statics = state.functioningCardDefinition(auraId, cardRegistry)?.script?.staticAbilities ?: continue
            for (bonus in statics.withTextChangesOf(state, auraId).filterIsInstance<AdditionalManaOnTap>()) {
                val auraController = state.projectedState.getController(auraId) ?: recipient
                val context = EffectContext(sourceId = auraId, controllerId = recipient, effectControllerId = auraController)
                val amount = predicateEvaluator.amounts.evaluate(current, bonus.amount, context)
                if (amount <= 0) continue
                val color = state.projectedState.coloredManaReplacement(auraController)
                    ?: if (bonus.anyColor) null else bonus.color ?: aura.chosenColor() ?: continue
                repeat(1 + doublers.collect(current).count { doublers.doubles(current, it, auraId, auraController) }) {
                    if (color == null) {
                        current = queueColorChoices(current, auraId, recipient, sourceId, amount)
                    } else {
                        val result = effectExecutor(current, AddManaEffect(color, DynamicAmount.Fixed(amount)), context)
                        // The Aura is the source of this mana (CR 106.3), so a snow Aura's is snow mana.
                        current = ManaProvenanceTracker.markSnowProduction(current, result.state, auraId, recipient)
                        events.addAll(result.events)
                    }
                }
            }
        }
        return current to events
    }

    /** One choice per mana: a bonus of two is "in any combination of colors". */
    private fun queueColorChoices(
        state: GameState, holderId: EntityId, recipientId: EntityId, tappedId: EntityId, amount: Int,
    ): GameState = state.copy(
        pendingReplacementRiders = state.pendingReplacementRiders + List(amount.coerceAtLeast(0)) {
            PendingReplacementRider(
                effect = AddManaOfChoiceEffect(ManaColorSet.AnyColor, DynamicAmount.Fixed(1)),
                hostId = holderId,
                controllerId = recipientId,
                subjectId = tappedId,
            )
        }
    )

    private fun runSourceTapStatics(
        state: GameState,
        sourceId: EntityId,
        tapperId: EntityId,
        production: ManaProduction?,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    ): Pair<GameState, List<GameEvent>> {
        if (!anyApplies(state, cardRegistry)) return state to emptyList()
        val holders = state.abilitySources().flatMap { id ->
            state.functioningPrintedStatics(id, cardRegistry).filterIsInstance<AdditionalManaOnSourceTap>().map { id to it }
        } + state.projectedState.liveStaticGrants.mapNotNull { grant ->
            (grant.ability as? AdditionalManaOnSourceTap)?.let { grant.entityId to it }
        }

        var current = state
        val events = mutableListOf<GameEvent>()
        val doublers = SourceTriggerDoublers(cardRegistry, predicateEvaluator, predicateEvaluator.conditions)
        for ((holderId, static) in holders) {
            val otherRecipient = current.projectedState.getController(sourceId)
                ?.takeIf { it != tapperId && static.recipient == BonusManaRecipient.PERMANENT_CONTROLLER && !static.optional }
            if (static.rider == null && otherRecipient == null) continue
            val produced = when (static.whenProducing) {
                TappedForManaType.ANY -> true
                TappedForManaType.COLORLESS -> production != null && production.color == null
                TappedForManaType.COLORED -> production?.color != null
                TappedForManaType.CHOSEN_COLOR ->
                    current.getEntity(holderId)?.chosenColor()?.let { it in production?.producedColors.orEmpty() } == true
            }
            if (!produced) continue
            // A grant held by a player has no controller of its own; the holder is the player.
            val controller = current.projectedState.getController(holderId)
                ?: holderId.takeIf { it in current.turnOrder } ?: continue
            if (!static.matchesTap(current, sourceId, tapperId, holderId, controller, predicateEvaluator)) continue
            val context = EffectContext(sourceId = holderId, controllerId = tapperId, triggeringEntityId = sourceId)
            val firings = 1 + doublers.collect(current).count { doublers.doubles(current, it, holderId, controller) }
            fun execute(effect: Effect, effectContext: EffectContext) {
                val result = effectExecutor(current, effect, effectContext)
                current = result.state
                events.addAll(result.events)
            }
            val bonusColor = static.color
                ?: current.getEntity(holderId)?.chosenColor().takeIf { static.whenProducing == TappedForManaType.CHOSEN_COLOR }
                ?: production?.color
            repeat(firings) {
                if (otherRecipient != null && static.anyColor) {
                    val amount = predicateEvaluator.amounts.evaluate(current, static.amount, context)
                    current = queueColorChoices(current, holderId, otherRecipient, sourceId, amount)
                } else if (otherRecipient != null && production != null) {
                    execute(
                        if (bonusColor != null) AddManaEffect(bonusColor, static.amount) else AddColorlessManaEffect(static.amount),
                        context.copy(controllerId = otherRecipient)
                    )
                }
                static.rider?.let { execute(it, context) }
            }
        }
        return current to events
    }

    /** A projection-free gate: this runs for every auto-tapped source, and almost no board has one of these. */
    private fun anyApplies(state: GameState, cardRegistry: CardRegistry): Boolean =
        state.grantedStaticAbilities.any { (it.ability as? AdditionalManaOnSourceTap)?.let(::applies) == true } ||
            state.abilitySources().any { id ->
                val container = state.getEntity(id) ?: return@any false
                val definition = state.functioningCardDefinition(id, cardRegistry) ?: return@any false
                RoomFaceStatics.activeStaticAbilities(state, id, container, definition)
                    .any { (it as? AdditionalManaOnSourceTap)?.let(::applies) == true }
            }

    private fun applies(static: AdditionalManaOnSourceTap): Boolean =
        static.rider != null || static.recipient == BonusManaRecipient.PERMANENT_CONTROLLER
}
