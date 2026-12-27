package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SagaComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.SagaChapterAbility

/**
 * The chapter abilities a permanent has *now*, as opposed to the ones printed on its card. A Saga
 * that lost its abilities (Urza's Saga under Blood Moon, CR 305.7) or is face down (CR 708.2) has none:
 * it gains no lore counter in its controller's main phase (CR 715.3c), its chapters don't trigger
 * (CR 715.2b), and it isn't sacrificed however many lore counters it has (CR 715.4).
 *
 * Every reader of a battlefield Saga's chapters asks here instead of reading its card definition.
 */
object SagaChapters {

    /** The chapter abilities [entityId] has on the battlefield, in chapter order; empty when it has none. */
    fun of(state: GameState, entityId: EntityId, cardRegistry: CardRegistry): List<SagaChapterAbility> {
        val container = state.getEntity(entityId) ?: return emptyList()
        if (!container.has<SagaComponent>()) return emptyList()
        if (state.projectedState.hasNoPrintedAbilities(entityId)) return emptyList()
        val definitionId = container.get<CardComponent>()?.cardDefinitionId ?: return emptyList()
        return cardRegistry.getCard(definitionId)?.sagaChapters.orEmpty().sortedBy { it.chapter }
    }

    /**
     * [of], for the rules that speak of "each Saga ... with one or more chapter abilities" (CR 715.3c,
     * 715.4): also empty when an effect took the Saga subtype away.
     */
    fun ofSaga(state: GameState, entityId: EntityId, cardRegistry: CardRegistry): List<SagaChapterAbility> =
        if (state.projectedState.hasSubtype(entityId, Subtype.SAGA.value)) of(state, entityId, cardRegistry) else emptyList()
}
