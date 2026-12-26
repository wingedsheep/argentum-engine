package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents timing and conditional restrictions on when an activated ability can be used.
 * Used for abilities like "Activate only during your turn, before attackers are declared."
 *
 * The engine enforces these restrictions during legality checks.
 */
@Serializable
sealed interface ActivationRestriction : TextReplaceable<ActivationRestriction> {

    /**
     * Restrict activation to only during your turn.
     * Example: "Activate only during your turn."
     */
    @SerialName("OnlyDuringYourTurn")
    @Serializable
    data object OnlyDuringYourTurn : ActivationRestriction

    /**
     * Restrict activation to before a specific step.
     * Example: "Activate only before attackers are declared."
     */
    @SerialName("BeforeStep")
    @Serializable
    data class BeforeStep(val step: Step) : ActivationRestriction

    /**
     * Restrict activation to during a specific phase.
     * Example: "Activate only during combat."
     */
    @SerialName("DuringPhase")
    @Serializable
    data class DuringPhase(val phase: Phase) : ActivationRestriction

    /**
     * Restrict activation to during a specific step.
     * Example: "Activate only during the declare blockers step."
     */
    @SerialName("DuringStep")
    @Serializable
    data class DuringStep(val step: Step) : ActivationRestriction

    /**
     * Restrict activation based on a game condition.
     * Example: "Activate only if you control no creatures."
     */
    @SerialName("ActivationOnlyIfCondition")
    @Serializable
    data class OnlyIfCondition(val condition: Condition) : ActivationRestriction {
        override fun applyTextReplacement(replacer: TextReplacer): ActivationRestriction {
            val newCondition = condition.applyTextReplacement(replacer)
            return if (newCondition !== condition) copy(condition = newCondition) else this
        }
    }

    /**
     * Restrict activation to once per turn.
     * Example: "Activate only once each turn."
     */
    @SerialName("OncePerTurn")
    @Serializable
    data object OncePerTurn : ActivationRestriction

    /**
     * Restrict activation to at most [count] times per turn.
     * Example: Phyrexian Battleflies: "Activate no more than twice each turn." ([count] = 2).
     */
    @SerialName("MaxPerTurn")
    @Serializable
    data class MaxPerTurn(
        val count: Int = 0,
        /** Re-evaluate the limit at each activation, preserving the count already used this turn. */
        val dynamicCount: com.wingedsheep.sdk.scripting.values.DynamicAmount? = null
    ) : ActivationRestriction {
        init {
            require((count > 0) != (dynamicCount != null)) { "MaxPerTurn needs either a count or a dynamicCount" }
        }

        override fun applyTextReplacement(replacer: TextReplacer): ActivationRestriction {
            val newCount = dynamicCount?.applyTextReplacement(replacer)
            return if (newCount !== dynamicCount) copy(dynamicCount = newCount) else this
        }
    }

    /**
     * Restrict activation to only once ever (for the lifetime of the permanent).
     * Example: "Activate only once."
     */
    @SerialName("Once")
    @Serializable
    data object Once : ActivationRestriction

    /**
     * Any player may activate this ability, not just the controller.
     * Example: Lethal Vapors: "{0}: Destroy Lethal Vapors. You skip your next turn. Any player may activate this ability."
     */
    @SerialName("AnyPlayerMay")
    @Serializable
    data object AnyPlayerMay : ActivationRestriction

    /**
     * Restrict activation to when the source has been under the activating player's control
     * continuously since the beginning of their most recent turn — i.e. the "summoning sickness"
     * condition (CR 302.6) applied to a noncreature permanent. Reuses the engine's
     * summoning-sickness tracking (set on entry and on any control change, cleared at the
     * controller's untap), so a control change since their last turn re-imposes it — unlike
     * `SourceEnteredThisTurn`, which ignores control changes.
     *
     * Example: Rocket Launcher — "Activate only if you've controlled this artifact continuously
     * since the beginning of your most recent turn."
     */
    @SerialName("ControlledSinceYourMostRecentTurn")
    @Serializable
    data object ControlledSinceYourMostRecentTurn : ActivationRestriction

    /**
     * Composite restriction requiring multiple conditions.
     * Example: "Activate only during your turn, before attackers are declared."
     */
    @SerialName("ActivationAll")
    @Serializable
    data class All(val restrictions: List<ActivationRestriction>) : ActivationRestriction {
        constructor(vararg restrictions: ActivationRestriction) : this(restrictions.toList())

        override fun applyTextReplacement(replacer: TextReplacer): ActivationRestriction {
            val newRestrictions = restrictions.applyTextReplacement(replacer)
            return if (newRestrictions !== restrictions) copy(restrictions = newRestrictions) else this
        }
    }
}
