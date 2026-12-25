package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KylerSigardianEmissary = card("Kyler, Sigardian Emissary") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "Whenever another Human you control enters, put a +1/+1 counter on Kyler.\n" +
        "Other Humans you control get +1/+1 for each counter on Kyler."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.withSubtype("Human").youControl()).enters()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype("Human").youControl(), excludeSelf = true),
            powerBonus = DynamicAmounts.countersOnSelf(null),
            toughnessBonus = DynamicAmounts.countersOnSelf(null)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Dmitry Burmak"
        flavorText = "\"Even when the angels succumbed to madness, Sigarda stood strong. She is hope.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62a78aae-598e-4f2b-a7bc-c3afc1d0d191.jpg?1783925382"
        ruling("2021-09-24", "If Kyler enters the battlefield at the same time as other Humans you control, Kyler's first ability will trigger once for each of those Humans.")
        ruling("2021-09-24", "Kyler's second ability counts all counters, not just +1/+1 counters.")
    }
}
