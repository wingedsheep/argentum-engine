package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword

val ScaredStiff = card("Scared Stiff") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Coward Guest"
    power = 3
    toughness = 2
    oracleText = "This creature has menace as long as you control a stickered permanent."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.MENACE, Filters.Self),
            condition = Conditions.YouControl(GameObjectFilter.Permanent.withSticker())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "José Parodi"
        flavorText = "The horrors of Sorin's Haunted Mansion scared Hurrk half to life."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc479ea0-7c38-49ae-9dc6-1c85183fe6c8.jpg?1783920577"
        ruling("2022-10-07", "The stickered permanent could be Scared Stiff itself or another permanent you control.")
    }
}
