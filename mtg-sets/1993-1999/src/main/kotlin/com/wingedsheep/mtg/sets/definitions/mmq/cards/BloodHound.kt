package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BloodHound = card("Blood Hound") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dog"
    power = 1
    toughness = 1
    oracleText = "Whenever you're dealt damage, you may put that many +1/+1 counters on this creature.\n" +
        "At the beginning of your end step, remove all +1/+1 counters from this creature."

    triggeredAbility {
        trigger = Triggers.you.isDealtDamage()
        effect = Effects.May(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(), EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.RemoveAllCountersOfType(CounterType.PLUS_ONE_PLUS_ONE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "176"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/baa1e796-809c-49af-a84e-ec088f7f48f8.jpg?1783945942"
    }
}
