package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RockSlide = card("Rock Slide") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Rock Slide deals X damage divided as you choose among any number of target attacking or blocking " +
        "creatures without flying."

    spell {
        target = TargetObject(
            unlimited = true,
            minCount = 0,
            filter = TargetFilter.AttackingOrBlockingCreature.withoutKeyword(Keyword.FLYING),
            dynamicMaxCount = DynamicAmounts.xValue()
        )
        effect = Effects.DividedDamage(total = 0, dynamicTotal = DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Mike Kerr"
        flavorText = "\"Good ol' rock. Nothing beats rock.\"\n—Rhirhok, goblin archer"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e01717a-d6ed-42c1-9a9a-f3f4a3d73bca.jpg?1783946986"
        ruling("2004-10-04", "If X is 0, you can’t choose any targets.")
    }
}
