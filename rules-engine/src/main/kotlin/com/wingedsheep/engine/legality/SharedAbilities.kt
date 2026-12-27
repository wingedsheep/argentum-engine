package com.wingedsheep.engine.legality

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ownActivatedAbilities
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility

/**
 * The abilities of permanents other players control that [playerId] may activate because "any player
 * may activate this ability", by permanent. The permission belongs to the individual ability, never
 * to the whole permanent.
 *
 * Reads the abilities' current text only: callers still check whether the permanent is face down or has lost
 * its abilities, and whether each ability can be activated now.
 */
internal fun abilitiesSharedByOthers(
    state: GameState,
    playerId: EntityId,
    cardRegistry: CardRegistry,
): Map<EntityId, List<ActivatedAbility>> = buildMap {
    val projected = state.projectedState
    for (other in state.turnOrder) {
        if (other == playerId) continue
        for (id in projected.getBattlefieldControlledBy(other)) {
            val entity = state.getEntity(id) ?: continue
            val card = entity.get<CardComponent>() ?: continue
            val shared = ownActivatedAbilities(
                state, id, card, cardRegistry.getCard(card.cardDefinitionId), entity.get<ClassLevelComponent>()?.currentLevel
            ).filter {
                it.activateFromZone == Zone.BATTLEFIELD && it.restrictions.isNotEmpty() && LegalityKernel.anyPlayerMay(it)
            }
            if (shared.isNotEmpty()) put(id, shared)
        }
    }
}
