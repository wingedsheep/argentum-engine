package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RashidaScalebane = card("Rashida Scalebane") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 4
    oracleText = "{T}: Destroy target attacking or blocking Dragon. It can't be regenerated. You gain life equal to " +
        "its power."

    activatedAbility {
        cost = Costs.Tap
        val dragon = target(TargetFilter.AttackingOrBlockingCreature.withSubtype("Dragon"))
        effect = Effects.Pipeline {
            val power = storeNumber(DynamicAmounts.powerOf(dragon))
            run(Effects.Destroy(dragon, noRegenerate = true))
            run(Effects.GainLife(power.amount))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Randy Gallegos"
        flavorText = "It is not by the blood of dragons that Rashida measures victories, but by the sum of children who no longer wake from nightmares of scales and fire."
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebb48053-da60-477a-b1eb-a9ab9ea682af.jpg?1783947119"
    }
}
