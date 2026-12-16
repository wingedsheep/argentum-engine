package com.wingedsheep.engine.mechanics.cost.spell

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.mechanics.CastCharacteristics
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.ChoiceSlot

/**
 * One way to pay a spell's either/or additional costs — "sacrifice a creature or pay {3}{B}"
 * ([AdditionalCost.OrPay]), "blight 2 or pay {1}" ([AdditionalCost.BlightOrPay]), "sacrifice an
 * artifact or discard a card" ([AdditionalCost.Choice]). The caster announces which one they pay as
 * they cast the spell (CR 601.2b), so each leg is a cast of its own, with its own mana and picker.
 */
class CostLeg(
    /** The non-mana costs this leg owes, with every either/or replaced by the cost taken. */
    val costs: List<AdditionalCost>,
    /** The costs taken instead of mana ([AdditionalCost.OrPay]). */
    val insteadOfMana: List<AdditionalCost>,
    /** The options taken where every option is a cost ([AdditionalCost.Choice]). */
    val options: List<AdditionalCost>,
    /** The blight half of a [AdditionalCost.BlightOrPay] taken. It has no cost type of its own. */
    val blight: AdditionalCost.BlightOrPay?,
    /** The mana paid instead of a declined cost, on top of what the spell costs. */
    val surcharge: ManaCost,
    /** The branch of each [AdditionalCost.Choice] with a slot, as `CastSpell.additionalCostChoices`. */
    val choices: Map<ChoiceSlot, Int>,
)

/** Splits a spell's additional costs into the ways they can be paid. */
object CostLegs {

    private val PLAIN = CostLeg(emptyList(), emptyList(), emptyList(), null, ManaCost.ZERO, emptyMap())

    /**
     * Every way to pay [costs], the mana half of an either/or first. A list with no either/or has
     * exactly one, so a spell has a choice to make when this has several.
     */
    fun of(costs: List<AdditionalCost>): List<CostLeg> =
        SpellCosts.flattenComposites(costs).fold(listOf(PLAIN)) { legs, cost ->
            legs.flatMap { leg -> leg.paying(cost) }
        }

    /**
     * The leg a resolution-time cast announced ([CastSpell.costLeg]) over the costs its script
     * prints, or null when it announced none and its payment says which.
     */
    fun announced(action: CastSpell, cardDef: CardDefinition?): CostLeg? {
        val index = action.costLeg ?: return null
        val costs = cardDef?.let { CastCharacteristics.scriptForCast(it, action).additionalCosts } ?: return null
        return of(costs).getOrNull(index)
    }

    /**
     * The index in [of] of the leg a cast announced with [payment] and [choices] pays: the
     * either/or costs whose non-mana half the payment supplies, the blight it names, and the
     * slotted choices it declared. A payment that supplies nothing pays every mana half (leg 0).
     *
     * [owed] is every cost the cast owes — [costs] and those its route adds (escape's exile, a
     * forage permission's forage) — which may fill the same payment list as a half of [costs]
     * ([SpellCosts.orPayHalvesTaken]).
     *
     * An [announced] leg (`CastSpell.costLeg`, a resolution-time cast's answer) is the leg, whatever
     * the payment holds so far.
     */
    fun paidBy(
        costs: List<AdditionalCost>,
        payment: AdditionalCostPayment?,
        choices: Map<ChoiceSlot, Int> = emptyMap(),
        owed: List<AdditionalCost> = costs,
        announced: Int? = null,
    ): Int {
        val legs = of(costs)
        if (legs.size == 1) return 0
        announced?.takeIf { it in legs.indices }?.let { return it }
        val flatOwed = SpellCosts.flattenComposites(owed)
        val taken = SpellCosts.orPayHalvesTaken(flatOwed, payment)
        val insteadOfMana = SpellCosts.flattenComposites(costs).filterIsInstance<AdditionalCost.OrPay>()
            .filter { orPay ->
                val at = flatOwed.indexOf(orPay)
                if (at < 0) SpellCosts.selectionSupplied(orPay.cost, payment) else taken[at] == true
            }.map { it.cost }
        val blighted = !payment?.blightTargets.isNullOrEmpty()
        val matching = legs.indices.filter { legs[it].insteadOfMana == insteadOfMana && (legs[it].blight != null) == blighted }
        return matching.firstOrNull { index -> legs[index].choices.all { (slot, option) -> choices[slot] == option } }
            ?: matching.firstOrNull() ?: 0
    }

    private fun CostLeg.paying(cost: AdditionalCost): List<CostLeg> = when (cost) {
        is AdditionalCost.OrPay -> listOf(
            with(surcharge = surcharge + ManaCost.parse(cost.alternativeManaCost)),
            with(costs = costs + SpellCosts.flattenComposites(listOf(cost.cost)), insteadOfMana = insteadOfMana + cost.cost),
        )
        is AdditionalCost.BlightOrPay -> listOf(
            with(surcharge = surcharge + ManaCost.parse(cost.alternativeManaCost)),
            with(blight = cost),
        )
        is AdditionalCost.Choice -> cost.options.mapIndexed { index, option ->
            with(
                costs = costs + SpellCosts.flattenComposites(listOf(option)), options = options + option,
                choices = cost.choiceSlot?.let { choices + (it to index) } ?: choices,
            )
        }
        else -> listOf(with(costs = costs + cost))
    }

    private fun CostLeg.with(
        costs: List<AdditionalCost> = this.costs,
        insteadOfMana: List<AdditionalCost> = this.insteadOfMana,
        options: List<AdditionalCost> = this.options,
        blight: AdditionalCost.BlightOrPay? = this.blight,
        surcharge: ManaCost = this.surcharge,
        choices: Map<ChoiceSlot, Int> = this.choices,
    ) = CostLeg(costs, insteadOfMana, options, blight, surcharge, choices)
}
