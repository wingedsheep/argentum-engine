package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Phosphorescent Feast
 * {2}{G}{G}{G}
 * Sorcery
 * Chroma — Reveal any number of cards in your hand. You gain 2 life for each green mana symbol in
 * those cards' mana costs.
 *
 * Any card may be revealed, not only green ones — a card with no green pips just adds nothing.
 * The revealed pile's chroma is `manaSymbolsIn(revealed, GREEN)` (hybrid pips count, per the
 * ruling); the cards stay in hand.
 */
val PhosphorescentFeast = card("Phosphorescent Feast") {
    manaCost = "{2}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Chroma — Reveal any number of cards in your hand. You gain 2 life for each green " +
        "mana symbol in those cards' mana costs."

    spell {
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val revealed = chooseAnyNumber(
                from = hand,
                prompt = "Reveal any number of cards in your hand",
                name = "revealed",
            )
            reveal(revealed)
            run(Effects.GainLife(DynamicAmounts.manaSymbolsIn(revealed, Color.GREEN) * 2))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Ron Spencer"
        flavorText = "The boggarts gorged themselves until their bellies glowed."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8316eb28-9e58-4194-a0c6-cad32bddc391.jpg?1783942679"

        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
    }
}
