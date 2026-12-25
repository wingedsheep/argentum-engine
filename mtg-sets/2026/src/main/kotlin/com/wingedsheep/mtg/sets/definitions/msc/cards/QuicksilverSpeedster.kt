package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType

val QuicksilverSpeedster = card("Quicksilver, Speedster") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 3
    toughness = 4
    oracleText = "Flash\n" +
        "Double strike, haste\n" +
        "As long as Quicksilver is tapped, you may cast spells as though they had flash."

    keywords(Keyword.FLASH, Keyword.DOUBLE_STRIKE, Keyword.HASTE)

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Any, controllerOnly = true)
        condition = Conditions.SourceMatches(GameObjectFilter.Permanent.tapped())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Leroy Steinmann"
        flavorText = "\"Tiresome, this. Next time, try to keep up.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a454bad-c137-4d7c-9fcc-928c0c1798f4.jpg?1783903265"
    }
}
