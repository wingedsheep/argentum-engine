package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword

val BigWinner = card("Big Winner") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Warrior Guest"
    power = 5
    toughness = 2
    oracleText = "This creature has trample as long as you control a stickered permanent."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.TRAMPLE, Filters.Self),
            condition = Conditions.YouControl(GameObjectFilter.Permanent.withSticker())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Paolo Parente"
        flavorText = "The results of the test of strength were: Yes."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f68808b7-b22f-47c6-b654-16d95fc9169b.jpg?1783920571"
        ruling("2022-10-07", "The stickered permanent could be Big Winner itself or another permanent you control.")
    }
}
