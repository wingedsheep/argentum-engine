package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DragonMask = card("Dragon Mask") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Target creature you control gets +2/+2 until end of turn. Return it to its owner's hand " +
        "at the beginning of the next end step. (Return it only if it's on the battlefield.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val creature = target(TargetFilter.Creature.youControl())
        effect = Effects.ModifyStats(2, 2, creature) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.ReturnToHand(creature)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Craig Hooper"
        flavorText = "\"With no further options, I was forced to don the mask.\"\n—Rashida Scalebane"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f098e329-adc8-42dd-b779-d00d9ccc3dbd.jpg?1783946975"
    }
}
