package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SpontaneousGeneration = card("Spontaneous Generation") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create a 1/1 green Saproling creature token for each card in your hand."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.cardsInYourHand(), power = 1, toughness = 1,
            colors = setOf(Color.GREEN), creatureTypes = setOf("Saproling")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "274"
        artist = "Alan Pollack"
        flavorText = "Saprolings always thrive on the ruins of others, and Mercadia ruins more than most."
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce5765cb-00cd-4920-9fe8-68791048ec4a.jpg?1783945919"
    }
}
