package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.effects.AddDynamicManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.AddOneManaOfEachColorAmongEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.ManaColorSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/** Change only colored output, preserving the count, spending restrictions and other effects. */
internal fun Effect.replaceColoredMana(color: Color): Effect = when (this) {
    is AddManaEffect -> copy(color = color)
    // A choice land can have no legal colors at all, or an amount based on the
    // original color. Only the output is replaced after resolving those choices.
    is AddManaOfChoiceEffect -> copy(outputColor = color)
    is AddDynamicManaEffect -> AddManaEffect(color, amountSource, restriction, expiry)
    is AddOneManaOfEachColorAmongEffect -> when (colorSource) {
        // As much mana as there were colors, all of it the one color (Tarnation Vista).
        ManaColorSource.MatchingPermanents -> AddManaEffect(
            color, DynamicAmount.AggregateBattlefield(Player.Each, filter, Aggregation.DISTINCT_COLORS), restriction
        )
        // Only a crafted artifact creature makes mana this way, never a land.
        ManaColorSource.CraftedMaterials -> this
    }
    is CompositeEffect -> copy(effects = effects.map { it.replaceColoredMana(color) })
    is GatedEffect -> copy(then = then.replaceColoredMana(color), otherwise = otherwise?.replaceColoredMana(color))
    else -> this
}
