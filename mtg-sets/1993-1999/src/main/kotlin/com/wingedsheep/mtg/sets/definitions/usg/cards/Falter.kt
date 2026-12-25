package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Falter = card("Falter") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Creatures without flying can't block this turn."

    spell {
        effect = Effects.CantBlockGroup(GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "184"
        artist = "Mike Raabe"
        flavorText = "Like a sleeping dragon, Shiv stirs and groans at times."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e279126c-0512-4ee6-ad83-6fdfc7ae46c5.jpg?1783946332"
    }
}
