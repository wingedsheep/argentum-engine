package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlameElemental = card("Flame Elemental") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 2
    oracleText = "{R}, {T}, Sacrifice this creature: It deals damage equal to its power to target creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap, Costs.SacrificeSelf)
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "175"
        artist = "Richard Kane Ferguson"
        flavorText = "Storyteller: By my hand in the fire, this story is a tale of power. Listeners: May it give you strength."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/498e813d-b0b3-4040-b87a-4fa2be681ec5.jpg?1783947077"
    }
}
