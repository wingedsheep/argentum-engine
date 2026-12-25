package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val WindingWurm = card("Winding Wurm") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 6
    toughness = 6
    oracleText = "Echo {4}{G} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)"

    echo(ManaCost.parse("{4}{G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "285"
        artist = "DiTerlizzi"
        flavorText = "Entire trees were stripped of their bark and branches by the wurm's writhing path."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed75dc43-172c-4302-8807-23bfdd65baf4.jpg?1783946308"
    }
}
