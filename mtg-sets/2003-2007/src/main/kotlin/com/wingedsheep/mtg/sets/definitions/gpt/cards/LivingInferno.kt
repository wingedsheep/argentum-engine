package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LivingInferno = card("Living Inferno") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 8
    toughness = 5
    oracleText = "{T}: This creature deals damage equal to its power divided as you choose among any number of target creatures. Each of those creatures deals damage equal to its power to this creature."

    activatedAbility {
        cost = Costs.Tap
        // The divided damage is fixed as the ability is activated. Only the return damage reads power on resolution.
        xDefinedAs = DynamicAmounts.sourcePower()
        val creatures = targets(
            TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = DynamicAmounts.sourcePower()
        )
        effect = Effects.DividedDamage(
            dynamicTotal = DynamicAmounts.xValue(),
            minTargets = 0,
            maxTargets = Int.MAX_VALUE,
        ) then Effects.ForEachTargetOf(
            creatures,
            Effects.DealDamage(
                amount = DynamicAmounts.powerOf(EffectTarget.IterationEntity),
                target = EffectTarget.Self,
                damageSource = EffectTarget.IterationEntity,
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c4b8143-2742-4262-b18f-2825bf8cea6f.jpg"
        ruling("2006-02-01", "You divide the damage among the target creatures as you activate Living Inferno's ability. Each target must be assigned at least 1 damage.")
        ruling("2006-02-01", "The amount of damage Living Inferno will deal is locked in as you activate its ability, since you're dividing damage. If Living Inferno's power changes after its ability is activated but before it resolves (via Giant Growth, for example), the amount of damage Living Inferno deals won't change. The same is *not* true for the amount of damage dealt to Living Inferno by the other creatures, which is determined when the ability resolves.")
    }
}
