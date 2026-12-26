package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AlliedStrategies = card("Allied Strategies") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Domain — Target player draws a card for each basic land type among lands they control."

    spell {
        val t = target(Targets.Player)
        effect = Effects.DrawCards(DynamicAmounts.domain(t.asPlayer), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Paolo Parente"
        flavorText = "Each commander looked at the others and wondered who would be first to break the alliance."
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51d4f211-10e8-486d-b982-287ab0c060c9.jpg?1783945627"
        ruling("2021-06-18", "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type.")
        ruling("2021-06-18", "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities.")
        ruling("2004-10-04", "You draw one card per basic land type, not for each basic land. This makes it a maximum of 5 cards.")
    }
}
