package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LiquidFire = card("Liquid Fire") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, choose a number between 0 and 5.\n" +
        "Liquid Fire deals X damage to target creature and 5 minus X damage to that creature's controller, " +
        "where X is the chosen number."

    spell {
        xMaximum = DynamicAmounts.fixed(5)
        val creature = target(TargetFilter.Creature)
        val x = DynamicAmounts.xValue()
        effect = Effects.DealDamage(x, creature) then
            Effects.DealDamage(5 - x, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "201"
        artist = "Greg Staples"
        flavorText = "There's no such thing as a little bit of lava."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b836d4c-38f3-4661-9dc7-0c9baaa595a5.jpg?1783945229"
        ruling("2009-05-01", "You choose the number as you cast the spell. If you choose 0, the creature’s controller will be dealt 5 damage. If you choose 5, that player will not be dealt any damage.")
    }
}
