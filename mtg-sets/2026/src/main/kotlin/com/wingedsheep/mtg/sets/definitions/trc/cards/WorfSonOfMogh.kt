package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WorfSonOfMogh = card("Worf, Son of Mogh") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Klingon Warrior Officer"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "Other Officers you control get +1/+1.\n" +
        "Seek out — Whenever you draw your second card each turn, create a 1/1 red Officer creature token."

    keywords(Keyword.MENACE)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Officer")).other())
    }

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Officer"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/0/1/012b04de-d9a5-4b12-afc8-cdf54bc42fc9.jpg?1793364763"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Borja Pindado"
        flavorText = "\"I am a Klingon! If you doubt it, a demonstration can be arranged!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d74900c9-aedc-4fcd-a074-43ff0ff61805.jpg?1793111815"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
