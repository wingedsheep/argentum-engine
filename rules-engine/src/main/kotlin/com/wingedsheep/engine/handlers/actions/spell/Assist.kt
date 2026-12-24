package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantAssist

/** A granted assist applies on announcement, before the cast is recorded. */
internal object Assist {
    fun grant(state: GameState, caster: EntityId, registry: CardRegistry): GrantAssist? {
        val projected = state.projectedState
        for (id in projected.staticAbilityHolders(state, registry)) {
            if (projected.getController(id) != caster || projected.hasLostAllAbilities(id)) continue
            val card = state.getEntity(id)?.get<CardComponent>() ?: continue
            for (ability in registry.getCard(card.cardDefinitionId)?.script?.staticAbilities.orEmpty()) {
                if (ability !is GrantAssist) continue
                if (ability.duringYourTurnOnly && state.activePlayerId != caster) continue
                if (ability.firstSpellOnly && !state.spellsCastThisTurnByPlayer[caster].isNullOrEmpty()) continue
                return ability
            }
        }
        return null
    }
}
