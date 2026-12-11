package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Floodchaser
 * {5}{U}
 * Creature — Elemental
 * 0/0
 * This creature enters with six +1/+1 counters on it.
 * This creature can't attack unless defending player controls an Island.
 * {U}, Remove a +1/+1 counter from this creature: Target land becomes an Island until end of turn.
 *
 * "Becomes an Island" *replaces* the land's subtypes (CR 305.7), hence [Effects.SetLandType] —
 * the same shape as Streambed Aquitects. Turning a defender's land into an Island is what lets
 * Floodchaser attack at all.
 */
val Floodchaser = card("Floodchaser") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 0
    oracleText = "This creature enters with six +1/+1 counters on it.\n" +
        "This creature can't attack unless defending player controls an Island.\n" +
        "{U}, Remove a +1/+1 counter from this creature: Target land becomes an Island until end of turn."

    replacementEffect(EntersWithCounters(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        count = 6,
        selfOnly = true
    ))

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island"))
    }

    activatedAbility {
        val land = target(TargetFilter.Land)
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 1))
        effect = Effects.SetLandType(
            landType = "Island",
            target = land,
            duration = Duration.EndOfTurn
        )
        description = "{U}, Remove a +1/+1 counter from this creature: Target land becomes an Island until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34"
        artist = "Eric Fortune"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71265bb0-bf51-4d9d-b94c-c90adf65c55b.jpg?1783942799"
    }
}
