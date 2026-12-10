package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Prickly Boggart — Morningtide #74
 * {B} · Creature — Goblin Rogue · 1/1
 *
 * Fear
 */
val PricklyBoggart = card("Prickly Boggart") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goblin Rogue"
    power = 1
    toughness = 1
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)"

    keywords(Keyword.FEAR)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Jesper Ejsing"
        flavorText = "\"Even without the spines, who would dare to touch it?\"\n—Desmera, perfect of Wren's Run"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55121b63-22a6-4923-82e9-c55f66742980.jpg?1783942790"
    }
}
