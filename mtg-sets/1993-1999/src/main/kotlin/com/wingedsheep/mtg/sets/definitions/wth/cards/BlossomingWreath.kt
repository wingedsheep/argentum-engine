package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BlossomingWreath = card("Blossoming Wreath") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "You gain life equal to the number of creature cards in your graveyard."

    spell {
        effect = Effects.GainLife(DynamicAmounts.creatureCardsInYourGraveyard())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Brian Durfee"
        flavorText = "\"I place this wreath for you, my kin. Even in death, you give me strength to avenge you.\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f944ad9-c9ce-47b2-80fa-d0f7fcf0fd5d.jpg?1783946722"
        ruling("2004-10-04", "Creatures are counted on resolution.")
    }
}
