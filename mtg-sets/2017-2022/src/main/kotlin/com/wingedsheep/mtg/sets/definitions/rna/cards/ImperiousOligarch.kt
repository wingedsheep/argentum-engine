package com.wingedsheep.mtg.sets.definitions.rna.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.afterlife
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Imperious Oligarch — Ravnica Allegiance #184
 * {W}{B} · Creature — Human Cleric · 2/1
 *
 * Vigilance
 * Afterlife 1 (When this creature dies, create a 1/1 white and black Spirit creature token with flying.)
 */
val ImperiousOligarch = card("Imperious Oligarch") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 1
    oracleText = "Vigilance\nAfterlife 1 (When this creature dies, create a 1/1 white and black Spirit " +
        "creature token with flying.)"

    keywords(Keyword.VIGILANCE)

    afterlife(1, imageUri = "https://cards.scryfall.io/normal/front/4/5/45b3bdd7-b093-4bfd-8a9a-965e72bfefb3.jpg?1783933602")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "184"
        artist = "Johannes Voss"
        flavorText = "The rights of ghosts are strictly protected under Orzhov bylaws, and those who enforce " +
            "them can count on the ghosts' assistance."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd27ba9e-5b9c-468f-9a44-bf2e89138e72.jpg?1783933646"
    }
}
