package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A change the roller may make after viewing the whole roll but before it produces any events. */
@Serializable
enum class DieAdjustment(val text: String) {
    REROLL("reroll one or more of those dice"),
    SHIFT("increase or decrease the result of a die by 1"),
    EXCHANGE("exchange one result with this creature’s base power or toughness"),
}

@Serializable
@SerialName("ModifyDieRoll")
data class ModifyDieRoll(
    val adjustment: DieAdjustment,
    val cost: AbilityCost? = null,
    val onceEachTurn: Boolean = false,
    val sides: Int? = null,
) : StaticAbility {
    init {
        val atom = (cost as? AbilityCost.Atom)?.atom
        require(cost == null || atom is CostAtom.Mana || atom is CostAtom.PayLife ||
            atom is CostAtom.RemoveCounters && atom.self && atom.counterType != null)
        require(sides == null || sides > 0)
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val updated = cost?.applyTextReplacement(replacer)
        return if (updated === cost) this else copy(cost = updated)
    }

    override val description: String = buildString {
        if (onceEachTurn) append("Once each turn, ")
        append("after you roll ")
        append(sides?.let { "one or more $it-sided dice" } ?: "one or more dice")
        append(", you may ")
        if (cost != null) append("${cost.description} to ")
        append(adjustment.text)
    }
}
