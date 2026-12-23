package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RimeDryad = card("Rime Dryad") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 1
    toughness = 2
    oracleText = "Snow forestwalk (This creature can't be blocked as long as defending player controls a snow Forest.)"

    keywords(Keyword.SNOW_FORESTWALK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "260"
        artist = "Heather Hudson"
        flavorText = "\"The Dryads told us to stay, as no new horrors would come when it was so cold. Three of us left anyway. The rest believed their lies, and their skeletons weren't found until the thaw.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a93e6ce-1295-41f8-b454-2dfe321481a6.jpg?1783947473"
        ruling("2004-10-04", "Can’t landwalk through a non-Snow Forest.")
    }
}
