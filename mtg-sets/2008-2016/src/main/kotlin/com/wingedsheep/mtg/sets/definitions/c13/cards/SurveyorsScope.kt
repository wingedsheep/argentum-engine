package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val SurveyorsScope = card("Surveyor's Scope") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Exile this artifact: Search your library for up to X basic land cards, where X is the number " +
        "of players who control at least two more lands than you. Put those cards onto the battlefield, " +
        "then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ExileSelf)
        effect = Effects.Pipeline {
            // Capture the threshold before the count binds "you" to each player.
            val threshold = storeNumber(DynamicAmounts.landsYouControl() + 2)
            val qualifyingPlayers = DynamicAmounts.countPlayersWith(
                Player.Each,
                Conditions.CompareAmounts(DynamicAmounts.landsYouControl(), ComparisonOperator.GTE, threshold.amount),
            )
            run(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.BasicLand,
                    count = qualifyingPlayers,
                    destination = SearchDestination.BATTLEFIELD,
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "262"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07a2e39d-037a-464e-9102-f06feebefaf9.jpg?1783939634"
        ruling("2013-10-17", "If no players control at least two more lands than you when the ability resolves, you'll still search and shuffle your library.")
        ruling("2013-10-17", "You count the number of players who control at least two more lands than you when the ability resolves.")
    }
}
