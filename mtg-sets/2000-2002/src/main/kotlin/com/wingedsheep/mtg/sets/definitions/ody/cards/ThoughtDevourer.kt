package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyMaximumHandSize

val ThoughtDevourer = card("Thought Devourer") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Your maximum hand size is reduced by four."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyMaximumHandSize(amount = DynamicAmounts.fixed(-4))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Jim Nelson"
        flavorText = "Thinking is hard."
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba7a96ee-e2d1-4d76-a09e-d6868ddd9282.jpg?1783945255"
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you are affected by Cursed Rack (an artifact that sets a player's maximum hand size to four) and then put Thought Devourer onto the battlefield, your maximum hand size would be zero. However, if those permanents entered in the opposite order, your maximum hand size would be four.")
    }
}
