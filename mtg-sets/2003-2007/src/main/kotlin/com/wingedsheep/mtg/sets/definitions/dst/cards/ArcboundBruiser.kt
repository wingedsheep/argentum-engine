package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity

val ArcboundBruiser = card("Arcbound Bruiser") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 0
    toughness = 0
    oracleText = "Modular 3 (This creature enters with three +1/+1 counters on it. When it dies, you may put its " +
        "+1/+1 counters on target artifact creature.)"

    modular(3)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Christopher Moeller"
        flavorText = "Break in case of emergency."
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4672ba6-cd82-4208-bc08-764986899999.jpg?1783944430"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
