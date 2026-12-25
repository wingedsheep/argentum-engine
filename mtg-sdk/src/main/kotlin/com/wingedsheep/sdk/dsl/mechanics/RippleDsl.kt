package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Add Ripple [n] (CR 702.60) — the display keyword plus the "when you cast this spell" trigger it
 * abbreviates, whose effect is [Patterns.Mechanic]`.ripple(n)`. A card with several instances of ripple
 * calls this once for each; every one triggers separately (CR 702.60b).
 *
 * Ripple granted to other spells ("Spells you cast have ripple 4") is
 * `GrantKeywordToOwnSpells(Keyword.RIPPLE, GameObjectFilter.Any, keywordParameter = 4)`.
 */
fun CardBuilder.ripple(n: Int) {
    keywordAbility(KeywordAbility.Numeric(Keyword.RIPPLE, n))
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Patterns.Mechanic.ripple(n)
        description = "Ripple $n"
    }
}
