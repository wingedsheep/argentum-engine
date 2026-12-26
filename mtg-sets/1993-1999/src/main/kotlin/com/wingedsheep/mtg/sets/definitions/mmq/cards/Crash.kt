package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Crash = card("Crash") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "You may sacrifice a Mountain rather than pay this spell's mana cost.\n" +
        "Destroy target artifact."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.SacrificePermanent(Filters.MountainCard)
        )
    )

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "186"
        artist = "Doug Chaffee"
        flavorText = "Gerrard shook his head as the ground rushed to meet him. \"This,\" he thought, \"is not the start I was hoping for.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a26bde3-8392-4476-b347-f223d52554a6.jpg?1783945940"
    }
}
