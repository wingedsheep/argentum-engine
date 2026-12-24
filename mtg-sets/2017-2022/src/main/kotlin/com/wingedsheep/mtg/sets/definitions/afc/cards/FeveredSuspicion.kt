package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val FeveredSuspicion = card("Fevered Suspicion") {
    manaCost = "{6}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Each opponent exiles cards from the top of their library until they exile a nonland card. You may " +
        "cast any number of spells from among those nonland cards without paying their mana costs.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your " +
        "next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        effect = Effects.Pipeline {
            val spells = collectFrom(Player.EachOpponent) {
                val (nonland, revealed) = gatherUntilMatch(GameObjectFilter.Nonland)
                exile(revealed)
                nonland
            }
            castSpellsForFree(spells)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Rudy Siswanto"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82c35cce-5b13-4870-8710-1b05af2c5c40.jpg?1783926240"
        ruling("2021-07-23", "Cards you don't cast this way, including any exiled land cards, will remain in exile indefinitely.")
        ruling("2021-07-23", "You cast the cards exiled with Fevered Suspicion as it is resolving. If you choose not to cast them, you cannot cast them later.")
        ruling("2021-07-23", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2021-07-23", "You may cast the exiled cards in any order, not just the order they were exiled.")
        ruling("2021-07-23", "If you cast a spell “without paying its mana cost,” you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the spell.")
    }
}
