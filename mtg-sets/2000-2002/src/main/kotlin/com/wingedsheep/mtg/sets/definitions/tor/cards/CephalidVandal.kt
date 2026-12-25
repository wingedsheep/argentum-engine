package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cephalid Vandal — Torment #31
 * {1}{U} · Creature — Octopus Rogue · 1/1
 *
 * At the beginning of your upkeep, put a shred counter on this creature. Then mill a card for each
 * shred counter on this creature.
 *
 * The count is read after the new counter lands (CR 608.2c). If this creature has left the
 * battlefield, the mill uses the counters it last had (CR 608.2h).
 */
val CephalidVandal = card("Cephalid Vandal") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Octopus Rogue"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, put a shred counter on this creature. " +
        "Then mill a card for each shred counter on this creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.SHRED, 1, EffectTarget.Self) then
            Patterns.Library.mill(DynamicAmounts.countersOnSelf(CounterType.SHRED))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2500976f-a329-4a51-bcc1-cafe39bc3ccf.jpg?1783945165"
    }
}
