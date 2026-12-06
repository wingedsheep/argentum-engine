package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Bestial Menace
 * {3}{G}{G}
 * Sorcery
 * Create a 1/1 green Snake creature token, a 2/2 green Wolf creature token, and a 3/3 green
 * Elephant creature token.
 *
 * Three [Effects.CreateToken] calls chained with `then`.
 */
val BestialMenace = card("Bestial Menace") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create a 1/1 green Snake creature token, a 2/2 green Wolf creature token, " +
        "and a 3/3 green Elephant creature token."

    spell {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Snake"),
        ) then Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wolf"),
        ) then Effects.CreateToken(
            power = 3,
            toughness = 3,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Elephant"),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Andrew Robinson"
        flavorText = "\"My battle cry reaches ears far keener than yours.\"\n—Saidah, Joraga hunter"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/434b99c2-26f5-4d45-8453-77d9dedb7892.jpg?1783942046"
    }
}
