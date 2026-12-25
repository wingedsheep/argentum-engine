package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val ViashinoOutrider = card("Viashino Outrider") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 4
    toughness = 3
    oracleText = "Echo {2}{R} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)"

    echo(ManaCost.parse("{2}{R}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "223"
        artist = "Ciruelo"
        flavorText = "\"Give thy ration to thy mount, if the road be long. So sayeth the bey.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26ba659c-7e0f-4d8b-b91c-3c0725102ba2.jpg?1783946323"
    }
}
