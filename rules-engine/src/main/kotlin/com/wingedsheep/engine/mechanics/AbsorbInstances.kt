package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.NumericKeywordValuesComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Absorb

/** The absorb abilities (CR 702.64) a creature has right now, printed and granted. */
object AbsorbInstances {

    /**
     * The N of each absorb instance on [entityId]; empty unless it is a creature with absorb. The
     * printed instances count only while the bare `ABSORB` keyword is projected, so a creature that
     * lost its abilities keeps none of them.
     */
    fun of(state: GameState, projected: ProjectedState, entityId: EntityId, cardRegistry: CardRegistry): List<Int> {
        if (!hasAbsorb(projected, entityId)) return emptyList()
        val printedTotal = printedTotal(state, projected, entityId)
        // The entity stores the printed N as one total (a copy's or token's added keywords included);
        // the definition splits it back into instances when it accounts for all of it.
        val printed = if (printedTotal == 0) emptyList() else {
            state.getEntity(entityId)?.get<CardComponent>()?.cardDefinitionId
                ?.let(cardRegistry::getCard)
                ?.let(Absorb::printedCounts)
                ?.takeIf { it.sum() == printedTotal }
                ?: listOf(printedTotal)
        }
        return printed + granted(projected, entityId)
    }

    /** How much of one source's damage [entityId]'s absorb abilities prevent together. */
    fun total(state: GameState, projected: ProjectedState, entityId: EntityId): Int =
        if (!hasAbsorb(projected, entityId)) 0
        else printedTotal(state, projected, entityId) + granted(projected, entityId).sum()

    private fun hasAbsorb(projected: ProjectedState, entityId: EntityId): Boolean =
        projected.hasKeyword(entityId, Keyword.ABSORB) && projected.isCreature(entityId)

    private fun printedTotal(state: GameState, projected: ProjectedState, entityId: EntityId): Int =
        if (Keyword.ABSORB.name !in projected.getKeywords(entityId)) 0
        else state.getEntity(entityId)?.get<NumericKeywordValuesComponent>()?.values?.get(Keyword.ABSORB) ?: 0

    private fun granted(projected: ProjectedState, entityId: EntityId): List<Int> =
        projected.getKeywords(entityId)
            .mapNotNull { keyword -> Absorb.grantedN(keyword)?.let { keyword to it } }
            .sortedBy { it.second }
            .flatMap { (keyword, n) -> List(projected.grantedKeywordInstances(entityId, keyword)) { n } }
}
