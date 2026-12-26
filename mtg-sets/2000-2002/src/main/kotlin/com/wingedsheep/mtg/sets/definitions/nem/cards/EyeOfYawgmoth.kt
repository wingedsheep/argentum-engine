package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

val EyeOfYawgmoth = card("Eye of Yawgmoth") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}, Sacrifice a creature: Reveal a number of cards from the top of your library equal to " +
        "the sacrificed creature's power. Put one into your hand and exile the rest."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Patterns.Library.lookAtTopAndKeep(
            count = DynamicAmounts.nonNegative(DynamicAmounts.sacrificedPower()),
            keepCount = DynamicAmounts.fixed(1),
            restDestination = CardDestination.ToZone(Zone.EXILE),
            revealed = true
        )
        description = "{3}, {T}, Sacrifice a creature: Reveal cards equal to its power. Put one into your hand " +
            "and exile the rest."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c258aa1-cd9f-45e9-b478-d689b78850cd.jpg?1783945809"
    }
}
