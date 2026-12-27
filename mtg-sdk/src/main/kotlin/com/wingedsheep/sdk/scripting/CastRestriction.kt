package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents timing and conditional restrictions on when a spell can be cast.
 * Used for cards like "Cast this spell only during the declare attackers step."
 *
 * The engine enforces these restrictions during legality checks.
 */
@Serializable
sealed interface CastRestriction : TextReplaceable<CastRestriction> {

    /**
     * Restrict casting to a specific phase.
     * Example: "Cast only during combat."
     */
    @SerialName("OnlyDuringPhase")
    @Serializable
    data class OnlyDuringPhase(val phase: Phase) : CastRestriction

    /**
     * Restrict casting to a specific step.
     * Example: "Cast only during the declare attackers step."
     */
    @SerialName("OnlyDuringStep")
    @Serializable
    data class OnlyDuringStep(val step: Step) : CastRestriction

    /**
     * Restrict casting based on a game condition.
     * Example: "Cast only if you've been attacked this step."
     */
    @SerialName("CastOnlyIfCondition")
    @Serializable
    data class OnlyIfCondition(val condition: Condition) : CastRestriction {
        override fun applyTextReplacement(replacer: TextReplacer): CastRestriction {
            val newCondition = condition.applyTextReplacement(replacer)
            return if (newCondition !== condition) copy(condition = newCondition) else this
        }
    }
}
