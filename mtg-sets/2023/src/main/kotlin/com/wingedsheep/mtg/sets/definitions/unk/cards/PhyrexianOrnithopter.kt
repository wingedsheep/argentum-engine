package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val PhyrexianOrnithopter = card("Phyrexian Ornithopter") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Thopter"
    power = 0
    toughness = 2
    oracleText = "Flying, toxic 1"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.toxic(1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20230254"
        artist = ""
        flavorText = "Regardless of the century, plane, species, interplanar threat, or if it's just a special card for MagicCon Philadelphia, developing artificers never fail to invent the ornithopter."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f35db42-8484-40ad-b8a4-8511414b1793.jpg?1783917769"
    }
}
