package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.dsl.riot
import com.wingedsheep.sdk.model.Rarity

val ArcboundSlasher = card("Arcbound Slasher") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Cat"
    power = 0
    toughness = 0
    oracleText = "Modular 4 (This creature enters with four +1/+1 counters on it. When it dies, you may put its +1/+1 counters on target artifact creature.)\n" +
        "Riot (This creature enters with your choice of an additional +1/+1 counter or haste.)"

    modular(4)

    // Riot (printed) — the helper lowers the choice, the counter and the haste grant.
    riot()

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dcafff1a-e220-40ff-8c00-de6037219bc6.jpg?1783926851"
    }
}
