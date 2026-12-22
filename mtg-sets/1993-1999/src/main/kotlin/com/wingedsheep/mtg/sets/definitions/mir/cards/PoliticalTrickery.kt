package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PoliticalTrickery = card("Political Trickery") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exchange control of target land you control and target land an opponent controls. (This effect " +
        "lasts indefinitely.)"

    spell {
        val yours = target(TargetFilter.LandYouControl)
        val theirs = target(TargetFilter(GameObjectFilter.Land.opponentControls()))
        effect = Effects.ExchangeControl(yours, theirs)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Scott Kirschner"
        flavorText = "\"Politics is a game—move a stone here, move a stone there—except sometimes the stones bleed.\"\n—Shauku, Endbringer"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e56e720-5e8b-4685-969c-e073de78b9a1.jpg?1783947106"
    }
}
