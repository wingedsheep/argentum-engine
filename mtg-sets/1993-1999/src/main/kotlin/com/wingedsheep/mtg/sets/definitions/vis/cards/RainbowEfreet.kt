package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RainbowEfreet = card("Rainbow Efreet") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Efreet"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "{U}{U}: This creature phases out. (While it's phased out, it's treated as though it doesn't " +
        "exist. It phases in before you untap during your next untap step.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}{U}")
        effect = Effects.PhaseOut()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Nathalie Hertz"
        flavorText = "\"A beauty made more so by its fleeting visitations.\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d6f03a6-3665-40e4-ae68-640913972770.jpg?1783946998"
    }
}
