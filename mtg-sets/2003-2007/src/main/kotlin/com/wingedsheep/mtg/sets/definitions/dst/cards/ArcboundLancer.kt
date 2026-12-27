package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity

val ArcboundLancer = card("Arcbound Lancer") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Beast"
    power = 0
    toughness = 0
    oracleText = "First strike\n" +
        "Modular 4 (This creature enters with four +1/+1 counters on it. When it dies, you may put its " +
        "+1/+1 counters on target artifact creature.)"

    keywords(Keyword.FIRST_STRIKE)

    modular(4)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7ff3241b-49ba-4243-b8fc-fef600836c8c.jpg?1783944430"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
