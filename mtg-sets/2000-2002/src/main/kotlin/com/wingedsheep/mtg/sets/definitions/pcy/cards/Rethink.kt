package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Rethink = card("Rethink") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {X}, where X is its mana value."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.manaValueOf(t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Matt Cavotta"
        flavorText = "\"Are you *sure* you want to do that?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/1/915ae03f-22f3-4ecc-a875-5226d8dec384.jpg?1783945790"
        ruling("2004-10-04", "The spell’s controller gets the option to pay when this spell resolves.")
    }
}
