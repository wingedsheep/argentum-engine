package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnchantersBane = card("Enchanter's Bane") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, target enchantment deals damage equal to its mana value to its " +
        "controller unless that player sacrifices it."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter.Enchantment)
        effect = Effects.IfYouDo(
            action = Effects.May(
                Effects.SacrificeTarget(t, sacrificedByItsController = true),
                decisionMaker = EffectTarget.TargetController,
                prompt = "Sacrifice this enchantment to avoid damage?",
            ),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
            then = Effects.Nothing,
            otherwise = Effects.DealDamage(
                DynamicAmounts.manaValueOf(t), EffectTarget.TargetController, damageSource = t,
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Steve Prescott"
        flavorText = "Those who fail to respect power will soon be consumed by it."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd5663b1-aa19-44d5-9f8d-fd174954889d.jpg?1783934337"
        ruling("2018-07-13", "If there are no other enchantments on the battlefield, the triggered ability of Enchanter's Bane must target Enchanter's Bane.")
    }
}
