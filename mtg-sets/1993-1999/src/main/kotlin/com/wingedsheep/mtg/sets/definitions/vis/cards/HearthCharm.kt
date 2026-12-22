package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HearthCharm = card("Hearth Charm") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Destroy target artifact creature.\n" +
        "• Attacking creatures get +1/+0 until end of turn.\n" +
        "• Target creature with power 2 or less can't be blocked this turn."

    spell {
        modal(chooseCount = 1) {
            mode("Destroy target artifact creature") {
                val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature))
                effect = Effects.Destroy(creature)
            }
            mode("Attacking creatures get +1/+0 until end of turn") {
                effect = Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Creature.attacking()),
                    Effects.ModifyStats(1, 0, EffectTarget.IterationEntity)
                )
            }
            mode("Target creature with power 2 or less can't be blocked this turn") {
                val creature = target(TargetFilter.Creature.powerAtMost(2))
                effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82"
        artist = "Greg Spalenka"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/caa9ac66-51b7-4aec-92dc-0f0656b0f7fe.jpg?1783946988"
    }
}
