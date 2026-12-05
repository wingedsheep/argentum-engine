package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Jagwasp Swarm
 * {3}{B}
 * Creature — Insect
 * 3/2
 * Flying
 */
val JagwaspSwarm = card("Jagwasp Swarm") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 3
    toughness = 2
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Austin Hsu"
        flavorText = "\"You know how to tell a sapling explorer from an old hardhead? See which one mistakes " +
            "a swarm of jagwasps for the setting sun.\"\n—Chadir the Navigator"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd4e933b-de65-4089-877f-c598004b8e7e.jpg"
    }
}
