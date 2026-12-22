package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SuqAtaLancer = card("Suq'Ata Lancer") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Haste\n" +
        "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets " +
        "-1/-1 until end of turn.)"

    keywords(Keyword.HASTE, Keyword.FLANKING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Jeff Miracola"
        flavorText = "\"Never stop 'til you see your lance come out the other side.\"\n—Telim'Tor"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/2884d8df-7fd5-4247-9da5-38c31333ff5d.jpg?1783946986"
    }
}
