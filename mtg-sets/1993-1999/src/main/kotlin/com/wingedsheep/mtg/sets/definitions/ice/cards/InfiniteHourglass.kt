package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InfiniteHourglass = card("Infinite Hourglass") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, put a time counter on this artifact.\n" +
        "All creatures get +1/+0 for each time counter on this artifact.\n" +
        "{3}: Remove a time counter from this artifact. Any player may activate this ability but only " +
        "during any upkeep step."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.AllCreatures,
            powerBonus = DynamicAmounts.countersOnSelf(CounterType.TIME),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.RemoveCounters(CounterType.TIME, 1, EffectTarget.Self)
        restrictions = listOf(
            ActivationRestriction.AnyPlayerMay,
            ActivationRestriction.DuringStep(Step.UPKEEP)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "323"
        artist = "Harold McNeill"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9a42152-32c0-47ff-aaac-8deaf01873ca.jpg?1783947459"
    }
}
