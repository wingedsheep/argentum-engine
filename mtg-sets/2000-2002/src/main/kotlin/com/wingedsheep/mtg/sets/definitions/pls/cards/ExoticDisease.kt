package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ExoticDisease = card("Exotic Disease") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Domain — Target player loses X life and you gain X life, where X is the number of basic land " +
        "types among lands you control."

    spell {
        val t = target(Targets.Player)
        effect = Effects.LoseLife(DynamicAmounts.domain(), t) then Effects.GainLife(DynamicAmounts.domain())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "Kev Walker"
        flavorText = "\"Do not fear death. I shall release you from the eternal bonds and bring you glory.\"\n—Lord Dralnu"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e9624e5-79a2-41de-997b-12d871d4be66.jpg?1783945621"
        ruling("2021-06-18", "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type.")
        ruling("2021-06-18", "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities.")
    }
}
