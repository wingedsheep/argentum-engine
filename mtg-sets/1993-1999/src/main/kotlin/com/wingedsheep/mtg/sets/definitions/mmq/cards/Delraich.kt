package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val Delraich = card("Delraich") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 6
    toughness = 6
    oracleText = "You may sacrifice three black creatures rather than pay this spell's mana cost.\n" +
        "Trample"

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.SacrificePermanent(GameObjectFilter.Creature.withColor(Color.BLACK), count = 3)
        )
    )

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Todd Lockwood"
        flavorText = "It wears the souls of its victims like jewels on a chain."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da64094f-df6e-4c43-b4ae-03aab6b92816.jpg?1783945953"
    }
}
