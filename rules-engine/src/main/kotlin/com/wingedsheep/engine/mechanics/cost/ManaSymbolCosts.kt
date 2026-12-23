package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.manaCostOrNull

/** Read the symbols before applying mana discounts, alternative payments or taxes. */
internal object ManaSymbolCosts {
    private fun sacrifices(state: GameState, mana: ManaCost): Map<GameObjectFilter, Int> {
        val taxes = state.projectedState.symbolTaxes
        if (taxes.isEmpty()) return emptyMap()
        return buildMap {
            for (tax in taxes) {
                val count = mana.coloredSymbolCount(setOf(tax.color))
                if (count > 0) put(tax.filter, (get(tax.filter) ?: 0) + count)
            }
        }
    }

    fun spell(state: GameState, mana: ManaCost): List<AdditionalCost> =
        sacrifices(state, mana).map { (filter, count) -> Costs.additional.SacrificePermanent(filter, count) }

    // Cycling uses its own discard-and-pay path. Multiple copies of Drought already
    // combine into one counted Swamp sacrifice in sacrifices().
    fun cycling(state: GameState, mana: ManaCost): CostAtom.Sacrifice? =
        sacrifices(state, mana).entries.singleOrNull()?.let { (filter, count) ->
            CostAtom.Sacrifice(filter, count)
        }

    fun activation(state: GameState, cost: AbilityCost): AbilityCost {
        if (state.projectedState.symbolTaxes.isEmpty()) return cost
        val atoms = (cost as? AbilityCost.Composite)?.costs ?: listOf(cost)
        val mana = ManaCost(atoms.flatMap { it.manaCostOrNull?.symbols.orEmpty() })
        val extra = sacrifices(state, mana)
        if (extra.isEmpty()) return cost
        return AbilityCost.Composite(atoms + extra.map { (filter, count) -> Costs.SacrificeMultiple(count, filter) })
    }
}
