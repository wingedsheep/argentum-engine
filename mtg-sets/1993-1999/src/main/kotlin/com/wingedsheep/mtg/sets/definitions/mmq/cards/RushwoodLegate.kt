package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val RushwoodLegate = card("Rushwood Legate") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 2
    toughness = 1
    oracleText = "If an opponent controls an Island and you control a Forest, you may cast this spell without " +
        "paying its mana cost."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype(Subtype.ISLAND)),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.FOREST))
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "266"
        artist = "Mark Romanoski"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/827b9c99-87d7-493c-9dc3-0c6aa4a61b49.jpg?1783945921"
    }
}
