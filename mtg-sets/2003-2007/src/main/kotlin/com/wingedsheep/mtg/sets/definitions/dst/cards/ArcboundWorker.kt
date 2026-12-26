package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity

val ArcboundWorker = card("Arcbound Worker") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 0
    toughness = 0
    oracleText = "Modular 1 (This creature enters with a +1/+1 counter on it. When it dies, you may put its +1/+1 " +
        "counters on target artifact creature.)"

    modular(1)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104"
        artist = "Darrell Riche"
        flavorText = "The parts are as strong as the whole."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75561093-8892-4b51-813a-c933a06d8cbd.jpg?1783944429"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
