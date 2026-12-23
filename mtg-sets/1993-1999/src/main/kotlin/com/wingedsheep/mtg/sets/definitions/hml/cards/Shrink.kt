package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Shrink = card("Shrink") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets -5/-0 until end of turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-5, 0, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97a"
        artist = "Liz Danforth"
        flavorText = "\"The smallest beast can yet have the greatest heart.\"\n—Gemma, Willow Priestess"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30785867-32f7-46c9-94c2-775078e792ae.jpg?1783947277"
    }
}
