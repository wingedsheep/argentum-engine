package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val LandGrant = card("Land Grant") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "If you have no land cards in hand, you may reveal your hand rather than pay this spell's mana cost.\n" +
        "Search your library for a Forest card, reveal that card, put it into your hand, then shuffle."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.CompareAmounts(
            DynamicAmounts.zone(Player.You, Zone.HAND, GameObjectFilter.Land).count(),
            ComparisonOperator.EQ, 0
        ),
        additionalCosts = listOf(Costs.additional.RevealHand)
    )

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Land.withSubtype(Subtype.FOREST), reveal = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "255"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6862005-32d1-473e-a28b-5dfc4b7782cd.jpg?1783945924"
        ruling("2004-10-04", "You can pay the “reveal your hand” cost even if your hand is already revealed due to another effect.")
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
