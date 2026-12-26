package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KeldonBattlewagon = card("Keldon Battlewagon") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Juggernaut"
    power = 0
    toughness = 3
    oracleText = "Trample\n" +
        "This creature can't block.\n" +
        "When this creature attacks, sacrifice it at end of combat.\n" +
        "Tap an untapped creature you control: This creature gets +X/+0 until end of turn, where X is the " +
        "power of the creature tapped this way."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = CantBlock()
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.SacrificeTarget(EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Creature)
        effect = Effects.ModifyStats(
            power = DynamicAmounts.nonNegative(DynamicAmounts.powerOf(EffectTarget.TappedAsCost())),
            toughness = DynamicAmounts.fixed(0),
            target = EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c810aa1-e367-4102-a5bd-6dc02d3023e8.jpg?1783945766"
    }
}
