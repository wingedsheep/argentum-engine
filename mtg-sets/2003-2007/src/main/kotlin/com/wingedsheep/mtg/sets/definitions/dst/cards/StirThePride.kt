package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StirThePride = card("Stir the Pride") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Creatures you control get +2/+2 until end of turn.\n" +
        "• Until end of turn, creatures you control gain \"Whenever this creature deals damage, you gain " +
        "that much life.\"\n" +
        "Entwine {1}{W} (Choose both if you pay the entwine cost.)"

    entwine("{1}{W}")

    val gainLife = grantedTriggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
        description = "Whenever this creature deals damage, you gain that much life."
    }

    spell {
        entwineModal {
            mode("Creatures you control get +2/+2 until end of turn") {
                effect = Effects.ForEachInGroup(
                    GroupFilter.AllCreaturesYouControl,
                    Effects.ModifyStats(2, 2, EffectTarget.IterationEntity)
                )
            }
            mode("Creatures you control gain “Whenever this creature deals damage, you gain that much life” until end of turn") {
                effect = Effects.ForEachInGroup(
                    GroupFilter.AllCreaturesYouControl,
                    Effects.GrantTriggeredAbility(gainLife, EffectTarget.IterationEntity)
                )
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/7632585e-28e1-4f45-b5ba-172d44573708.jpg?1783944452"
        ruling("2013-06-07", "Only creatures you control when Stir the Pride resolves will get the bonuses.")
        ruling("2013-06-07", "Notably, the ability granted by the second mode isn’t lifelink. It’s a triggered ability that triggers whenever the creature with that ability deals damage. If that creature also has lifelink, you’ll gain life as a result of that damage and also when the triggered ability resolves. Multiple instances of this ability trigger separately.")
    }
}
