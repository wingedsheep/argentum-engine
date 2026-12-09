package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Primalcrux
 * {G}{G}{G}{G}{G}{G}
 * Creature — Elemental
 * Power/toughness: star / star
 *
 * Trample
 * Chroma — This creature's power and toughness are each equal to the number of green mana symbols
 * in the mana costs of permanents you control.
 *
 * A characteristic-defining ability: chroma over the permanents you control (projected control,
 * face-down permanents count 0). On the battlefield it counts its own six pips.
 */
val Primalcrux = card("Primalcrux") {
    manaCost = "{G}{G}{G}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    keywords(Keyword.TRAMPLE)
    dynamicStats(
        DynamicAmounts.battlefield(Player.You).sumManaSymbols(Color.GREEN),
    )
    oracleText = "Trample\n" +
        "Chroma — This creature's power and toughness are each equal to the number of green mana " +
        "symbols in the mana costs of permanents you control."

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Wayne Reynolds"
        flavorText = "When nature is backed into a corner, just like its children, it lashes out."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f805f7b-bb7e-436b-abd3-20a35e7ef71e.jpg?1783942679"

        ruling("2008-08-01", "This will count the number of symbols in its mana cost while it's on the battlefield. The ability functions while it's in other zones, but since it isn't a permanent while in those zones it won't count itself.")
        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
    }
}
