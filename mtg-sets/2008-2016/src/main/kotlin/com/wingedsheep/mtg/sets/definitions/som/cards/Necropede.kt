package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Necropede — Scars of Mirrodin #185
 * {2} · Artifact Creature — Phyrexian Insect · 1 / 1
 *
 * Infect
 * When this creature dies, you may put a -1/-1 counter on target creature.
 */
val Necropede = card("Necropede") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Insect"
    power = 1
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "When this creature dies, you may put a -1/-1 counter on target creature."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.dies()
        optional = true
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "185"
        artist = "Nic Klein"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d2e522b-e6f8-4fae-8c08-ce2bb8bed04f.jpg?1783941701"
    }
}
