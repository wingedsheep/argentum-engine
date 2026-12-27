package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CausticRain = card("Caustic Rain") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile target land."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.Exile(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Luca Zontini"
        flavorText = "\"Looking out the great windows of Vitu-Ghazi at the foundry stacks belching their smoke to the sky, I wonder when the sky will take its vengeance.\"\n—Heruj, Selesnya initiate"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71fde21d-ce4e-41b7-97d5-c982f90b84a0.jpg"
    }
}
