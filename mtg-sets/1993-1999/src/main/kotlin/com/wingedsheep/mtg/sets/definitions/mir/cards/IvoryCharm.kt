package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IvoryCharm = card("Ivory Charm") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• All creatures get -2/-0 until end of turn.\n" +
        "• Tap target creature.\n" +
        "• Prevent the next 1 damage that would be dealt to any target this turn."

    spell {
        modal(chooseCount = 1) {
            mode("All creatures get -2/-0 until end of turn") {
                effect = Effects.ForEachInGroup(
                    GroupFilter.AllCreatures,
                    Effects.ModifyStats(-2, 0, EffectTarget.IterationEntity)
                )
            }
            mode("Tap target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Tap(creature)
            }
            mode("Prevent the next 1 damage that would be dealt to any target this turn") {
                val recipient = target(Targets.Any)
                effect = Effects.PreventNextDamage(1, recipient)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Gerry Grace"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/0706acf6-587e-4f29-944a-fdf25aeacb6d.jpg?1783947121"
    }
}
