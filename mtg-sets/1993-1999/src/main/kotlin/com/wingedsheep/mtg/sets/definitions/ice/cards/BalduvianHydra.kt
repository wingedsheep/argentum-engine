package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BalduvianHydra = card("Balduvian Hydra") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hydra"
    power = 0
    toughness = 1
    oracleText = "This creature enters with X +1/+0 counters on it.\n" +
        "Remove a +1/+0 counter from this creature: Prevent the next 1 damage that would be dealt to it " +
        "this turn.\n" +
        "{R}{R}{R}: Put a +1/+0 counter on this creature. Activate only during your upkeep."

    replacementEffect(EntersWithDynamicCounters(counterType = CounterType.PLUS_ONE_PLUS_ZERO, count = DynamicAmounts.xValue()))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ZERO)
        effect = Effects.PreventNextDamage(1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{R}{R}{R}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ZERO, 1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.DuringStep(Step.UPKEEP), ActivationRestriction.OnlyDuringYourTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "173"
        artist = "Melissa A. Benson"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3a3b37f-daa6-4502-bb12-c72afe3df035.jpg?1783947493"
    }
}
