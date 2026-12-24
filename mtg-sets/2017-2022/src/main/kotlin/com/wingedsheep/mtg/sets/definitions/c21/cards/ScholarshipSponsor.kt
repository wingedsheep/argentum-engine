package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val ScholarshipSponsor = card("Scholarship Sponsor") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Advisor"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, each player who controls fewer lands than the player who controls the " +
        "most lands searches their library for a number of basic land cards less than or equal to the " +
        "difference, puts those cards onto the battlefield tapped, then shuffles."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.Pipeline {
            val difference = DynamicAmounts.greatestControlledBySinglePlayer(GameObjectFilter.Land) - DynamicAmounts.landsYouControl()
            run(Effects.If(
                Conditions.CompareAmounts(difference, ComparisonOperator.GT, 0),
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.BasicLand,
                    count = difference,
                    destination = SearchDestination.BATTLEFIELD,
                    entersTapped = true,
                )
            ))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Tomas Duchek"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed238d90-72b5-44c4-bea7-20f71788088f.jpg?1783927605"
        ruling("2021-04-16", "For example, if you control four lands, one opponent controls six lands, and another opponent controls seven lands, you will search your library for up to three basic land cards and the first opponent will search their library for one basic land card. The second opponent won’t search their library at all.")
    }
}
