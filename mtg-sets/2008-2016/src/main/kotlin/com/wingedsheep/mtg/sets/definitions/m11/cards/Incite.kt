package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Incite
 * {R}
 * Instant
 * Target creature becomes red until end of turn and attacks this turn if able.
 *
 * A Layer 5 color *replacement* (the ruling: it is just red afterwards) plus a this-turn attack
 * requirement on the same target.
 */
val Incite = card("Incite") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target creature becomes red until end of turn and attacks this turn if able."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ChangeColor(creature, setOf(Color.RED)) then
            Effects.MarkMustAttackThisTurn(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "145"
        artist = "Scott Chou"
        flavorText = "The veneer of rationality peeled from the mage, revealing the spite and rage beneath."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6ba4dcc6-05a5-43e9-b445-bae83180aa79.jpg?1783941805"
        ruling("2010-08-15", "Incite overwrites all of the targeted creature’s old colors, leaving it just red. It doesn’t matter what colors it used to be (even if, for example, it used to be red and green).")
        ruling("2010-08-15", "You may target any creature with Incite. It’s okay if that creature is already red. It’s also okay if it would be unable to attack that turn.")
        ruling("2010-08-15", "If, during its controller’s declare attackers step, a creature affected by Incite is tapped, is affected by a spell or ability that says it can’t attack, or is affected by “summoning sickness,” then that creature doesn’t attack. If there’s a cost associated with having that creature attack, its controller isn’t forced to pay that cost, so the creature doesn’t have to attack in that case either.")
    }
}
