package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GrendelSpawnOfKnull = card("Grendel, Spawn of Knull") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Symbiote Dragon Villain"
    power = 3
    toughness = 3
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Deathtouch (Any amount of damage this deals to a creature is enough to destroy it.)"

    keywords(Keyword.FLYING, Keyword.DEATHTOUCH)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Steve Prescott"
        flavorText = "An ancient terror from beyond the stars now awakens to ravage the world."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fa7a8dc-67b3-4f96-af6e-98bb0a052d92.jpg?1783905373"
    }
}
