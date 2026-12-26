package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

/**
 * Insidious Dreams — Torment #66
 * {3}{B} · Instant
 *
 * As an additional cost to cast this spell, discard X cards.
 * Search your library for X cards, then shuffle and put those cards on top in any order.
 *
 * The search names only a quantity, so exactly X cards must be found, or the whole library if it has
 * fewer (CR 701.23d). They aren't revealed (CR 701.23e). With X = 0 it is still a search: the player
 * looks through the library (CR 701.23a), finds nothing, and shuffles.
 */
val InsidiousDreams = card("Insidious Dreams") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Search your library for X cards, then shuffle and put those cards on top in any order."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        effect = Effects.Pipeline(
            descriptionOverride = "Search your library for {0} cards, then shuffle and put those cards on top in any order",
            descriptionAmounts = listOf(DynamicAmounts.xValue()),
        ) {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            // An exact choice of zero cards asks nothing, so show the library on its own.
            ifThen(Conditions.CompareAmounts(DynamicAmounts.xValue(), ComparisonOperator.EQ, 0)) {
                chooseUpTo(
                    0,
                    from = library,
                    prompt = "Search your library for zero cards",
                    showAllCards = true,
                )
            }
            val found = chooseExactly(
                DynamicAmounts.xValue(),
                from = library,
                prompt = "Search your library for cards to put on top",
                selectedLabel = "Put on top of your library",
            )
            run(Effects.ShuffleLibrary())
            toLibraryTop(found)
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8a29622-23a6-42c7-8e56-690613572c94.jpg?1783945156"
    }
}
