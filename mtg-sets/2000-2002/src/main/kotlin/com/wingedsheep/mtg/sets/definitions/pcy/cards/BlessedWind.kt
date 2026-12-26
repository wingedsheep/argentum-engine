package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BlessedWind = card("Blessed Wind") {
    manaCost = "{7}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Target player's life total becomes 20."

    spell {
        val t = target(Targets.Player)
        effect = Effects.SetLifeTotal(20, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Anthony S. Waters"
        flavorText = "\"The fourth wind of ascension is Anointer, deifying the worthy.\"\n—*Keld Triumphant*"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cb624d6-9aec-498c-8df9-6fd025c74487.jpg?1783945799"
        ruling("2004-10-04", "This counts as gaining or losing life as appropriate.")
    }
}
