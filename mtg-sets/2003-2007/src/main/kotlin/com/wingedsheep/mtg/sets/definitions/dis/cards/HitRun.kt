package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HitRun = card("Hit // Run") {
    colorIdentity = "BRG"

    layout = CardLayout.SPLIT

    face("Hit") {
        manaCost = "{1}{B}{R}"
        typeLine = "Instant"
        oracleText = "Target player sacrifices an artifact or creature of their choice. Hit deals damage to that " +
            "player equal to that permanent's mana value."

        spell {
            val player = target(Targets.Player)
            effect = Effects.Pipeline(
                descriptionOverride = "Target player sacrifices an artifact or creature of their choice. Hit deals " +
                    "damage to that player equal to that permanent's mana value"
            ) {
                val permanent = sacrificing(Effects.Sacrifice(GameObjectFilter.CreatureOrArtifact, 1, player))
                run(Effects.DealDamage(permanent.amount { DynamicAmounts.manaValueOf(it) }, player))
            }
        }
    }

    face("Run") {
        manaCost = "{3}{R}{G}"
        typeLine = "Instant"
        oracleText = "Attacking creatures you control get +1/+0 until end of turn for each other attacking creature."

        spell {
            // Every creature pumped is itself attacking, so "each other" is the full count minus one.
            val otherAttackers =
                DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count() - 1
            effect = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.attacking().youControl()),
                Effects.ModifyStats(otherAttackers, DynamicAmounts.fixed(0), EffectTarget.IterationEntity)
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b44c30a9-1af4-4287-a809-d2de4e8b4070.jpg?1783943385"
    }
}
