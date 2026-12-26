package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DelayingShield = card("Delaying Shield") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If damage would be dealt to you, put that many delay counters on this enchantment instead.\n" +
        "At the beginning of your upkeep, remove all delay counters from this enchantment. For each delay " +
        "counter removed this way, you lose 1 life unless you pay {1}{W}."

    replacementEffect(
        ReplaceDamageWith(
            replacementEffect = Effects.AddDynamicCounters(
                CounterType.DELAY, DynamicAmounts.wouldBeDamage(), EffectTarget.Self
            ),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
        )
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val delays = DynamicAmounts.countersOnSelf(CounterType.DELAY)
        effect = Effects.StoreNumber("before", delays) then
            Effects.RemoveAllCountersOfType(CounterType.DELAY, EffectTarget.Self) then
            Effects.Repeat(
                DynamicAmounts.storedNumber("before") - delays,
                Effects.PayOrSuffer(
                    cost = Costs.pay.Mana("{1}{W}"),
                    suffer = Effects.LoseLife(1, EffectTarget.Controller)
                )
            )
        description = "Remove all delay counters. For each one removed, lose 1 life unless you pay {1}{W}."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14e8195a-d0e4-4b11-b413-765ed1cae834.jpg?1783945280"
        ruling("2004-10-04", "Note that the damage is replaced and is not “prevented”. This means it can replace damage that “can’t be prevented”.")
    }
}
