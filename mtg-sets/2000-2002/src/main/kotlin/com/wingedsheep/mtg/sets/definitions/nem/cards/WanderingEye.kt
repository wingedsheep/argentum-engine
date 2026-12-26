package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayersPlayWithHandsRevealed

val WanderingEye = card("Wandering Eye") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "Players play with their hands revealed."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = PlayersPlayWithHandsRevealed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Sam Wood"
        flavorText = "The evincar has many ways of keeping track of his subjects."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/2869efd2-060f-4af3-b0dc-b7dc5e1143b8.jpg?1783945830"
    }
}
