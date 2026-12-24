package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard

val DeeprootHistorian = card("Deeproot Historian") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Merfolk Druid"
    power = 3
    toughness = 3
    oracleText = "Merfolk and Druid cards in your graveyard have retrace. (You may cast cards with retrace from " +
        "your graveyard by discarding a land card in addition to paying their other costs.)"

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Any.withSubtype("Merfolk") or GameObjectFilter.Any.withSubtype("Druid"),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Stella Spente"
        flavorText = "\"The language of the Komon Winaq has much in common with the tongue of our ancestors. Surely the two peoples once lived and worked in close harmony.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac3dd116-7918-441d-9c05-5e5cb8c43cd6.jpg?1783913918"
        ruling("2023-11-10", "If a spell you cast with retrace is countered, it's put back into your graveyard. You may use the retrace ability to cast it again.")
    }
}
