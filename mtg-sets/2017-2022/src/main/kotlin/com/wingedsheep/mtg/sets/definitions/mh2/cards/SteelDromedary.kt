package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SteelDromedary = card("Steel Dromedary") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Camel"
    power = 2
    toughness = 2
    oracleText = "This creature enters tapped with two +1/+1 counters on it.\n" +
        "This creature doesn't untap during your untap step if it has a +1/+1 counter on it.\n" +
        "At the beginning of combat on your turn, you may move a +1/+1 counter from this creature onto target creature."

    replacementEffect(EntersTapped())
    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, selfOnly = true))

    staticAbility {
        condition = Conditions.SourceCounterCountAtLeast(CounterType.PLUS_ONE_PLUS_ONE, 1)
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.Creature)
        effect = Effects.May(Effects.MoveCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.fixed(1), EffectTarget.Self, t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "237"
        artist = "Joe Slucher"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8dcff03-0ef9-4485-80db-5447e9ca4ef9.jpg?1783926800"
    }
}
