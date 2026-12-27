package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.ai.engine.ActivationMana
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * What a land that wants other lands makes **on this board**: one mana for an Urza's Tower alone, three
 * beside a Mine and a Power Plant, one per Locus for a Cloudpost.
 */
internal object LandMana {

    /**
     * The mana [land] nets beyond the one any land makes, or 0 for a land that doesn't ask for other
     * lands ([com.wingedsheep.ai.engine.knowledge.CardAsk.namesLandKinds]). Tapped or not is no
     * matter: it untaps.
     */
    fun extra(
        state: GameState,
        projected: ProjectedState,
        land: EntityId,
        definition: CardDefinition,
        controller: EntityId,
        predicates: PredicateEvaluator,
    ): Int {
        if (SynergyAxes.of(definition).asks.none { it.namesLandKinds }) return 0
        val context = EffectContext(sourceId = land, controllerId = controller)

        fun evaluate(amount: DynamicAmount) = predicates.amounts.evaluate(state, amount, context, projected)

        fun made(effect: Effect?): Int = when (effect) {
            is GatedEffect -> (effect.gate as? Gate.WhenCondition)?.let { gate ->
                val met = predicates.conditions.evaluate(state, gate.condition, context, projected)
                made(if (met) effect.then else effect.otherwise)
            } ?: 0
            is AddColorlessManaEffect -> evaluate(effect.amount)
            is AddManaEffect -> evaluate(effect.amount)
            is AddManaOfChoiceEffect -> evaluate(effect.amount)
            is AddDynamicManaEffect -> evaluate(effect.amountSource)
            else -> 0
        }

        fun net(ability: ActivatedAbility): Int {
            val usable = ability.restrictions.filterIsInstance<ActivationRestriction.OnlyIfCondition>()
                .all { predicates.conditions.evaluate(state, it.condition, context, projected) }
            return if (usable) made(ability.effect) - ActivationMana.manaIn(ability.cost).sumOf { it.cmc } else 0
        }

        val most = definition.script.activatedAbilities.filter { it.isManaAbility }.maxOfOrNull(::net) ?: 0
        return (most - 1).coerceAtLeast(0)
    }
}
