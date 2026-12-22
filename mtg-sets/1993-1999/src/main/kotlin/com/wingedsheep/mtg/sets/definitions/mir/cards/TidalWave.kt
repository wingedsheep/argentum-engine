package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TidalWave = card("Tidal Wave") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Create a 5/5 blue Wall creature token with defender. Sacrifice it at the beginning of the next " +
        "end step."

    spell {
        effect = Effects.CreateToken(
            power = 5,
            toughness = 5,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Wall"),
            keywords = setOf(Keyword.DEFENDER),
            sacrificeAtStep = Step.END
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Brian Snõddy"
        flavorText = "When mountains ride the sea, waves live upon the fields."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49a9689b-bf1e-404e-ba08-0b04de4288fb.jpg?1783947101"
    }
}
