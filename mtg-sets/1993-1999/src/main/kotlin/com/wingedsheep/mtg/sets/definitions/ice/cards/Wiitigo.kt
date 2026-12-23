package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Wiitigo = card("Wiitigo") {
    manaCost = "{3}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Yeti"
    power = 0
    toughness = 0
    oracleText = "This creature enters with six +1/+1 counters on it.\n" +
        "At the beginning of your upkeep, put a +1/+1 counter on this creature if it has blocked or been " +
        "blocked since your last upkeep. Otherwise, remove a +1/+1 counter from it."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 6, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            condition = Conditions.SourceMatches(
                GameObjectFilter.Any.withStatePredicate(StatePredicate.BlockedOrWasBlockedSinceLastUpkeep)
            ),
            then = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            otherwise = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "276"
        artist = "Melissa A. Benson"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ee86bf2-6c54-4c6e-8394-eb39f98d5a85.jpg?1783947469"
        ruling("2004-10-04", "Any +1/+1 counter from any source can be used with his ability.")
    }
}
