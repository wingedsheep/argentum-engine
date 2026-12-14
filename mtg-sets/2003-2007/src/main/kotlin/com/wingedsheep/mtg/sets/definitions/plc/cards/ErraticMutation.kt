package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Erratic Mutation
 * {2}{U}
 * Instant
 * Choose target creature. Reveal cards from the top of your library until you reveal a nonland card.
 * That creature gets +X/-X until end of turn, where X is that card's mana value. Put all cards
 * revealed this way on the bottom of your library in any order.
 *
 * If the library holds only lands, every card is revealed, X is 0, and the whole library is reordered.
 */
val ErraticMutation = card("Erratic Mutation") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose target creature. Reveal cards from the top of your library until you reveal a " +
        "nonland card. That creature gets +X/-X until end of turn, where X is that card's mana value. " +
        "Put all cards revealed this way on the bottom of your library in any order."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val (nonland, revealed) = gatherUntilMatch(GameObjectFilter.Nonland)
            reveal(revealed)
            val x = DynamicAmounts.manaValueOf(nonland)
            run(Effects.ModifyStats(x, -x, creature))
            toLibraryBottom(revealed)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d06d3fb1-abfa-4724-a4e7-f65de88521f8.jpg?1783943162"
        ruling(
            "2021-03-19",
            "If a card in a player's library has {X} in its mana cost, X is considered to be 0."
        )
        ruling(
            "2021-03-19",
            "You reveal cards and the creature gets +X/-X all while Erratic Mutation is resolving. Nothing can " +
                "happen in between, and no player can take actions."
        )
    }
}
