package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WandasVision = card("Wanda's Vision") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast your second spell each turn, exile cards from the top of your library until you " +
        "exile a nonland card. You may cast that card without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.you.castsNth(2)
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(seen)
            castOneForFree(hit)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "708"
        artist = "Peter Scanlan"
        flavorText = "\"I made a family, just like everyone else.\"\n—Scarlet Witch, Wanda Maximoff"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43cf33cc-c1ac-4196-aa82-b27083694f64.jpg?1783903042"
    }
}
