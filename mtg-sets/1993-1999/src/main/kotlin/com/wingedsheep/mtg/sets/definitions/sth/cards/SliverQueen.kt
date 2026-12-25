package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SliverQueen = card("Sliver Queen") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Sliver"
    power = 7
    toughness = 7
    oracleText = "{2}: Create a 1/1 colorless Sliver creature token."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.CreateToken(1, 1, emptySet(), setOf("Sliver"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Ron Spencer"
        flavorText = "Her children are ever part of her."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/235c0ece-aed0-4120-99cc-5d0e28fa70ab.jpg?1783946543"
    }
}
