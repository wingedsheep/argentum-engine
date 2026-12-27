package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val IcehideGolem = card("Icehide Golem") {
    manaCost = "{S}"
    colorIdentity = ""
    typeLine = "Snow Artifact Creature — Golem"
    power = 2
    toughness = 2
    oracleText = "({S} can be paid with one mana from a snow source.)"


    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "224"
        artist = "Paul Scott Canavan"
        flavorText = "In colder climates, ice is more obedient than stone."
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2671c36-96fa-49e3-90dc-52820b2c8a62.jpg?1783933074"
    }
}
