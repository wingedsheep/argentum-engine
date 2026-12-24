package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.station
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InspiritFlagshipVessel = card("Inspirit, Flagship Vessel") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Artifact — Spacecraft"
    power = 5
    toughness = 5
    oracleText = "Station (Tap another creature you control: Put charge counters equal to its power on this " +
        "Spacecraft. Station only as a sorcery. It's an artifact creature at 8+.)\n" +
        "1+ | At the beginning of combat on your turn, put your choice of a +1/+1 counter or two charge " +
        "counters on up to one other target artifact.\n" +
        "8+ | Flying\n" +
        "Other artifacts you control have hexproof and indestructible."

    station()

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        triggerRestriction = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 1)
        val t = target(TargetFilter.Artifact.other(), optional = true)
        effect = Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.targetCount(), ComparisonOperator.GT, 0),
            Effects.ChooseAction(listOf(
                EffectChoice("Put a +1/+1 counter on it", Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)),
                EffectChoice("Put two charge counters on it", Effects.AddCounters(CounterType.CHARGE, 2, t))
            ))
        )
    }

    val online = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 8)

    staticAbility {
        ability = GrantCardType("CREATURE", GroupFilter.source())
        condition = online
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
        condition = online
    }

    val others = GroupFilter(GameObjectFilter.Artifact.youControl(), excludeSelf = true)

    staticAbility {
        ability = GrantKeyword(Keyword.HEXPROOF, others)
        condition = online
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, others)
        condition = online
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Titus Lunter"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46900ec7-eb18-45c4-8e90-a48b665cfdee.jpg?1783906067"
    }
}
