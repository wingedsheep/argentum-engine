package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FireNationAmbushers = card("Fire Nation Ambushers") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 2
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)"

    keywords(Keyword.FLASH)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "229"
        artist = "Logan Feliciano"
        flavorText = "\"Hey! That kid's the Avatar!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a20aaa6c-7032-43c1-9e7c-57cf8c8ecfd4.jpg?1783904781"
    }
}
