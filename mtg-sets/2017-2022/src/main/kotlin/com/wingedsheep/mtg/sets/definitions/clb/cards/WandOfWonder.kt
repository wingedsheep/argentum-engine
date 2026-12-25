package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val WandOfWonder = card("Wand of Wonder") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Roll a d20. Each opponent exiles cards from the top of their library until they exile " +
        "an instant or sorcery card, then shuffles the rest into their library. You may cast up to X " +
        "instant and/or sorcery spells from among cards exiled this way without paying their mana costs.\n" +
        "1—9 | X is one.\n" +
        "10—19 | X is two.\n" +
        "20 | X is three."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.Pipeline {
            val die = rollDiceResult(sides = 20)
            val exiled = collectFrom(Player.EachOpponent) {
                val (hits, cards) = gatherUntilMatch(GameObjectFilter.Instant or GameObjectFilter.Sorcery)
                move(cards, CardDestination.ToZone(Zone.EXILE))
                toLibraryBottom(exclude(cards, hits))
                run(Effects.ShuffleLibrary())
                hits
            }
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9))) { castSpellsForFree(exiled, maxCasts = 1) }
            ifThen(Conditions.All(Conditions.CompareAmounts(die.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(10)), Conditions.CompareAmounts(die.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)))) { castSpellsForFree(exiled, maxCasts = 2) }
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(20))) { castSpellsForFree(exiled, maxCasts = 3) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Xavier Ribeiro"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df67ec01-9d4c-4ae1-9c8a-f94d649c81bc.jpg?1783922726"
    }
}
