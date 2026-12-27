package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyMaximumHandSize

val ThoughtEater = card("Thought Eater") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Your maximum hand size is reduced by three."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyMaximumHandSize(amount = DynamicAmounts.fixed(-3))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Luca Zontini"
        flavorText = "The first memory it sucks out of its host is how to get rid of it."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e05f63c-f93d-44b9-98e9-c5e3e3aad6b9.jpg?1783945254"
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you are affected by Cursed Rack (an artifact that sets a player's maximum hand size to four) and then put Thought Eater onto the battlefield, your maximum hand size would be one. However, if those permanents entered in the opposite order, your maximum hand size would be four.")
    }
}
