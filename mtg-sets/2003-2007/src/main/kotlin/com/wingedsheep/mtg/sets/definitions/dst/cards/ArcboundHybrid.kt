package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity

val ArcboundHybrid = card("Arcbound Hybrid") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Beast"
    power = 0
    toughness = 0
    oracleText = "Haste\n" +
        "Modular 2 (This creature enters with two +1/+1 counters on it. When it dies, you may put its " +
        "+1/+1 counters on target artifact creature.)"

    keywords(Keyword.HASTE)

    modular(2)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2f33f9d-dffd-4742-92c6-be7fe6463dca.jpg?1783944430"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
