package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Reads the counters a creature always enters with — "this creature enters with four +1/+1 counters
 * on it" (Phantom Wurm, a printed 2/0). In play it is the body the counters make, so a reader of
 * printed stats has to add them. Counters behind a condition, or that an opponent decides on
 * (tribute), aren't part of the body.
 */
internal object EntryCounters {

    /** How much [card]'s own fixed entry counters change its power, and equally its toughness. */
    fun statChange(card: CardDefinition): Int =
        card.script.replacementEffects.filterIsInstance<EntersWithCounters>()
            .filter { it.selfOnly && it.condition == null && it.placedBy == Player.You }
            .sumOf {
                when (it.counterType) {
                    CounterType.PLUS_ONE_PLUS_ONE -> it.count
                    CounterType.MINUS_ONE_MINUS_ONE -> -it.count
                    else -> 0
                }
            }
}
