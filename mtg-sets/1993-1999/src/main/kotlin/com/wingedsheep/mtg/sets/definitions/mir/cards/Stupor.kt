package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Stupor = card("Stupor") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent discards a card at random, then discards a card."

    spell {
        val t = target(Targets.Opponent)
        effect = Patterns.Hand.discardRandom(1, t) then Effects.Discard(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Mike Kimble"
        flavorText = "There are medicines for all afflictions but idleness.\n—Suq'Ata saying"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fed2498-20ce-48ad-a56e-2c7e297c0c66.jpg?1783947086"
    }
}
