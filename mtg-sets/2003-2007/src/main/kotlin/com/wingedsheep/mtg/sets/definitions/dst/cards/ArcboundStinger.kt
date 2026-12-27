package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity

val ArcboundStinger = card("Arcbound Stinger") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "Modular 1 (This creature enters with a +1/+1 counter on it. When it dies, you may put its +1/+1 " +
        "counters on target artifact creature.)"

    keywords(Keyword.FLYING)

    modular(1)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c397ea22-93cd-498a-a493-9af841d09bf5.jpg?1783944430"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
