package com.wingedsheep.engine.event

import com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect

/**
 * The text of the reflexive triggered ability (CR 603.12) a [ReflexiveTriggerEffect] creates.
 *
 * A card authors one sentence for the whole effect — "You may pay {1} and exile a card from your
 * graveyard. When you do, put a +1/+1 counter on target creature." — which is right for the yes/no
 * question, but not for the ability that goes on the stack once the action is done. Showing it there
 * asks the player for a target under text that still talks about exiling a card.
 */
internal object ReflexiveAbilityText {

    /** CR 603.12's "when [a player] [does or doesn't]" / "when [something happens] this way", plus 603.12a's repeated cost. */
    private val reflexiveClause = Regex(
        """(?:^|(?<=[.!)]\s))When(?:ever)? (?:[^.,]* )?(?:do|does|don't|doesn't|this way|this cost one or more times), """
    )

    /**
     * The authored text from its reflexive clause on ("When you do, put a +1/+1 counter on target
     * creature."). Text without such a clause is the payoff alone and is kept, unless it only
     * restates the action (exploit's "You may sacrifice a creature"). Null means no authored text
     * describes the reflexive ability, so its effect's own description does.
     */
    fun of(effect: ReflexiveTriggerEffect): String? {
        val authored = effect.descriptionOverride ?: return null
        reflexiveClause.find(authored)?.let { return authored.substring(it.range.first) }
        return authored.takeUnless { it.asInstruction() == effect.action.description.asInstruction() }
    }

    /** "You may sacrifice a creature." and "sacrifice a creature" are the same instruction. */
    private fun String.asInstruction() =
        trim().removeSuffix(".").lowercase().removePrefix("you ").removePrefix("may ")
}
