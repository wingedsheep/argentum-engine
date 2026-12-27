package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity

val ArcboundPrototype = card("Arcbound Prototype") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Assembly-Worker"
    power = 0
    toughness = 0
    oracleText = "Modular 2 (This creature enters with two +1/+1 counters on it. When it dies, you may put its +1/+1 counters on target artifact creature.)"

    modular(2)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "Svetlin Velinov"
        flavorText = "It flickered to life, saw itself alone, and began to build."
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cb0a1a4-9216-47f8-a4e3-20fe0de6a518.jpg?1783926897"
    }
}
