package com.wingedsheep.mtg.sets.definitions.scg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.core.Step

/**
 * Force Bubble
 * {2}{W}{W}
 * Enchantment
 * If damage would be dealt to you, put that many depletion counters on this enchantment instead.
 * When there are four or more depletion counters on this enchantment, sacrifice it.
 * At the beginning of each end step, remove all depletion counters from this enchantment.
 *
 * The first ability is an "instead" replacement ([ReplaceDamageWith]), not prevention, so it takes
 * damage that can't be prevented too. The second is a state trigger (CR 603.8): six damage at once
 * becomes six counters, and then it triggers (ruling) — it uses the stack, so the Bubble keeps
 * replacing damage until it resolves.
 */
val ForceBubble = card("Force Bubble") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If damage would be dealt to you, put that many depletion counters on this enchantment instead.\nWhen there are four or more depletion counters on this enchantment, sacrifice it.\nAt the beginning of each end step, remove all depletion counters from this enchantment."

    replacementEffect(
        ReplaceDamageWith(
            Effects.AddDynamicCounters(CounterType.DEPLETION, DynamicAmounts.wouldBeDamage(), EffectTarget.Self),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
        )
    )

    stateTriggeredAbility {
        condition = Conditions.SourceCounterCountAtLeast(CounterType.DEPLETION, 4)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When there are four or more depletion counters on this enchantment, sacrifice it."
    }

    // At the beginning of each end step, remove all depletion counters
    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.RemoveCounters(CounterType.DEPLETION, Int.MAX_VALUE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/742ac116-86ed-4ce6-9805-76f47a41c4c4.jpg?1562530652"
        ruling("2004-10-04", "If you control more than one, each time you take damage you can decide which one replaces the damage, and that one replaces all of the damage.")
        ruling("2004-10-04", "If you take 6 damage at once, it will replace all 6 damage and put 6 counters on it. Then the second ability will trigger.")
        ruling("2004-10-04", "The effect does not prevent damage, it replaces it so the damage is neither dealt or prevented.")
    }
}
