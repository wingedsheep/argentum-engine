package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val SpoilsOfBlood = card("Spoils of Blood") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Create an X/X black Horror creature token, where X is the number of creatures that died this turn."

    spell {
        val deaths = DynamicAmounts.creaturesDiedThisTurn(Player.Each)
        effect = Effects.CreateDynamicToken(
            dynamicPower = deaths,
            dynamicToughness = deaths,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Horror"),
            imageUri = "https://cards.scryfall.io/normal/front/f/a/fadae5ee-1973-4905-8b37-69e826523905.jpg?1783938797",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Erica Yang"
        flavorText = "\"There are always leftovers.\"\n—Derecht, flesh carver"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9df391c-eb76-45b1-a58d-8211538a22ac.jpg?1783938867"
        ruling("2014-11-07", "Use the number of creatures that died that turn as Spoils of Blood resolves to determine the value of X. In other words, creatures that die in response to Spoils of Blood will count.")
    }
}
