package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Syncopate = card("Syncopate") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {X}. If that spell is countered this way, exile " +
        "it instead of putting it into its owner's graveyard."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.xValue(), exileOnCounter = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Pete Venters"
        flavorText = "\"Memories can't simply be washed away. The mind must be scrubbed clean.\"\n—Ambassador Laquatus"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7850794-4c85-4844-a461-650cd4eaec93.jpg?1783945256"
    }
}
