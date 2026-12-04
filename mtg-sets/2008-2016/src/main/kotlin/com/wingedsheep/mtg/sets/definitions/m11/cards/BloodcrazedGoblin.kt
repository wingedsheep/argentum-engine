package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Bloodcrazed Goblin — Magic 2011 #125
 * {R} · Creature — Goblin Berserker · 2/2
 *
 * This creature can't attack unless an opponent has been dealt damage this turn.
 *
 * "An opponent has been dealt damage" is any damage, from any source, to any of the controller's
 * opponents this turn — the per-turn damage tracker summed over [Player.EachOpponent] (the same
 * reading as War Elemental). The sum is at least 1 exactly when some opponent was dealt damage,
 * and damage dealt to the controller themselves never counts.
 */
val BloodcrazedGoblin = card("Bloodcrazed Goblin") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Berserker"
    power = 2
    toughness = 2
    oracleText = "This creature can't attack unless an opponent has been dealt damage this turn."

    staticAbility {
        ability = CantAttackUnless(
            Conditions.CompareAmounts(
                DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent),
                ComparisonOperator.GTE,
                1,
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Steve Prescott"
        flavorText = "\"A single drop of blood draws their attention, then they strip your bones clean before you have time to die.\"\n—Jamias, hermit of Telfer Peak"
        ruling("2010-08-15", "For Bloodcrazed Goblin to be able to attack, an opponent must have been dealt damage that turn before the declare attackers step begins. The damage must have been noncombat damage of some sort, or it was combat damage and an additional combat phase has been created.")
        ruling("2010-08-15", "It doesn't matter how an opponent was dealt damage, or even who controlled the source of the damage.")
        ruling("2010-08-15", "If damage would have been dealt to an opponent but it was all prevented, redirected, or otherwise replaced, Bloodcrazed Goblin won't be able to attack.")
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4ec6fc4-efbf-4071-860e-ba244e27e2d3.jpg?1783941809"
    }
}
