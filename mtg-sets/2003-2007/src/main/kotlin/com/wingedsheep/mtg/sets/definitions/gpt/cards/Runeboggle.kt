package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Runeboggle = card("Runeboggle") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {1}.\n" +
        "Draw a card."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{1}") then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Ron Spencer"
        flavorText = "\"Ever try to count hyperactive schoolchildren while someone shouts random numbers in your ear? It's like that.\"\n—Geetra, frustrated mage"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37b2fb23-f8b5-4f83-9b29-b18507acaa1a.jpg"
        ruling("2006-02-01", "You draw a card even if the player pays {1}.")
    }
}
