package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep

val BackToBasics = card("Back to Basics") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Nonbasic lands don't untap during their controllers' untap steps."

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Land.nonbasic(), 0)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Andrew Robinson"
        flavorText = "\"A ruler wears a crown while the rest of us wear hats, but which would you rather have when it's raining?\"\n—Barrin, *Principia*"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fab4cd7e-b56f-4408-a0e9-c07e040cc38f.jpg?1783946363"
    }
}
