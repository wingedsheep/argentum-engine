package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.event.SourceTriggerDoublers
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.TappedForManaType
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * The non-mana half of "whenever a [permanent] is tapped for mana, …" ([AdditionalManaOnSourceTap.rider])
 * for sources tapped to pay a cost: Overabundance's damage, Winter's Night's "doesn't untap".
 * [ManaSolver] already credits the bonus mana, so only the rider runs here. A manual activation
 * runs both in `ManaAbilityResolutionPipeline`.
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
        if (!anyRider(state, cardRegistry)) return state to emptyList()
        val holders = state.getBattlefield().flatMap { id ->
            state.functioningPrintedStatics(id, cardRegistry).filterIsInstance<AdditionalManaOnSourceTap>().map { id to it }
        } + state.projectedState.liveStaticGrants.mapNotNull { grant ->
            (grant.ability as? AdditionalManaOnSourceTap)?.let { grant.entityId to it }
        }

        var current = state
        val events = mutableListOf<GameEvent>()
        val doublers = SourceTriggerDoublers(cardRegistry, predicateEvaluator, predicateEvaluator.conditions)
        for ((holderId, static) in holders) {
            val rider = static.rider ?: continue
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
            if (!predicateEvaluator.matches(
                    current, current.projectedState, sourceId, static.sourceFilter,
                    PredicateContext(controllerId = controller, sourceId = holderId)
                )) continue
            val context = EffectContext(sourceId = holderId, controllerId = tapperId, triggeringEntityId = sourceId)
            val firings = 1 + doublers.collect(current).count { doublers.doubles(current, it, holderId, controller) }
            repeat(firings) {
                val result = effectExecutor(current, rider, context)
                current = result.state
                events.addAll(result.events)
            }
        }
        return current to events
    }

    /** A projection-free gate: this runs for every auto-tapped source, and almost no board has a rider. */
    private fun anyRider(state: GameState, cardRegistry: CardRegistry): Boolean =
        state.grantedStaticAbilities.any { (it.ability as? AdditionalManaOnSourceTap)?.rider != null } ||
            state.getBattlefield().any { id ->
                val container = state.getEntity(id) ?: return@any false
                val definition = container.faceUpCardDefinition(cardRegistry) ?: return@any false
                RoomFaceStatics.activeStaticAbilities(container, definition)
                    .any { (it as? AdditionalManaOnSourceTap)?.rider != null }
            }
}
