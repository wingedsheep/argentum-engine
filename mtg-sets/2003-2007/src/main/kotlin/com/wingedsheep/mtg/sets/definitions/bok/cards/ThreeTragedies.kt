package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ThreeTragedies = card("Three Tragedies") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery — Arcane"
    oracleText = "Target player discards three cards."

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(3, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Darrell Riche"
        flavorText = "\"As the kami passed over the village of Mita, the inhabitants relived their three most grievous tragedies. Some cried. Some raged. Some were driven to madness. But the next morning, none possessed the will to fight.\"\n—*Observations of the Kami War*"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42acaa44-15d5-4760-9aa8-b44eda9ed98a.jpg?1783944195"
    }
}
