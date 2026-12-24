package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrescendoOfWar = card("Crescendo of War") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each upkeep, put a strife counter on this enchantment.\n" +
        "Attacking creatures get +1/+0 for each strife counter on this enchantment.\n" +
        "Blocking creatures you control get +1/+0 for each strife counter on this enchantment."

    val strife = CounterType.STRIFE
    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(strife, 1, EffectTarget.Self)
    }
    val bonus = DynamicAmounts.countersOnSelf(strife)
    staticAbility {
        ability = GrantDynamicStats(GroupFilter.AttackingCreatures, bonus, DynamicAmounts.fixed(0))
    }
    staticAbility {
        ability = GrantDynamicStats(
            GroupFilter(GameObjectFilter.Creature.blocking().youControl()), bonus, DynamicAmounts.fixed(0)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab4e8458-58b1-4218-9923-7f1aa393ff7d.jpg?1783941255"
        ruling("2011-09-22", "In a Two-Headed Giant game, the first ability triggers once during each team’s upkeep.")
    }
}
