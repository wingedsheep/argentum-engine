package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Pitfall Trap (Zendikar #32)
 * {2}{W}
 * Instant — Trap
 *
 * If exactly one creature is attacking, you may pay {W} rather than pay this spell's mana cost.
 * Destroy target attacking creature without flying.
 *
 * The trap condition counts every attacking creature on the battlefield, whoever controls it.
 */
val PitfallTrap = card("Pitfall Trap") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Trap"
    oracleText = "If exactly one creature is attacking, you may pay {W} rather than pay this spell's mana cost.\n" +
        "Destroy target attacking creature without flying."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{W}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
            ComparisonOperator.EQ,
            1
        )
    )

    spell {
        val t = target(TargetFilter.Creature.withoutKeyword(Keyword.FLYING).attacking())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Franz Vohwinkel"
        flavorText = "Each spike is poisoned—the trapmaker's idea of mercy."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/2823d9a5-dd2f-4e6a-8e3d-554c4204aa32.jpg?1783942168"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
    }
}
