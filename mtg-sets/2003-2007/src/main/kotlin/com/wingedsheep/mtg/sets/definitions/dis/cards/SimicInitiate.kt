package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity

val SimicInitiate = card("Simic Initiate") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 1 (This creature enters with a +1/+1 counter on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)"

    graft(1)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Dany Orizio"
        flavorText = "Simic initiates begin their training as experimental subjects. Failures are flushed to the undersewers."
        imageUri = "https://cards.scryfall.io/normal/front/6/6/6602c592-3cde-4e73-919c-1d3f3df22092.jpg?1783943410"
    }
}
