package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val VugLizard = card("Vug Lizard") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 3
    toughness = 4
    oracleText = "Mountainwalk (This creature can't be blocked as long as defending player controls a Mountain.)\n" +
        "Echo {1}{R}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.MOUNTAINWALK)

    echo(ManaCost.parse("{1}{R}{R}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "227"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39bbb1f6-f3c4-4e11-bb71-91ea31797d1e.jpg?1783946322"
    }
}
