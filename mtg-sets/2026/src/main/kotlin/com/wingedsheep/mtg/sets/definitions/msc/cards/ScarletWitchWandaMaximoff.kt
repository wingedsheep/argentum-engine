package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ScarletWitchWandaMaximoff = card("Scarlet Witch, Wanda Maximoff") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Mutant Warlock Hero"
    power = 2
    toughness = 3
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)"

    keywords(Keyword.MENACE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "855"
        artist = "Scott M. Fischer"
        flavorText = "\"Reality is not solid or immutable. It is but a slightly stable raft, tossing upon a sea of chaos.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0ff25079-f930-47cd-a77a-bd1c32024559.jpg?1783902991"
    }
}
