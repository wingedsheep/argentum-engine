package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val ShivanRaptor = card("Shivan Raptor") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dinosaur"
    power = 3
    toughness = 1
    oracleText = "First strike, haste\n" +
        "Echo {2}{R} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.FIRST_STRIKE, Keyword.HASTE)

    echo(ManaCost.parse("{2}{R}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "215"
        artist = "Bob Eggleton"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fc45153-3cb1-43bc-b694-06f6a74b3eb7.jpg?1783946325"
    }
}
