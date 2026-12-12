package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Edge of Autumn
 * {1}{G}
 * Sorcery
 * If you control four or fewer lands, search your library for a basic land card, put it onto the
 * battlefield tapped, then shuffle.
 * Cycling—Sacrifice a land.
 */
val EdgeOfAutumn = card("Edge of Autumn") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "If you control four or fewer lands, search your library for a basic land card, put it onto the battlefield tapped, then shuffle.\n" +
        "Cycling—Sacrifice a land. (Sacrifice a land, Discard this card: Draw a card.)"
    spell {
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.landsYouControl(),
                ComparisonOperator.LTE,
                4
            ),
            then = Patterns.Library.searchLibrary(
                filter = GameObjectFilter.BasicLand,
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true
            )
        )
    }
    keywordAbility(KeywordAbility.cycling(Costs.Sacrifice(GameObjectFilter.Land)))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "144"
        artist = "Jean-Sébastien Rossbach"
        flavorText = "\"At harvest are seeds of next year sown.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03998e86-ef67-4329-b106-61252f3f532a.jpg?1783943096"
    }
}
