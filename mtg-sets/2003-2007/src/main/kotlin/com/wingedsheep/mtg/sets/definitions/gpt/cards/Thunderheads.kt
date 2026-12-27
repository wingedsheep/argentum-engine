package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val Thunderheads = card("Thunderheads") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Replicate {2}{U} (When you cast this spell, copy it for each time you paid its replicate cost.)\n" +
        "Create a 3/3 blue Weird creature token with defender and flying. Exile it at the beginning of the next end step."

    keywordAbility(KeywordAbility.replicate("{2}{U}"))

    spell {
        effect = Effects.CreateToken(
            power = 3,
            toughness = 3,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Weird"),
            keywords = setOf(Keyword.DEFENDER, Keyword.FLYING),
            exileAtStep = Step.END,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Hideaki Takamura"
        flavorText = "The clouds grew thick, and then they grew teeth."
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56de9727-021e-4b37-b80b-08dcd898aec0.jpg"
    }
}
