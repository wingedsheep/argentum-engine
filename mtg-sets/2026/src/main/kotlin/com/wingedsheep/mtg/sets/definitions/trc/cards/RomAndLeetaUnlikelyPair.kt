package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RomAndLeetaUnlikelyPair = card("Rom and Leeta, Unlikely Pair") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Ferengi Bajoran"
    power = 4
    toughness = 3
    oracleText = "Seek out — Whenever you draw your second card each turn, create two tapped Treasure tokens."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateTreasure(2, tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Nikki Dawes"
        flavorText = "It was a perfect match. Rom had the heart of a Bajoran and Leeta had the Ferengi flare for business."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bba1d93-0904-464b-9797-a0f0f4b05df8.jpg?1793156069"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
