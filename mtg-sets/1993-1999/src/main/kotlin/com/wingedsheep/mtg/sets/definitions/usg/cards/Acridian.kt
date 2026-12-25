package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val Acridian = card("Acridian") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 4
    oracleText = "Echo {1}{G} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)"

    echo(ManaCost.parse("{1}{G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "230"
        artist = "rk post"
        flavorText = "The elves of Argoth were trained to ride these creatures, even when their mounts traveled upside-down."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05d5a38f-5a60-46da-af1c-440e4bf7fe9e.jpg?1783946321"
    }
}
