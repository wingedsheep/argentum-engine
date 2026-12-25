package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MintharaMercilessSoul = card("Minthara, Merciless Soul") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Elf Cleric"
    power = 2
    toughness = 2
    oracleText = "Minthara has ward {X}, where X is the number of experience counters you have.\n" +
        "At the beginning of your end step, if a permanent you controlled left the battlefield this turn, " +
        "you get an experience counter.\n" +
        "Creatures you control get +1/+0 for each experience counter you have."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget(byOpponent = true)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE), targetSource = CounterTargetSource.TargetingSource)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouHadPermanentLeaveBattlefieldThisTurn
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.AllCreaturesYouControl, DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE), DynamicAmounts.fixed(0))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "286"
        artist = "Evyn Fong"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c9e944b-98fa-4aea-825d-b8b8a9d7ed47.jpg?1783922689"
    }
}
