package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Earthlore = card("Earthlore") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land you control\n" +
        "Tap enchanted land: Target blocking creature gets +1/+2 until end of turn. Activate only if " +
        "enchanted land is untapped."

    auraTarget = TargetObject(filter = TargetFilter.LandYouControl)

    activatedAbility {
        cost = Costs.TapAttachedCreature
        val blocker = target(TargetFilter.BlockingCreature)
        effect = Effects.ModifyStats(1, 2, blocker)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "231"
        artist = "Drew Tucker"
        flavorText = "\"Even the ground is our friend.\"\n—Kolbjörn, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/319d252e-7c43-47d6-8873-f69b0e063256.jpg?1783947480"
    }
}
