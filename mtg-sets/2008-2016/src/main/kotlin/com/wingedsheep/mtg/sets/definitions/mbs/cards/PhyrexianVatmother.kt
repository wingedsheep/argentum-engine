package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phyrexian Vatmother — Mirrodin Besieged #52
 * {2}{B}{B} · Creature — Phyrexian Horror · 4/5
 *
 * Infect
 * At the beginning of your upkeep, you get a poison counter.
 */
val PhyrexianVatmother = card("Phyrexian Vatmother") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Horror"
    power = 4
    toughness = 5
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "At the beginning of your upkeep, you get a poison counter."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.POISON, 1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Stephan Martiniere"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0024556-0317-4c28-83c3-0a6020d72a2b.jpg?1783941382"
    }
}
