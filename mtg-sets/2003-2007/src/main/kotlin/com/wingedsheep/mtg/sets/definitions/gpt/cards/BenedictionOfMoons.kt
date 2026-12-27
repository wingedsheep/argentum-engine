package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val BenedictionOfMoons = card("Benediction of Moons") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "You gain 1 life for each player.\n" +
        "Haunt (When this spell card is put into a graveyard after resolving, exile it haunting target creature.)\n" +
        "When the creature this card haunts dies, you gain 1 life for each player."

    haunt {
        effect = Effects.GainLife(DynamicAmounts.playerCount(Player.Each))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8ea99d1-9e88-4b14-b0b3-39bcd8191eab.jpg"
        ruling("2006-02-01", "\"For each player\" means for each player currently in the game, which is normally two. A Two-Headed Giant game has four players. In a Free-for-All multiplayer game, players who have been eliminated or who are outside your range of influence don't count toward the total.")
    }
}
