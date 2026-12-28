package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword

val SanguineSipper = card("Sanguine Sipper") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Vampire Guest"
    power = 3
    toughness = 1
    oracleText = "This creature has lifelink as long as you control a stickered permanent."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.LIFELINK, Filters.Self),
            condition = Conditions.YouControl(GameObjectFilter.Permanent.withSticker())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Ernanda Souza"
        flavorText = "The midway offers every flavor under the sun, even to guests who need to stay out of it."
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2b8ae57-74d4-4484-aead-56fe125f26f8.jpg?1783920606"
        ruling("2022-10-07", "The stickered permanent could be Sanguine Sipper itself or another permanent you control.")
    }
}
