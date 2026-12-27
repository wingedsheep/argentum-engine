package com.wingedsheep.engine.mechanics.variants

import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.model.EntityId

/** A phenomenon waits for its own trigger. A one-shot scheme waits for all scheme triggers. */
internal class VariantCompletionCheck(private val zones: ZoneTransitionService) : StateBasedActionCheck {
    override val name = "Phenomena and non-ongoing schemes"
    override val order = SbaOrder.VARIANT_COMPLETION

    override fun check(state: GameState): ExecutionResult {
        val decks = state.variants ?: return ExecutionResult.success(state)
        fun waiting(source: EntityId) = state.waitingTriggers.any { it.sourceId == source } ||
            state.stack.any { state.getEntity(it)?.get<TriggeredAbilityOnStackComponent>()?.sourceId == source }
        if (decks.planes.any {
            state.getEntity(it)?.get<CardComponent>()?.typeLine?.cardTypes?.contains(CardType.PHENOMENON) == true && !waiting(it)
        }) return VariantDeckService.walk(state, zones).toExecutionResult()

        if (decks.schemes.any(::waiting)) return ExecutionResult.success(state)
        var current = state
        val events = mutableListOf<GameEvent>()
        for (id in decks.schemes) {
            val card = current.getEntity(id)?.get<CardComponent>() ?: continue
            if (Supertype.ONGOING in card.typeLine.supertypes) continue
            val result = VariantDeckService.complete(current, id)
            current = result.state
            events += result.events
        }
        return ExecutionResult.success(current, events)
    }
}
