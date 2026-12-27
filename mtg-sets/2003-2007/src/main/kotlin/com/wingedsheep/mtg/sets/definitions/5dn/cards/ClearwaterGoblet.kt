package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ClearwaterGoblet = card("Clearwater Goblet") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Sunburst (This artifact enters with a charge counter on it for each color of mana spent to cast " +
        "it.)\n" +
        "At the beginning of your upkeep, you may gain life equal to the number of charge counters on this " +
        "artifact."

    keywords(Keyword.SUNBURST)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        effect = Effects.GainLife(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Dany Orizio"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/5458c041-dde0-4df7-82bb-ada36a482c53.jpg?1783944384"
    }
}
