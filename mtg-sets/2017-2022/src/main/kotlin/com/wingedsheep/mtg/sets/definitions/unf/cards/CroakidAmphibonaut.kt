package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword

val CroakidAmphibonaut = card("Croakid Amphibonaut") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Frog Guest"
    power = 4
    toughness = 3
    oracleText = "This creature has flying as long as you control a stickered permanent."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FLYING, Filters.Self),
            condition = Conditions.YouControl(GameObjectFilter.Permanent.withSticker())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "43"
        artist = "Gaboleps"
        flavorText = "\"I designed the Astrotorium's jetpacks to be lightweight and inexpensive. Nobody mentioned reliable.\"\n—Truss, chief engineer"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28693e54-c171-4c14-bfa3-bed417779cd4.jpg?1783920598"
        ruling("2022-10-07", "The stickered permanent could be Croakid Amphibonaut itself or another permanent you control.")
    }
}
