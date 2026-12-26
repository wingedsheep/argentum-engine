package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val SkyshroudCutter = card("Skyshroud Cutter") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "If you control a Forest, rather than pay this spell's mana cost, you may have each other player " +
        "gain 5 life."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(Costs.additional.OthersGainLife(5, eachOtherPlayer = true)),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Forest"))
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a558c4f5-a716-4e46-9234-5f84f1bd57aa.jpg?1783945812"
    }
}
