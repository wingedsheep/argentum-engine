package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GuidingBolt = card("Guiding Bolt") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Destroy target creature with power 4 or greater.\n" +
        "Scry 2. (Look at the top two cards of your library, then put any number of them on the bottom and " +
        "the rest on top in any order.)"

    spell {
        val t = target(TargetFilter.Creature.powerAtLeast(4))
        effect = Effects.Destroy(t) then Effects.Scry(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Halil Ural"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd552f81-1947-47e0-beee-f04e73551055.jpg?1783922813"
    }
}
