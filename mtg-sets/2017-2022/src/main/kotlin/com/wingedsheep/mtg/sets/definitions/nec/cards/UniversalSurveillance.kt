package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val UniversalSurveillance = card("Universal Surveillance") {
    manaCost = "{X}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Improvise (Your artifacts can help cast this spell. Each artifact you tap after you're done " +
        "activating mana abilities pays for {1}.)\n" +
        "Draw X cards."

    keywords(Keyword.IMPROVISE)

    spell {
        effect = Effects.DrawCards(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Aaron J. Riley"
        flavorText = "Few outside the Saiba Futurists know the true extent of their data-extraction network."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b2f5584-df67-439b-b0f0-9c0fdf62f18f.jpg?1783923994"
    }
}
