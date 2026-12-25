package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val SimianGrunts = card("Simian Grunts") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape"
    power = 3
    toughness = 4
    oracleText = "Flash\n" +
        "Echo {2}{G} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.FLASH)

    echo(ManaCost.parse("{2}{G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Pete Venters"
        flavorText = "These monkeys mean business."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0aaea3e-a67a-4d9c-9059-e6beb05f97b1.jpg?1783946227"
        ruling("2004-10-04", "This card is always a creature spell and is never an instant spell, no matter when you cast it.")
    }
}
