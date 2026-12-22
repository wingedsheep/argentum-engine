package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InfernalHarvest = card("Infernal Harvest") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, return X Swamps you control to their owner's hand.\n" +
        "Infernal Harvest deals X damage divided as you choose among any number of target creatures."

    additionalCost(Costs.additional.ReturnXToHand(GameObjectFilter.Land.withSubtype(Subtype.SWAMP)))

    spell {
        targets(
            TargetFilter.Creature,
            minCount = 0,
            unlimited = true,
            dynamicMaxCount = DynamicAmounts.xValue()
        )
        effect = Effects.DividedDamage(total = 0, dynamicTotal = DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Nathalie Hertz"
        flavorText = "\"I offered you eternal life; I just didn't say *where*.\"\n—Shauku, Endbringer"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccf85ac9-f5d8-4a36-aa6c-3a31427a0348.jpg?1783946993"
        ruling("2004-10-04", "The return of X of your Swamps to your hand is part of the cost and is paid on casting. You do not have a choice to pay this cost zero times or more than one time in order to multiply the effect.")
        ruling("2004-10-04", "You can use X as being zero.")
        ruling("2004-10-04", "If X is 0, you can’t choose any targets.")
    }
}
