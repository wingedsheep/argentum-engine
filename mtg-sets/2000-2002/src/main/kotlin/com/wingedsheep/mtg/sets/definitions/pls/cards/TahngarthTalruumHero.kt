package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TahngarthTalruumHero = card("Tahngarth, Talruum Hero") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Minotaur Warrior"
    power = 4
    toughness = 4
    oracleText = "Vigilance\n" +
        "{1}{R}, {T}: Tahngarth deals damage equal to its power to target creature. That creature deals " +
        "damage equal to its power to Tahngarth."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), t, damageSource = EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.powerOf(t), EffectTarget.Self, damageSource = t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1778f37-af01-4f8c-ab9d-a4c60abf7e78.jpg?1783945614"
    }
}
