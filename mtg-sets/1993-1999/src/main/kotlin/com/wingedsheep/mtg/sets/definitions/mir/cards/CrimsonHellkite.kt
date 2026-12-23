package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrimsonHellkite = card("Crimson Hellkite") {
    manaCost = "{6}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "{X}, {T}: This creature deals X damage to target creature. Spend only red mana on X."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        xManaRestriction = setOf(Color.RED)
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.xValue(), creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "167"
        artist = "Gerry Grace"
        flavorText = "\"Dragonfire forged me a warrior.\"\n—Rashida Scalebane"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/694f2314-67fe-4a31-8015-9762edf15187.jpg?1783947080"
    }
}
