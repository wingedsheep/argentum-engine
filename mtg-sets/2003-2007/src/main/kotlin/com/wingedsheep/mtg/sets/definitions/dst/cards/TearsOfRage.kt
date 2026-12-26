package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TearsOfRage = card("Tears of Rage") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only during the declare attackers step.\n" +
        "Attacking creatures you control get +X/+0 until end of turn, where X is the number of attacking " +
        "creatures. Sacrifice those creatures at the beginning of the next end step."

    spell {
        castOnlyDuring(Step.DECLARE_ATTACKERS)
        effect = Effects.Pipeline {
            val attackers = gather(GroupFilter.AttackingCreatures)
            val yours = filter(attackers, GameObjectFilter.Permanent.youControl())
            run(Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.attacking().youControl()),
                Effects.ModifyStats(attackers.count, DynamicAmounts.fixed(0), EffectTarget.IterationEntity)
            ))
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(yours),
                effect = Effects.Pipeline {
                    sacrifice(filter(yours, GameObjectFilter.Permanent.youControl()))
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/070fa2d9-6238-49f6-9d63-75ae88ced8e5.jpg?1783944437"
    }
}
