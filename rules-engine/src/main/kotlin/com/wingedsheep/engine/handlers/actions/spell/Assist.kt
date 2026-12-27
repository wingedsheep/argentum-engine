package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.GrantAssist
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost

/** A granted assist applies on announcement, before the cast is recorded. */
object Assist {
    /** What [helper] agreed to pay. The mana is taken only as the spell is paid for, so backing out before then costs them nothing. */
    @kotlinx.serialization.Serializable
    data class Share(val helper: EntityId, val amount: Int) {
        internal val cost get() = PayCost.Atom(CostAtom.Mana(ManaCost.parse("{$amount}")))
    }

    /** The most generic mana any one other player could pay toward a spell of [caster]; 0 without assist. */
    fun reach(state: GameState, caster: EntityId, registry: CardRegistry, solver: ManaSolver): Int =
        if (grants(state, caster, registry).isEmpty()) 0
        else state.getOtherPlayers(caster).maxOfOrNull { solver.getAvailableManaCount(state, it) } ?: 0

    /** A permanent giving the spell assist. Each one's "when you cast that spell" ability triggers separately. */
    data class Grant(val sourceId: EntityId, val sourceName: String, val ability: GrantAssist)

    fun grants(state: GameState, caster: EntityId, registry: CardRegistry): List<Grant> = buildList {
        val projected = state.projectedState
        for (id in projected.staticAbilityHolders(state, registry)) {
            if (projected.getController(id) != caster || projected.hasLostAllAbilities(id)) continue
            val card = state.getEntity(id)?.get<CardComponent>() ?: continue
            for (ability in registry.getCard(card.cardDefinitionId)?.script?.staticAbilities.orEmpty().withTextChangesOf(state, id)) {
                if (ability !is GrantAssist) continue
                if (ability.duringYourTurnOnly && state.activePlayerId != caster) continue
                if (ability.firstSpellOnly && !state.spellsCastThisTurnByPlayer[caster].isNullOrEmpty()) continue
                add(Grant(id, card.name, ability))
            }
        }
    }
}
