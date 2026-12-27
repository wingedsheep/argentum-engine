package com.wingedsheep.mtg.sets.definitions.ydmu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WanderingTreefolk = card("Wandering Treefolk") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 2
    toughness = 3
    oracleText = "Vigilance\n" +
        "Domain — {7}{G}: Seek a creature card. This ability costs {1} less to activate for each basic land type among lands you control."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Mana("{7}{G}")
        genericCostReduction = DynamicAmounts.domain()
        effect = Patterns.Library.seek(GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Iris Compiet"
        flavorText = "\"It is a pleasure to make your acquaintance, Ichabod.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/8/3844dea9-b922-4af0-8527-2d9439e96086.jpg?1793866139"
    }
}
