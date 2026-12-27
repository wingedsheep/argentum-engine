package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity

val ArcboundMouser = card("Arcbound Mouser") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Cat"
    power = 0
    toughness = 0
    oracleText = "Lifelink\n" +
        "Modular 1 (This creature enters with a +1/+1 counter on it. When it dies, you may put its +1/+1 counters on target artifact creature.)"

    keywords(Keyword.LIFELINK)
    modular(1)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Campbell White"
        flavorText = "It doesn't purr. It hums."
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d66e724-49ee-4f08-a160-584350de1d95.jpg?1783926896"
    }
}
