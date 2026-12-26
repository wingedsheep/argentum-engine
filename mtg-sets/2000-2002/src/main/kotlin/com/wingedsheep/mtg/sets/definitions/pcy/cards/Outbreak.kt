package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val Outbreak = card("Outbreak") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You may discard a Swamp card rather than pay this spell's mana cost.\n" +
        "Choose a creature type. All creatures of that type get -1/-1 until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(Costs.additional.DiscardCards(filter = Filters.SwampCard))
    )

    spell {
        effect = Patterns.CreatureType.chooseCreatureTypeModifyStats(
            DynamicAmounts.fixed(-1), DynamicAmounts.fixed(-1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Quinton Hoover"
        flavorText = "This plague chooses its victims."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f43c30d9-23a5-4872-925d-3427f5f57995.jpg?1783945783"
    }
}
