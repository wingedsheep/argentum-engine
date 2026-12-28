package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BlackHole = card("Black Hole") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature and up to X other target creatures, where X is the number of Attractions you've visited this turn."

    spell {
        targets(TargetFilter.Creature, minCount = 1, unlimited = true, dynamicMaxCount = DynamicAmounts.attractionsVisitedThisTurn() + 1)
        effect = Effects.Pipeline {
            destroy(gather(CardSource.ChosenTargets))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Greg Bobrowski"
        flavorText = "\"Code Dark Donut! Code Dark Donut! All available fun specialists, please report to the Roil Coaster immediately!\"\n—Truss, chief engineer"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ed3fc60-9079-486b-a05e-00f926a99b4e.jpg?1783920586"
        ruling("2022-10-07", "Count the number of Attractions you’ve visited this turn as you cast Black Hole to determine how many targets you may choose. Those Attractions don’t have to still be on the battlefield as you cast Black Hole.")
    }
}
