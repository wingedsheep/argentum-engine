package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sorin's Vengeance
 * {4}{B}{B}{B}
 * Sorcery
 *
 * Sorin's Vengeance deals 10 damage to target player or planeswalker and you gain 10 life.
 */
val SorinsVengeance = card("Sorin's Vengeance") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Sorin's Vengeance deals 10 damage to target player or planeswalker and you gain 10 life."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(10, t) then Effects.GainLife(10)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Jana Schirmer & Johannes Voss"
        flavorText = "\"Cherish these last moments. Though your miserable life has come to nothing, I have given it a magnificent end.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cb62846-c5da-4c7c-b0d7-9b677dce68d1.jpg"
    }
}
