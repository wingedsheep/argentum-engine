package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val WaitingInTheWeeds = card("Waiting in the Weeds") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player creates a 1/1 green Cat creature token for each untapped Forest they control."

    spell {
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.CreateToken(
                count = DynamicAmounts.battlefield(
                    Player.You, GameObjectFilter.Land.withSubtype(Subtype.FOREST).untapped()
                ).count(),
                power = 1,
                toughness = 1,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Cat")
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "252"
        artist = "Susan Van Camp"
        flavorText = "The trees have ears, eyes, and teeth."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f91ec4e-6818-46f4-94da-f3f8c4489fb2.jpg?1783947056"
    }
}
