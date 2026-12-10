package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Chainbreaker
 * {2}
 * Artifact Creature — Scarecrow
 * 3 / 3
 *
 * This creature enters with two -1/-1 counters on it.
 * {3}, {T}: Remove a -1/-1 counter from target creature.
 *
 * - The -1/-1 counters are an [EntersWithCounters] replacement (`selfOnly = true`), as on Leech
 *   Bonder, so it is a 1/1 on the battlefield.
 * - The removal is Woeleecher's targeted [Effects.RemoveCounters]; a target with no -1/-1 counter
 *   is a legal no-op. It may target Chainbreaker itself.
 */
val Chainbreaker = card("Chainbreaker") {
    manaCost = "{2}"
    typeLine = "Artifact Creature — Scarecrow"
    power = 3
    toughness = 3
    oracleText = "This creature enters with two -1/-1 counters on it.\n" +
        "{3}, {T}: Remove a -1/-1 counter from target creature."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 2,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, creature)
        description = "{3}, {T}: Remove a -1/-1 counter from target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "249"
        artist = "Jeff Miracola"
        flavorText = "Scarecrows deemed too malevolent to roam free are shackled to boulders or dolmen stones. Their animosity usually outlives the chains."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/094b023e-d5a3-4a57-adf0-898f3dcc8de2.jpg?1783942713"
    }
}
