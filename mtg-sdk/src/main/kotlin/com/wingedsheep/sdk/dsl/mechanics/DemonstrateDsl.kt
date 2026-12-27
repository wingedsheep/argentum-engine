package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword

/**
 * Add demonstrate (CR 702.144) — the display keyword plus the "when you cast this spell" trigger it
 * abbreviates, whose effect is [Patterns.Mechanic]`.demonstrate()`.
 *
 * Demonstrate given to other spells ("Creature spells you cast have demonstrate") is
 * `GrantKeywordToOwnSpells(Keyword.DEMONSTRATE, GameObjectFilter.Creature)`.
 */
fun CardBuilder.demonstrate() {
    keywords(Keyword.DEMONSTRATE)
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Patterns.Mechanic.demonstrate()
        description = "Demonstrate"
    }
}
