package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GibberingHyenas = card("Gibbering Hyenas") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hyena"
    power = 3
    toughness = 2
    oracleText = "This creature can't block black creatures."

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.notColor(Color.BLACK))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "219"
        artist = "Una Fricker"
        flavorText = "Hyenas laughing—what's the joke?\n—Femeref phrase meaning \"that's not funny\""
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a252a1f5-bba5-4525-8141-57caea9624e9.jpg?1783947067"
    }
}
