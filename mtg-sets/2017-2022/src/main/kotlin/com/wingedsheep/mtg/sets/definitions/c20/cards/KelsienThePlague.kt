package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KelsienThePlague = card("Kelsien, the Plague") {
    manaCost = "{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Human Assassin"
    power = 2
    toughness = 2
    oracleText = "Vigilance, haste\n" +
        "Kelsien gets +1/+1 for each experience counter you have.\n" +
        "{T}: Kelsien deals 1 damage to target creature you don't control. When that creature dies this " +
        "turn, you get an experience counter."

    keywords(Keyword.VIGILANCE, Keyword.HASTE)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE),
            toughnessBonus = DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE),
        )
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.youDontControl())
        effect = Effects.DealDamage(1, t) then Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dies(),
            watchedTarget = t,
            fireOnce = true,
            expiry = DelayedTriggerExpiry.EndOfTurn,
            effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "11"
        artist = "Chris Rallis"
        flavorText = "\"Aim for an eye. Better they never see you.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/039d25d4-ce26-4ecf-bbf5-42187cf0230a.jpg?1783931231"
        ruling("2020-04-17", "If the target of Kelsien's last ability dies before the ability resolves, you won't get an experience counter.")
        ruling("2020-04-17", "Each time Kelsien's last ability resolves, it creates a separate delayed triggered ability. If you untap Kelsien and activate its last ability multiple times in one turn, they'll each trigger when the appropriate creature or creatures die. ")
        ruling("2020-04-17", "If Kelsien leaves the battlefield, you keep any experience counters you've received.")
    }
}
