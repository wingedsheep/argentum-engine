package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CuriousHerd = card("Curious Herd") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose target opponent. You create X 3/3 green Beast creature tokens, where X is the number of " +
        "artifacts that player controls."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.CreateToken(
                power = 3,
                toughness = 3,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Beast"),
                count = DynamicAmounts.battlefield(t.asPlayer, GameObjectFilter.Artifact).count(),
                imageUri = "https://cards.scryfall.io/normal/front/c/a/ca8e8a9a-d673-4644-9eec-f4f549307d9b.jpg?1793363664",
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Zoltan Boros"
        flavorText = "\"If you don't break camp as you leave, you'll return to find it broken for you.\"\n—Jonald, mission naturalist"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a20acbc-6ca8-4b0c-ab7e-4bb8d429336b.jpg?1783931210"
    }
}
