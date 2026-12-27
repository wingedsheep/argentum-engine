package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MinamoSightbender = card("Minamo Sightbender") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{X}, {T}: Target creature with power X or less can't be blocked this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val t = target(TargetFilter.Creature.powerAtMostDynamic(DynamicAmounts.xValue()))
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Luca Zontini"
        flavorText = "Woven from threads of the spirit world, the mistcloak rendered its wearer invisible, but quickly fell to tatters."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93382c5e-082e-4a51-a3ec-b659cb503747.jpg?1783944206"
    }
}
