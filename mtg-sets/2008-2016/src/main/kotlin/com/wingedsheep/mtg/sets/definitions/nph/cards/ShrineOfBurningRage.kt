package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shrine of Burning Rage
 * {2}
 * Artifact
 * At the beginning of your upkeep and whenever you cast a red spell, put a charge counter on this
 * artifact.
 * {3}, {T}, Sacrifice this artifact: It deals damage equal to the number of charge counters on it
 * to any target.
 */
val ShrineOfBurningRage = card("Shrine of Burning Rage") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep and whenever you cast a red spell, put a charge counter on this artifact.\n" +
        "{3}, {T}, Sacrifice this artifact: It deals damage equal to the number of charge counters on it to any target."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.SacrificeSelf)
        val anyTarget = target(Targets.Any)
        // The sacrifice cost moves the Shrine first; the self counter count reads its last-known
        // counters (CR 608.2h).
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.CHARGE), anyTarget)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1a8afef-fa50-4aeb-94de-a4d90b1e5631.jpg?1783941292"
    }
}
