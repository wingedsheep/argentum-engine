package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val VineDryad = card("Vine Dryad") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 1
    toughness = 3
    oracleText = "You may exile a green card from your hand rather than pay this spell's mana cost.\n" +
        "Flash\n" +
        "Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)"

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(1, GameObjectFilter.Any.withColor(Color.GREEN), CostZone.HAND)
        )
    )

    keywords(Keyword.FLASH, Keyword.FORESTWALK)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "284"
        artist = "Jeff Laubenstein"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc9c9158-faed-42ae-9f6b-71dee49ff79f.jpg?1783945916"
    }
}
