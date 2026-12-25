package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TurfWar = card("Turf War") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, for each player, put a contested counter on target land that player " +
        "controls.\n" +
        "Whenever a creature deals combat damage to a player, if that player controls one or more lands " +
        "with contested counters on them, that creature's controller gains control of one of those lands " +
        "of their choice and untaps it."

    val contested = CounterType.CONTESTED

    triggeredAbility {
        trigger = Triggers.self.enters()
        target = TargetObject(
            filter = TargetFilter.Land, ownerDistribution = OwnerDistribution.EXACTLY_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(Effects.AddCounters(contested, 1, EffectTarget.ContextTarget(0)))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.AnyPlayer)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.TriggeringPlayer, GameObjectFilter.Land.withCounter(contested)).count(), ComparisonOperator.GTE, 1)
        effect = Effects.Pipeline {
            val lands = gather(GameObjectFilter.Land.controlledByTriggeringPlayer().withCounter(contested))
            val land = chooseExactly(
                1, lands, chooser = Chooser.ControllerOfTriggeringEntity,
                prompt = "Choose a contested land to gain control of", useTargetingUI = true
            )
            run(Effects.GiveControl(land.asTarget, EffectTarget.ControllerOfTriggeringEntity))
            run(Effects.Untap(land.asTarget))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e7fecbd-66f6-44b7-8fe4-b9b5bfce3e2c.jpg?1783923358"
    }
}
