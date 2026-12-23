package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Wurmcalling — Time Spiral #234 (canonical printing)
 * {X}{G} · Sorcery
 *
 * Buyback {2}{G}
 * Create an X/X green Wurm creature token.
 */
val Wurmcalling = card("Wurmcalling") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Buyback {2}{G} (You may pay an additional {2}{G} as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Create an X/X green Wurm creature token."

    keywordAbility(KeywordAbility.buyback("{2}{G}"))

    spell {
        val x = DynamicAmounts.xValue()
        effect = Effects.CreateDynamicToken(
            dynamicPower = x,
            dynamicToughness = x,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wurm"),
            imageUri = "https://cards.scryfall.io/normal/front/3/f/3fd53493-ac85-4dd0-b1db-0ae0130ea2d4.jpg?1783936581",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "234"
        artist = "Jeff Easley"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85402aef-3fb1-4e78-9103-e2e47e5f3c65.jpg?1783943203"
    }
}
