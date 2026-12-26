package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.XManaPayment

/**
 * “Spend only colored mana on X. No more than one mana of each color may be spent this way.”
 * Generic discounts cover the fixed part first. Only mana still due on X needs distinct colors.
 * Test the complete cost at once so generic mana cannot consume a color needed on X. At most
 * ten combinations for any one X. These pips are payment constraints only, introduced after
 * cost modifiers and life substitutions. They never change the spell's colors or mana value.
 */
internal object DistinctColorX {
    private val colors = Color.entries
    private val combinations = (0 until (1 shl colors.size)).groupBy(
        keySelector = { it.countOneBits() },
        valueTransform = { bits ->
            colors.mapIndexedNotNull { i, color -> if (bits and (1 shl i) != 0) ManaSymbol.Colored(color) else null }
        }
    )

    fun amountOwed(action: CastSpell, card: CardDefinition?, cost: ManaCost): Int {
        val x = action.xValue ?: return 0
        if (x <= 0 || action.declaredCostSlot == null || card == null || cost.genericAmount == 0) return 0
        val declared = declaredOptionalCosts(action, card.keywordAbilities.filterIsInstance<KeywordAbility.OptionalAdditionalCost>())
        val restricted = declared.filter { it.xPayment == XManaPayment.DISTINCT_COLORS }
        if (restricted.isEmpty()) return 0
        val mana = optionalCostsManaPaid(restricted, action.declaredCostTimes, action.declaredSecondCostTimes) ?: return 0
        return minOf(cost.genericAmount, mana.withXAs(x).genericAmount - mana.genericAmount)
    }

    /** Replace the part of the priced generic total still owed on X with distinct colored pips. */
    fun payment(cost: ManaCost, owed: Int, canPay: (ManaCost) -> Boolean): ManaCost? {
        val options = combinations[owed] ?: return null
        val fixed = cost.reduceGeneric(owed).symbols
        for (pips in options) {
            val candidate = ManaCost(fixed + pips)
            if (canPay(candidate)) return candidate
        }
        return null
    }

    fun maximum(cost: ManaCost, credit: Int, canPay: (ManaCost) -> Boolean): Int {
        val fixed = cost.withXAs(0)
        val payable = (colors.size downTo 1).firstOrNull { owed ->
            payment(fixed.increaseGeneric(owed), owed, canPay) != null
        } ?: 0
        return (credit + payable) / cost.xCount
    }
}
