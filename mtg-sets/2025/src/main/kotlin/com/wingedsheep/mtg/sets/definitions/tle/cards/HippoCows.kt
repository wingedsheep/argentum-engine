package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HippoCows = card("Hippo-Cows") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hippo Ox"
    power = 5
    toughness = 4
    oracleText = "Trample (This creature can deal excess combat damage to the player it's attacking.)"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "252"
        artist = "Brandon L. Hunt"
        flavorText = "While hippo-cows are relatively docile, wise farmers still prefer to keep a safe distance."
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24ca6ca8-e239-4fe5-8711-24098b74e2fe.jpg?1783904773"
    }
}
