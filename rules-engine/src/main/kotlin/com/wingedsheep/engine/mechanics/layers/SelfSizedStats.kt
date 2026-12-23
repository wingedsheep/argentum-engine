package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.readsAffectedEntityStats
import java.util.concurrent.ConcurrentHashMap

/** Whether a power/toughness modification is sized by the current power or toughness of the creature it modifies. */
internal object SelfSizedStats {
    /** The amounts come from card definitions, so there are few and each is scanned once. */
    private val scanned = ConcurrentHashMap<DynamicAmount, Boolean>()

    fun reads(modification: Modification): Boolean =
        modification is Modification.ModifyPowerToughnessDynamic &&
            (reads(modification.powerBonus) || reads(modification.toughnessBonus))

    private fun reads(amount: DynamicAmount): Boolean =
        amount !is DynamicAmount.Fixed && scanned.computeIfAbsent(amount, ::readsAffectedEntityStats)
}
