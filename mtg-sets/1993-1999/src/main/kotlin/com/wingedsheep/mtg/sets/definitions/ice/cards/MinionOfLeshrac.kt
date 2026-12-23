package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MinionOfLeshrac = card("Minion of Leshrac") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon Minion"
    power = 5
    toughness = 5
    oracleText = "Protection from black\n" +
        "At the beginning of your upkeep, this creature deals 5 damage to you unless you sacrifice a " +
        "creature other than this creature. If this creature deals damage to you this way, tap it.\n" +
        "{T}: Destroy target creature or land."

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.SacrificeAnother(GameObjectFilter.Creature),
            suffer = Effects.Pipeline {
                val dealt = runStoringNumber {
                    Effects.DealDamage(5, EffectTarget.Controller, damageDealtVariable = it)
                }
                run(Effects.If(
                    condition = Conditions.CompareAmounts(dealt.amount, ComparisonOperator.GTE, 1),
                    then = Effects.Tap(EffectTarget.Self)
                ))
            }
        )
    }

    activatedAbility {
        cost = Costs.Tap
        val victim = target(TargetFilter.CreatureOrLandPermanent)
        effect = Effects.Destroy(victim)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61278908-a1b4-4b4c-84f5-498ca41fc6b6.jpg?1783947497"
        ruling("2008-10-01", "If you don’t sacrifice a creature at the beginning of your upkeep (either by choice or because you can’t), but you somehow prevent all the damage Minion of Leshrac would deal to you, then you don’t tap Minion of Leshrac.")
        ruling("2008-10-01", "Minion of Leshrac can’t target itself with its activated ability because it has protection from black.")
    }
}
