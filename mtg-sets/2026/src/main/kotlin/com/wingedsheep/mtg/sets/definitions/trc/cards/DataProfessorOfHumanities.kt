package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DataProfessorOfHumanities = card("Data, Professor of Humanities") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Android Scientist"
    power = 3
    toughness = 4
    oracleText = "Seek out — Whenever you draw your second card each turn, create two 1/1 blue Faerie creature " +
        "tokens with flying."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Faerie"),
            colors = setOf(Color.BLUE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/1/d1c0556e-ba3c-4a8e-b704-8eaa7c4dba1c.jpg?1783908591"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "189"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59eedf7b-0738-4a42-88d0-4ba7c7b73480.jpg?1793187676"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
