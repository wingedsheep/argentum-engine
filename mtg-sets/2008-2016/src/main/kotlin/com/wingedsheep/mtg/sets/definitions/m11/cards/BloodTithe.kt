package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Blood Tithe
 * {3}{B}
 * Sorcery
 * Each opponent loses 3 life. You gain life equal to the life lost this way.
 */
val BloodTithe = card("Blood Tithe") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each opponent loses 3 life. You gain life equal to the life lost this way."

    spell {
        effect = Effects.DrainLife(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Robh Ruppel"
        flavorText = "The Crimson Throne may be empty, but its coffers are full."
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf166294-3359-4da4-84d0-006c75c183fd.jpg?1783941819"
    }
}
