package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped

/**
 * Rusted Sentinel
 * {4}
 * Artifact Creature — Golem
 * 3 / 4
 *
 * This creature enters tapped.
 */
val RustedSentinel = card("Rusted Sentinel") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    oracleText = "This creature enters tapped."
    power = 3
    toughness = 4

    replacementEffect(EntersTapped())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "215"
        artist = "Jason Felix"
        flavorText = "It has to deliberate a moment on the best way to break your face."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cba5fc44-4b9a-418b-a4e0-26d2c3a1eca4.jpg"
    }
}
