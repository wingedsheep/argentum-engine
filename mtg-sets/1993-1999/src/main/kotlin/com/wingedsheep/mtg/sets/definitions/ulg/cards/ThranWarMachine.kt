package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

val ThranWarMachine = card("Thran War Machine") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 4
    toughness = 5
    oracleText = "Echo {4} (At the beginning of your upkeep, if this came under your control since the beginning of " +
        "your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "This creature attacks each combat if able."

    echo(ManaCost.parse("{4}"))

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5908714a-be91-4279-b87e-e2bc09dbaaba.jpg?1783946221"
    }
}
