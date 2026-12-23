package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Truth or Tale
 * {1}{U}
 * Instant
 * Reveal the top five cards of your library and separate them into two piles. An opponent chooses
 * one of those piles. Put a card from the chosen pile into your hand, then put all other cards
 * revealed this way on the bottom of your library in any order.
 */
val TruthOrTale = card("Truth or Tale") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Reveal the top five cards of your library and separate them into two piles. An opponent chooses one of those piles. Put a card from the chosen pile into your hand, then put all other cards revealed this way on the bottom of your library in any order."

    spell {
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(5), revealed = true)
            val (pileA, pileB) = chooseAnyNumberSplit(
                from = revealed,
                chooser = Chooser.Controller,
                selectedLabel = "Pile 1",
                remainderLabel = "Pile 2",
                prompt = "Separate the revealed cards into two piles. The cards you select form Pile 1; the rest form Pile 2.",
                alwaysPrompt = true
            )
            val piles = choosePile(
                pileA,
                pileB,
                chooser = Chooser.Opponent,
                prompt = "Choose a pile. Your opponent puts one card from it into their hand; all the other cards go to the bottom of their library."
            )
            val kept = chooseExactly(
                1,
                from = piles.chosen,
                prompt = "Choose a card from the chosen pile to put into your hand",
                selectedLabel = "Put in hand",
                remainderLabel = "Put on bottom"
            )
            toHand(kept)
            // The rest of both piles, ordered together.
            toLibraryBottom(exclude(revealed, kept))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Michael Phillippi"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b3e301a-02a5-4d92-9cdd-5ab877bf8ed3.jpg?1783943238"
        ruling("2006-09-25", "Here’s how this works: Step 1: You reveal the top five cards of your library. Step 2: You separate those cards into two piles. (A pile can have zero cards.) Step 3: An opponent of your choice chooses one of those piles. Step 4: You choose one of the cards in the chosen pile. Step 5: You put the chosen card in your hand. Step 6: You put all other revealed cards (from both piles) on the bottom of your library in any order.")
    }
}
