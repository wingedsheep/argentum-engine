package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped

val TeferisIsle = card("Teferi's Isle") {
    colorIdentity = "U"
    typeLine = "Legendary Land"
    oracleText = "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)\n" +
        "Teferi's Isle enters tapped.\n" +
        "{T}: Add {U}{U}."

    keywords(Keyword.PHASING)
    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE, 2)
        manaAbility = true
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "330"
        artist = "Gerry Grace"
        flavorText = "The three wizards knew only that this isle held a great mystery—and that patience alone would solve it."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6ed7ca8-fd91-46e3-9149-a3de23c7078e.jpg?1783947034"
    }
}
