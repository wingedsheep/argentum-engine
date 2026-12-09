package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sanity Grinding
 * {U}{U}{U}
 * Sorcery
 * Chroma — Reveal the top ten cards of your library. For each blue mana symbol in the mana costs
 * of the revealed cards, target opponent mills a card. Then put the cards you revealed this way on
 * the bottom of your library in any order.
 *
 * The revealed pile's chroma (`manaSymbolsIn(revealed, BLUE)`) is the mill count; with fewer than
 * ten cards in library every card is revealed, and putting them all on the bottom in an order you
 * choose reorders your whole library, as the ruling says.
 */
val SanityGrinding = card("Sanity Grinding") {
    manaCost = "{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Chroma — Reveal the top ten cards of your library. For each blue mana symbol in " +
        "the mana costs of the revealed cards, target opponent mills a card. Then put the cards you " +
        "revealed this way on the bottom of your library in any order."

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val revealed = gather(
                CardSource.TopOfLibrary(10, Player.You),
                name = "revealed",
            )
            reveal(revealed)
            mill(DynamicAmounts.manaSymbolsIn(revealed, Color.BLUE), Player.TargetOpponent)
            toLibraryBottom(revealed)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d3e377f-6bb7-4fa1-b58b-7e2af06ca4b7.jpg?1783942689"

        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
        ruling("2008-08-01", "If there are fewer than ten cards in your library, reveal them all. For each blue mana symbol in those cards' mana costs, the targeted opponent puts the top card of their library into their graveyard. Then you reorder your entire library as you choose.")
    }
}
