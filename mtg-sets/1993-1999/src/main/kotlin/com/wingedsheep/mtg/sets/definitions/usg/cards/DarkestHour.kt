package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DarkestHour = card("Darkest Hour") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "All creatures are black."

    staticAbility {
        ability = SetColors(setOf(Color.BLACK), GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Heather Hudson"
        flavorText = "\"Yawgmoth spent eons wrapping Phyrexians in human skin. They are the sleeper agents, and they are everywhere.\"\n—Xantcha, to Urza"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1ad98ca8-d358-450a-8439-5abf57197b83.jpg?1783946347"
        ruling("2013-04-15", "Affected creatures lose all other colors and are mono-black.")
    }
}
