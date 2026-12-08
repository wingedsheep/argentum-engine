package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity

/**
 * Fire-Field Ogre
 * {1}{U}{B}{R}
 * Creature — Ogre Mutant
 * 4/2
 * First strike
 * Unearth {U}{B}{R}
 */
val FireFieldOgre = card("Fire-Field Ogre") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Creature — Ogre Mutant"
    power = 4
    toughness = 2
    oracleText = "First strike\n" +
        "Unearth {U}{B}{R} ({U}{B}{R}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywords(Keyword.FIRST_STRIKE)
    unearth("{U}{B}{R}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "168"
        artist = "Mitch Cotie"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70db6085-9707-4902-966d-b13bb6a0f62f.jpg?1783942545"
    }
}
