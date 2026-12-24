package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RocHatchling = card("Roc Hatchling") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Bird"
    power = 0
    toughness = 1
    oracleText = "This creature enters with four shell counters on it.\n" +
        "At the beginning of your upkeep, remove a shell counter from this creature.\n" +
        "As long as this creature has no shell counters on it, it gets +3/+2 and has flying."

    replacementEffect(EntersWithCounters(counterType = CounterType.SHELL, count = 4, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.RemoveCounters(CounterType.SHELL, 1, EffectTarget.Self)
        description = "At the beginning of your upkeep, remove a shell counter from this creature."
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            condition = Conditions.SourceMatches(GameObjectFilter.Any.withoutCounter(CounterType.SHELL)),
            ability = CompositeStaticAbility(listOf(
                ModifyStats(3, 2, GroupFilter.source()),
                GrantKeyword(Keyword.FLYING, GroupFilter.source())
            ))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "113"
        artist = "Una Fricker"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25857884-6bb7-4a8e-a08b-fa610af8a5c3.jpg?1783946723"
    }
}
