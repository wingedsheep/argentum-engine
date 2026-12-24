package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.station
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UthrosResearchCraft = card("Uthros Research Craft") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact — Spacecraft"
    power = 0
    toughness = 8
    oracleText = "Station (Tap another creature you control: Put charge counters equal to its power on this " +
        "Spacecraft. Station only as a sorcery. It's an artifact creature at 12+.)\n" +
        "3+ | Whenever you cast an artifact spell, draw a card. Put a charge counter on this Spacecraft.\n" +
        "12+ | Flying\n" +
        "This Spacecraft gets +1/+0 for each artifact you control."

    station()

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        triggerRestriction = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 3)
        effect = Effects.DrawCards(1) then Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    val online = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 12)

    staticAbility {
        ability = GrantCardType("CREATURE", GroupFilter.source())
        condition = online
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
        condition = online
    }

    staticAbility {
        ability = GrantDynamicStats(
            GroupFilter.source(),
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
            DynamicAmounts.fixed(0)
        )
        condition = online
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ade097b-349f-4876-bdc8-7bcd051e9952.jpg?1783906066"
        ruling("2025-07-25", "The triggered ability granted by Uthros Research Craft’s second ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack without resolving.")
    }
}
