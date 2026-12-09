package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Springjack Shepherd
 * {3}{W}
 * Creature — Kithkin Wizard
 * 1/2
 *
 * Chroma — When this creature enters, create a 0/1 white Goat creature token for each white mana
 * symbol in the mana costs of permanents you control.
 *
 * The count is taken on resolution, so the Shepherd's own {W} counts while it is still on the
 * battlefield. The Goat's art comes from the token-art registry, not a baked `imageUri`.
 */
val SpringjackShepherd = card("Springjack Shepherd") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Wizard"
    power = 1
    toughness = 2
    oracleText = "Chroma — When this creature enters, create a 0/1 white Goat creature token for each " +
        "white mana symbol in the mana costs of permanents you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = DynamicAmounts.battlefield(Player.You).sumManaSymbols(Color.WHITE),
            power = 0,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Goat")
        )
        description = "Create a 0/1 white Goat creature token for each white mana symbol in the mana " +
            "costs of permanents you control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Thomas Denmark"
        flavorText = "\"Better for a doun to lose its cenn than its springjacks.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e25991e3-4b83-4521-ab2b-c11b1fa9d0bd.jpg?1783942693"

        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
        ruling("2008-08-01", "The effect counts the mana symbols in this cards mana cost as well.")
    }
}
