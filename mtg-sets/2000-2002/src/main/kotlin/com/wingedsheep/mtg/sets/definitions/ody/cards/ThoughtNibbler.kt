package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyMaximumHandSize

val ThoughtNibbler = card("Thought Nibbler") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Your maximum hand size is reduced by two."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyMaximumHandSize(amount = DynamicAmounts.fixed(-2))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Arnie Swekel"
        flavorText = "Balshan wizards have long used them to gnaw away the memories they wish to forget."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7284a7fd-cda8-43ac-b119-ad47b33c2ec4.jpg?1783945254"
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you are affected by Cursed Rack (an artifact that sets a player's maximum hand size to four) and then put Thought Nibbler onto the battlefield, your maximum hand size would be two. However, if those permanents entered in the opposite order, your maximum hand size would be four.")
    }
}
