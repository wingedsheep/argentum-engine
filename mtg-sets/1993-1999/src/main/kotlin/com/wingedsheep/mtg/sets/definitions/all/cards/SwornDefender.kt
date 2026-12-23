package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SwornDefender = card("Sworn Defender") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 1
    toughness = 3
    oracleText = "{1}: This creature's power becomes the toughness of target creature blocking or being blocked by " +
        "this creature minus 1 until end of turn, and its toughness becomes 1 plus the power of that " +
        "creature until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}")
        val opponent = target(TargetFilter(GameObjectFilter.Creature.blockingOrBlockedBySource()))
        effect = Effects.SetBasePowerAndToughness(
            power = DynamicAmounts.toughnessOf(opponent) - 1,
            toughness = DynamicAmounts.powerOf(opponent) + 1,
            target = EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/328e6ceb-30f7-415e-93b4-7075af0fed89.jpg?1783947198"
        ruling("2009-10-01", "You apply power/toughness changing effects in a series of sublayers in the following order: (a) effects from characteristic-defining abilities; (b) effects that set power and/or toughness to a specific number or value; (c) effects that modify power and/or toughness but don’t set power and/or toughness to a specific number or value; (d) changes from counters; (e) effects that switch a creature’s power and toughness. This card’s effect is always applied in (b), which means that effects applied in sublayer (c), (d), or (e) will not be overwritten; they will be applied to the new value.")
    }
}
