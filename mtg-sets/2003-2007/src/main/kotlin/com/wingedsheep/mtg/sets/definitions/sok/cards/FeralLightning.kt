package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FeralLightning = card("Feral Lightning") {
    manaCost = "{3}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Create three 3/1 red Elemental creature tokens with haste. Exile them at the beginning of the next end step."

    spell {
        effect = Effects.CreateToken(
            count = 3,
            power = 3,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/e/4/e4a9051b-f964-43f9-877b-ea4f17620ecb.jpg?1783915251",
            exileAtStep = Step.END
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Chippy"
        flavorText = "They moved like apes, but a thousand times swifter, prying into every corner, leaving pawprints of ash."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2391265f-ef0c-463f-9371-5a0b71dbbb49.jpg?1783944148"
    }
}
