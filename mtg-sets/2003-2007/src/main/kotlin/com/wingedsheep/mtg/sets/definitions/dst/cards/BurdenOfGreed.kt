package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BurdenOfGreed = card("Burden of Greed") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target player loses 1 life for each tapped artifact they control."

    spell {
        val t = target(Targets.Player)
        effect = Effects.LoseLife(
            DynamicAmounts.battlefield(t.asPlayer, GameObjectFilter.Artifact.tapped()).count(),
            t
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Vance Kovacs"
        flavorText = "\"The one who dies with the most toys is still dead.\"\n—Geth, keeper of the Vault"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d37abcf5-f009-4258-bf32-b93b47cb71dc.jpg?1783944446"
    }
}
