package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Hatred = card("Hatred") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, pay X life.\n" +
        "Target creature gets +X/+0 until end of turn."

    additionalCost(Costs.additional.PayXLife())

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Brom"
        flavorText = "\"I will flay the skin from your flesh and the flesh from your bones and scrape your bones dry. And still you will not have suffered enough.\"\n—Greven *il*-Vec, to Gerrard"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2383a8d9-96fd-4f9a-bcf9-eb81fdb15ead.jpg?1783946517"
        ruling("2004-10-04", "The life payment is part of the cost to cast Hatred, so it is lost if this spell is countered.")
    }
}
