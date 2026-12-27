package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyMaximumHandSize

val MinamoScrollkeeper = card("Minamo Scrollkeeper") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 3
    oracleText = "Defender\n" +
        "Your maximum hand size is increased by one."

    keywords(Keyword.DEFENDER)

    staticAbility {
        ability = ModifyMaximumHandSize(amount = DynamicAmounts.fixed(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Paolo Parente"
        flavorText = "The scrollkeepers never stepped an inch away from the doors of the Great Library, not even when the ogres and their oni masters swept through Minamo."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b37f85e2-63bb-4c9a-8290-0bb8e2318e68.jpg?1783944163"
        ruling("2013-04-15", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you put Null Profusion (an enchantment that says your maximum hand size is two) onto the battlefield and then put Minamo Scrollkeeper onto the battlefield, your maximum hand size will be three. However, if those permanents entered the battlefield in the opposite order, your maximum hand size would be two.")
    }
}
