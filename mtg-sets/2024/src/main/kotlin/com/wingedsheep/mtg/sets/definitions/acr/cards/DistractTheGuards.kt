package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.freerunning
import com.wingedsheep.sdk.model.Rarity

val DistractTheGuards = card("Distract the Guards") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Freerunning {1}{W} (You may cast this spell for its freerunning cost if you dealt combat damage to a player this turn with an Assassin or commander.)\n" +
        "Create three 1/1 white Human Rogue creature tokens."

    freerunning("{1}{W}")

    spell {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.WHITE),
            creatureTypes = setOf("Human", "Rogue"), count = 3
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "Torgeir Fjereide"
        flavorText = "The thieves of Venice are dependable allies of the Assassins, ready at any moment to cause a ruckus."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5554433e-0dee-4960-a58c-c4a24e01a989.jpg?1783910987"
        ruling("2024-07-05", "Once an Assassin creature or commander you control deals combat damage to a player in a turn, you can cast spells for their freerunning costs for the rest of that turn. It doesn’t matter what happens to that Assassin or commander after that.")
    }
}
