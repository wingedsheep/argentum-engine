package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HorribleHordes = card("Horrible Hordes") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Rampage 1 (Whenever this creature becomes blocked, it gets +1/+1 until end of turn for each " +
        "creature blocking it beyond the first.)"

    rampage(1)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "304"
        artist = "Ian Miller"
        flavorText = "Few are able to underestimate the hordes."
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf04f2cd-d9f8-4e0c-adaf-6d38bc14dd7a.jpg?1783947041"
    }
}
