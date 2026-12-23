package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AlibansTower = card("Aliban's Tower") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target blocking creature gets +3/+1 until end of turn."

    spell {
        val blocker = target(TargetFilter.BlockingCreature)
        effect = Effects.ModifyStats(3, 1, blocker)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61a"
        artist = "Jeff A. Menges"
        flavorText = "\"Those who hide in hollow towers would do well to remember the rain.\"\n—Reyhan, Samite Alchemist"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f711ea8-a73a-42da-8bf7-101ba588f203.jpg?1783947287"
    }
}
