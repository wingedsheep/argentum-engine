package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KarplusanYeti = card("Karplusan Yeti") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Yeti"
    power = 3
    toughness = 3
    oracleText = "{T}: This creature deals damage equal to its power to target creature. That creature deals damage " +
        "equal to its power to this creature."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), creature, damageSource = EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.powerOf(creature), EffectTarget.Self, damageSource = creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "197"
        artist = "Quinton Hoover"
        flavorText = "\"What's that smell?\"\n—Perena Deepcutter, Dwarven Armorer"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dd9b214-d9fe-4c2e-b45b-7145ad98c408.jpg?1783947488"
        ruling("2004-10-04", "Giving either creature first strike does not affect the ability.")
        ruling("2004-10-04", "If this leaves the battlefield before its activated ability resolves, it will still deal damage to the targeted creature. On the other hand, if the targeted creature leaves the battlefield before the ability resolves, the ability won't resolve and no damage will be dealt.")
    }
}
