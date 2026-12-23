package com.wingedsheep.ai.engine.knowledge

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

    /** What [card]'s own fixed entry counters add to its power and toughness, in that order. */
    fun statChange(card: CardDefinition): Pair<Int, Int> {
        val deltas = card.script.replacementEffects.filterIsInstance<EntersWithCounters>()
            .filter { it.selfOnly && it.condition == null && it.placedBy == Player.You }
            .mapNotNull { entry -> entry.counterType.ptDelta?.let { (p, t) -> p * entry.count to t * entry.count } }
        return deltas.sumOf { it.first } to deltas.sumOf { it.second }
    }
}
