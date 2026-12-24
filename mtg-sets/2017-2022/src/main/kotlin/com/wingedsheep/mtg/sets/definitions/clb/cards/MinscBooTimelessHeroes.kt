package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MinscBooTimelessHeroes = card("Minsc & Boo, Timeless Heroes") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Planeswalker — Minsc"
    oracleText = "When Minsc & Boo enters and at the beginning of your upkeep, you may create Boo, a legendary 1/1 " +
        "red Hamster creature token with trample and haste.\n" +
        "+1: Put three +1/+1 counters on up to one target creature with trample or haste.\n" +
        "−2: Sacrifice a creature. When you do, Minsc & Boo deals X damage to any target, where X is that " +
        "creature's power. If the sacrificed creature was a Hamster, draw X cards.\n" +
        "Minsc & Boo, Timeless Heroes can be your commander."

    startingLoyalty = 3

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.beginningOf(Step.UPKEEP))
        effect = Effects.May(Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Hamster"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            name = "Boo", legendary = true,
            imageUri = "https://cards.scryfall.io/normal/front/0/d/0d0475e9-68ae-4553-a5ef-650091e04967.jpg?1783922320"
        ))
    }

    loyaltyAbility(1) {
        val t = target(TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.HASTE) or GameObjectFilter.Creature.withKeyword(Keyword.TRAMPLE)), optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, t)
    }

    loyaltyAbility(-2) {
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeOwn(GameObjectFilter.Creature), optional = false,
            reflexiveEffect = Effects.DealDamage(DynamicAmounts.totalPowerSacrificedThisWay(), EffectTarget.ContextTarget(0)) then Effects.If(Conditions.SacrificedHadSubtype("Hamster"), Effects.DrawCards(DynamicAmounts.totalPowerSacrificedThisWay())),
            reflexiveTargetRequirements = listOf(AnyTarget())
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "285"
        artist = "Andreas Zafiratos"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/928036c9-11b8-493e-b9f2-8fbd3487cd19.jpg?1796038415"
        ruling("2022-06-10", "If there is no legal target for the reflexive trigger in Minsc & Boo's second loyalty ability, or if the target is illegal as the ability tries to resolve, you will not draw any cards even if the sacrificed creature was a Hamster.")
        ruling("2022-06-10", "Minsc & Boo's second loyalty ability won't deal extra damage if you shout \"Go for the eyes, Boo!\" but it definitely can't hurt.")
    }
}
