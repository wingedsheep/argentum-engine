package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Ensnare = card("Ensnare") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may return two Islands you control to their owner's hand rather than pay this spell's mana " +
        "cost.\n" +
        "Tap all creatures."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ReturnToHand(GameObjectFilter.Land.withSubtype(Subtype.ISLAND), count = 2)
        )
    )

    spell {
        effect = Patterns.Group.tapAll(GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Gao Yan"
        flavorText = "Rootwater has become as dangerous to its denizens as to its enemies."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/055b344a-4eb1-4579-ac50-973b18e12fad.jpg?1783945837"
    }
}
