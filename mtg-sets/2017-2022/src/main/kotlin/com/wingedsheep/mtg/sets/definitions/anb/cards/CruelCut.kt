package com.wingedsheep.mtg.sets.definitions.anb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CruelCut = card("Cruel Cut") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target creature with power 2 or less."

    spell {
        val t = target(TargetFilter.Creature.powerAtMost(2))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/343bba3d-d235-4855-8ab2-cb715f29fb60.jpg?1783929822"
    }
}
