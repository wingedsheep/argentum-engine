package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Heliophial = card("Heliophial") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Sunburst (This artifact enters with a charge counter on it for each color of mana spent to cast " +
        "it.)\n" +
        "{2}, Sacrifice this artifact: It deals damage equal to the number of charge counters on it to any " +
        "target."

    keywords(Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.lastKnownSourceCounters(CounterType.CHARGE), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d65fa8e-6944-4fe8-b7b4-c77dfbddf605.jpg?1783944379"
    }
}
