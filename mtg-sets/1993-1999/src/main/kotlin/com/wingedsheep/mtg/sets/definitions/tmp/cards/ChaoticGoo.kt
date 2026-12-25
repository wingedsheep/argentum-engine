package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChaoticGoo = card("Chaotic Goo") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ooze"
    power = 0
    toughness = 0
    oracleText = "This creature enters with three +1/+1 counters on it.\n" +
        "At the beginning of your upkeep, you may flip a coin. If you win the flip, put a +1/+1 counter on " +
        "this creature. If you lose the flip, remove a +1/+1 counter from this creature."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.FlipCoin(
                wonEffect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
                lostEffect = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "168"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e9881a4-3078-4fe0-be09-54ddad1d18a0.jpg?1783946631"
    }
}
