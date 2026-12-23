package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LegionsOfLimDul = card("Legions of Lim-Dûl") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 3
    oracleText = "Snow swampwalk (This creature can't be blocked as long as defending player controls a snow Swamp.)"

    keywords(Keyword.SNOW_SWAMPWALK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Anson Maddocks"
        flavorText = "\"I have seen the faces of my dead friends among that grim band, and I can bear no more.\"\n—Lucilde Fiksdotter, Leader of the Order of the White Shield"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75b67eb2-b60e-46b4-9d48-11c284957bec.jpg?1783947499"
    }
}
