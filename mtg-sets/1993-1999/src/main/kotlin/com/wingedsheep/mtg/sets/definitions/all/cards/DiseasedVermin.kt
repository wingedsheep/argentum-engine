package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val DiseasedVermin = card("Diseased Vermin") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, put an infection counter on it.\n" +
        "At the beginning of your upkeep, this creature deals X damage to target opponent previously dealt " +
        "damage by it, where X is the number of infection counters on it."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.INFECTION, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val opponent = target(
            TargetOpponent(
                restriction = Conditions.candidateWasDealtDamageBySource(),
                descriptionOverride = "target opponent previously dealt damage by this creature"
            )
        )
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.INFECTION), opponent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39703080-524d-4aa1-8c58-d512c41ae5d4.jpg?1783947188"
    }
}
