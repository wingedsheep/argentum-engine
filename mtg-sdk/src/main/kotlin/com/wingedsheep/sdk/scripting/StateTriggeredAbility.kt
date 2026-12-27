package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.Serializable

/**
 * A state-triggered ability per CR 603.8: it triggers whenever its [condition] becomes true,
 * rather than in response to a [GameEvent].
 *
 * Per CR 603.8:
 * - The condition is checked each time a player would receive priority.
 * - When the condition becomes true the ability goes onto the stack as a normal triggered
 *   ability and resolves under stack rules.
 * - It does not trigger again until its original trigger resolves, is countered, or otherwise
 *   leaves the stack, even if the condition becomes false and true in the meantime.
 * - Once that trigger leaves the stack, a still-true condition triggers again if the source
 *   remains the same object in its active zone. Copies have independent lifetimes.
 *
 * Authored on cards like Dandân ("When you control no Islands, sacrifice this creature"),
 * Force Bubble ("when there are four or more depletion counters on ~, sacrifice it"), etc.
 * Use the [com.wingedsheep.sdk.dsl.CardBuilder.stateTriggeredAbility] DSL block; don't
 * instantiate directly.
 */
@Serializable
data class StateTriggeredAbility(
    val id: AbilityId,
    /**
     * The state predicate (CR 603.8). Evaluated against the source permanent's context, or, when it
     * is itself `EntityMatches(EffectTarget.TriggeringEntity, …)`, once per permanent on the
     * battlefield: "whenever a creature has four or more fuse counters on it" (Bomb Squad) triggers
     * separately for each one, and the effect reads it as the triggering entity. That condition must
     * be the whole condition; nested in an `All` / `Any` there is no triggering entity to test.
     */
    val condition: Condition,
    val effect: Effect,
    val activeZone: Zone = Zone.BATTLEFIELD,
    /** Optional human-readable override; otherwise auto-generated from condition + effect. */
    val descriptionOverride: String? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val targetRequirements: List<TargetRequirement> = emptyList()
) : TextReplaceable<StateTriggeredAbility> {

    val description: String
        get() = descriptionOverride ?: buildString {
            append("when ")
            append(condition.description.removePrefix("if ").removePrefix("If "))
            append(", ")
            append(effect.description.replaceFirstChar { it.lowercase() })
            append(".")
        }

    override fun applyTextReplacement(replacer: TextReplacer): StateTriggeredAbility {
        val newCondition = condition.applyTextReplacement(replacer)
        val newEffect = effect.applyTextReplacement(replacer)
        val newTargets = targetRequirements.applyTextReplacement(replacer)
        return if (newCondition !== condition || newEffect !== effect || newTargets !== targetRequirements)
            copy(condition = newCondition, effect = newEffect, targetRequirements = newTargets) else this
    }

    companion object {
        fun create(
            condition: Condition,
            effect: Effect,
            activeZone: Zone = Zone.BATTLEFIELD,
            descriptionOverride: String? = null,
            targetRequirements: List<TargetRequirement> = emptyList()
        ): StateTriggeredAbility = StateTriggeredAbility(
            id = AbilityId.next(),
            condition = condition,
            effect = effect,
            activeZone = activeZone,
            descriptionOverride = descriptionOverride,
            targetRequirements = targetRequirements
        )
    }
}
