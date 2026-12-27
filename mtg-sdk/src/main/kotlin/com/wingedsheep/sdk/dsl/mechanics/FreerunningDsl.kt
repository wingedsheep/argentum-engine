package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.references.Player

/** Freerunning (CR 702.173) checks the source and its controller at the time it dealt combat damage. */
fun CardBuilder.freerunning(mana: String) {
    selfAlternativeCost = SelfAlternativeCost(ManaCost.parse(mana), condition = freerunningEnabled)
}

/** A nonmana freerunning cost, paid instead of the printed mana cost. */
fun CardBuilder.freerunning(cost: AdditionalCost) {
    selfAlternativeCost = SelfAlternativeCost(ManaCost.ZERO, listOf(cost), condition = freerunningEnabled)
}

private val freerunningEnabled = Conditions.Any(
    Conditions.PlayerWasDealtCombatDamageThisTurnBy(
        GameObjectFilter.Any.withSubtype(Subtype.ASSASSIN).youControl(), player = Player.Each
    ),
    Conditions.PlayerWasDealtCombatDamageThisTurnBy(
        GameObjectFilter.Any.commander().youControl(), player = Player.Each
    ),
)
