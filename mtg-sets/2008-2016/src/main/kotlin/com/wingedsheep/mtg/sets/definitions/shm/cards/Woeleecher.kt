package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Woeleecher
 * {5}{W}
 * Creature — Elemental
 * 3/5
 *
 * {W}, {T}: Remove a -1/-1 counter from target creature. If you do, you gain 2 life.
 *
 * - The target is any creature — it needn't carry a -1/-1 counter to be targeted, so the filter is
 *   plain [TargetFilter.Creature].
 * - "If you do" hangs the life gain off [Effects.IfYouDo] with [SuccessCriterion.CountersRemoved]
 *   (the Exemplar of Strength shape): targeting a creature with no -1/-1 counter removes nothing and
 *   gains no life. An illegal target fizzles the whole ability.
 */
val Woeleecher = card("Woeleecher") {
    manaCost = "{5}{W}"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 5
    oracleText = "{W}, {T}: Remove a -1/-1 counter from target creature. If you do, you gain 2 life."

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        effect = Effects.IfYouDo(
            action = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, creature),
            then = Effects.GainLife(2),
            successCriterion = SuccessCriterion.CountersRemoved,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Izzy"
        flavorText = "One head senses the curse. The second loosens it from the soul. The third drinks it as an invigorating mist."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d05c7868-e589-478e-af0c-512d0fe4f253.jpg?1783942764"
    }
}
