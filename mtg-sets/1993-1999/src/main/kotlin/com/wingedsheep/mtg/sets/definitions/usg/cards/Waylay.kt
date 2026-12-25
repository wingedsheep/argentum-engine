package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Waylay = card("Waylay") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Create three 2/2 white Knight creature tokens. Exile them at the beginning of the next cleanup step."

    spell {
        effect = Effects.CreateToken(
            count = 3,
            power = 2,
            toughness = 2,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Knight"),
            exileAtStep = Step.CLEANUP
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Greg Staples"
        flavorText = "\"You reek of corruption,\" spat the knight. \"Why are you even here?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/6/867a33ee-0340-413a-8243-9d6bc2d944e2.jpg?1783946365"
    }
}
