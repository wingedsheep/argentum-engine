package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KingCheetah = card("King Cheetah") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat"
    power = 3
    toughness = 2
    oracleText = "Flash"

    keywords(Keyword.FLASH)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Terese Nielsen"
        flavorText = "If you find yourself and a friend being chased by a King Cheetah, you have but one chance: Trip your friend.\n—Suq'Ata wisdom"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38149d49-8661-427c-9338-93c11a2a8093.jpg?1783946982"
        ruling("2005-08-01", "King Cheetah is always a Creature spell, never an instant, regardless of when you cast it.")
    }
}
