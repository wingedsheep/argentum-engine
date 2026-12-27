package com.wingedsheep.mtg.sets.definitions.moc

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

/** The votes still happen outside Planechase, where neither result changes the game. */
internal fun willOfThePlaneswalkers() = Effects.Pipeline {
    val (walk, chaos) = vote("Planeswalk", "Chaos")
    run(Effects.If(
        Conditions.CompareAmounts(walk.amount, ComparisonOperator.GT, chaos.amount),
        VariantEffects.planeswalk(),
        VariantEffects.chaos()
    ))
}
