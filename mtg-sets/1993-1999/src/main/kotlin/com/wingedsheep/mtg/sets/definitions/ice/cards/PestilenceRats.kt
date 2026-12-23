package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val PestilenceRats = card("Pestilence Rats") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    toughness = 3
    oracleText = "Pestilence Rats's power is equal to the number of other Rats on the battlefield. (For example, as " +
        "long as there are two other Rats on the battlefield, Pestilence Rats's power and toughness are 2/3.)"

    dynamicPower(
        DynamicAmounts.battlefield(
            Player.Each, GameObjectFilter.Permanent.withSubtype(Subtype.RAT), excludeSelf = true
        ).count()
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "157"
        artist = "Jeff A. Menges"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bff7f6a6-0e90-4eb4-b76e-d98454975fb6.jpg?1783947496"
        ruling("2004-10-04", "Does not count itself for determining power. It only counts other Rats.")
    }
}
