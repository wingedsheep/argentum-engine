package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DrPulaskiCynicalClinician = card("Dr. Pulaski, Cynical Clinician") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Doctor"
    power = 2
    toughness = 2
    oracleText = "Seek out — Whenever you draw your second card each turn, you gain 4 life."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Justyna Dura"
        flavorText = "\"It's a time-honored way to practice medicine, with your head and your heart and your hands.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6d26af7-43c8-49d7-8fb8-ed72b9cd643e.jpg?1793111680"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
