package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CrashTheParty = card("Crash the Party") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Create a tapped 4/4 green Rhino Warrior creature token for each tapped creature you control."

    spell {
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().tapped()).count(),
            creatureTypes = setOf("Rhino", "Warrior"),
            colors = setOf(Color.GREEN),
            tapped = true,
            imageUri = "https://cards.scryfall.io/normal/front/2/3/230419f9-a9f7-441d-bad7-0ed867326aa1.jpg?1783922959"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Ben Wootten"
        flavorText = "The profits from that night barely paid for the damages."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bfaa187-580f-4bb7-bc9b-0d3998098833.jpg?1783923358"
        ruling("2022-04-29", "The tokens created by Crash the Party don't enter the battlefield attacking.")
    }
}
