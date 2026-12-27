package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BatonOfCourage = card("Baton of Courage") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Flash\n" +
        "Sunburst (This artifact enters with a charge counter on it for each color of mana spent to cast " +
        "it.)\n" +
        "Remove a charge counter from this artifact: Target creature gets +1/+1 until end of turn."

    keywords(Keyword.FLASH, Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE, 1)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "105"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d363970c-2418-42f9-8d13-0e5700161b62.jpg?1783944385"
    }
}
