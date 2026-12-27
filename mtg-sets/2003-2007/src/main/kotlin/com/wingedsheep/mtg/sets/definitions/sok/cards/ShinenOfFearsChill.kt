package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShinenOfFearsChill = card("Shinen of Fear's Chill") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 2
    oracleText = "This creature can't block.\n" +
        "Channel — {1}{B}, Discard this card: Target creature can't block this turn."

    staticAbility {
        ability = CantBlock()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.DiscardSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/762499b4-4b4f-456e-8a03-2de300b2db5e.jpg?1783944150"
    }
}
